package com.example.game

import android.content.Context
import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.example.audio.GameAudioEngine
import com.example.data.BikeProgressEntity
import com.example.model.BikeSpec
import com.example.model.GameCatalog
import com.example.model.GameMode
import com.example.model.LevelCatalog
import com.example.model.LevelDefinition
import com.example.model.RaceHudSnapshot
import com.example.model.RiderAnimState
import kotlin.math.abs
import kotlin.math.sin

interface RaceEventListener {
    fun onHudUpdated(snapshot: RaceHudSnapshot)
    fun onRaceStarted(levelId: Int)
    fun onPerfectLanding()
    fun onRaceCrashed(snapshot: RaceHudSnapshot, backflips: Int, frontflips: Int)
    fun onRaceVictory(snapshot: RaceHudSnapshot, backflips: Int, frontflips: Int)
}

data class VisualLoadoutConfig(
    val bikeSpec: BikeSpec = GameCatalog.bikes.first(),
    val bikeProgress: BikeProgressEntity? = null,
    val bikePrimaryColor: Int = bikeSpec.defaultPrimaryHex,
    val bikeAccentColor: Int = bikeSpec.defaultAccentHex,
    val skinId: String = "skin_standard",
    val outfitPrimaryColor: Int = 0xFFE53935.toInt(),
    val outfitSecondaryColor: Int = 0xFF1E293B.toInt(),
    val helmetPrimaryColor: Int = 0xFFD32F2F.toInt(),
    val helmetVisorColor: Int = 0xFF111827.toInt()
)

class BikeRaceGdxGame(
    private val appContext: Context,
    private val audio: GameAudioEngine,
    private val listener: RaceEventListener
) : ApplicationAdapter() {

    private lateinit var batch: SpriteBatch
    private lateinit var shape: ShapeRenderer
    private lateinit var camera: OrthographicCamera
    private lateinit var commonTextures: CommonGameTextures

    private var bikeSprites: BikeSpriteSet? = null
    private var pendingLoadout: VisualLoadoutConfig? = VisualLoadoutConfig()
    private var activeLoadout: VisualLoadoutConfig = VisualLoadoutConfig()

    private val physics = BikePhysicsController()
    private val animator = RiderAnimator()
    private val worldRenderer = WorldRenderer()

    // Control inputs (written from Compose touch handlers, read on GL thread)
    @Volatile var inputAccelerate = false
    @Volatile var inputBrake = false
    @Volatile var inputLeanBack = false
    @Volatile var inputLeanForward = false
    @Volatile var tiltEnabled = false

    // Thread-safe command queue from UI -> GL thread
    private val commandQueue = ArrayDeque<() -> Unit>()
    private val queueLock = Any()

    private var mode: GameMode = GameMode.MENU_SHOWCASE
    private var activeLevel: LevelDefinition = LevelCatalog.getLevel(1)

    // Race run state
    private var accumulator = 0f
    private var raceElapsedSec = 0f
    private var showcaseClock = 0f
    private var lastTelemetry = PhysicsTelemetry()
    private val collectedCoins = HashSet<Int>()
    private val activatedCheckpoints = HashSet<Int>()
    private var lastCheckpointX = 2.0f
    private var lastCheckpointY = 1.6f
    private var reviveUsedInRun = false
    private var reviveCountdownSec = 0f
    private var lastCountdownBeep = 0
    private var reviveShieldTimer = 0f
    private var victoryTimer = 0f
    private var crashDelayTimer = 0f

    private var backflipsCount = 0
    private var frontflipsCount = 0
    private var wheelieMeters = 0f
    private var stuntBanner = ""
    private var stuntBannerTimer = 0f
    private var hudEmitTimer = 0f

    override fun create() {
        batch = SpriteBatch()
        shape = ShapeRenderer()
        camera = OrthographicCamera(20f, 11.25f)
        commonTextures = BikeAssetFactory.createCommonTextures(appContext)
        rebuildSpritesIfNeeded()
        audio.startMusic(racing = false)
    }

    fun postCommand(block: () -> Unit) {
        synchronized(queueLock) {
            commandQueue.addLast(block)
        }
    }

    fun updateVisualLoadout(config: VisualLoadoutConfig) {
        postCommand {
            pendingLoadout = config
            activeLoadout = config
        }
    }

    fun showMenuShowcase() {
        postCommand {
            mode = GameMode.MENU_SHOWCASE
            audio.updateEngineTelemetry(0.15f, throttleActive = false, activeInRace = false)
            audio.startMusic(racing = false)
            emitHudSnapshot()
        }
    }

    fun showGarageShowcase() {
        postCommand {
            mode = GameMode.GARAGE_SHOWCASE
            audio.updateEngineTelemetry(0.15f, throttleActive = false, activeInRace = false)
            emitHudSnapshot()
        }
    }

    fun startLevel(levelId: Int) {
        postCommand {
            val level = LevelCatalog.getLevel(levelId)
            activeLevel = level
            physics.buildLevelWorld(level, activeLoadout.bikeSpec, activeLoadout.bikeProgress)
            animator.reset()
            worldRenderer.clearParticles()

            mode = GameMode.RACING
            raceElapsedSec = 0f
            accumulator = 0f
            collectedCoins.clear()
            activatedCheckpoints.clear()
            lastCheckpointX = level.startX
            lastCheckpointY = level.startY
            reviveUsedInRun = false
            reviveCountdownSec = 0f
            reviveShieldTimer = 0f
            victoryTimer = 0f
            crashDelayTimer = 0f
            backflipsCount = 0
            frontflipsCount = 0
            wheelieMeters = 0f
            stuntBanner = ""
            stuntBannerTimer = 0f
            inputAccelerate = false
            inputBrake = false
            inputLeanBack = false
            inputLeanForward = false

            lastTelemetry = physics.step(0f, false, false, 0f, level, false)
            camera.position.set(lastTelemetry.chassisX + 3f, lastTelemetry.chassisY + 1.5f, 0f)
            camera.zoom = 1.0f
            camera.update()

            audio.startEngineLoop()
            audio.startMusic(racing = true)
            listener.onRaceStarted(level.id)
            emitHudSnapshot()
        }
    }

    fun pauseRace() {
        postCommand {
            if (mode == GameMode.RACING) {
                mode = GameMode.PAUSED
                audio.updateEngineTelemetry(0f, throttleActive = false, activeInRace = false)
                emitHudSnapshot()
            }
        }
    }

    fun resumeRace() {
        postCommand {
            if (mode == GameMode.PAUSED) {
                mode = GameMode.RACING
                audio.startEngineLoop()
                emitHudSnapshot()
            }
        }
    }

    fun triggerAdMobRevive() {
        postCommand {
            if (reviveUsedInRun) return@postCommand
            reviveUsedInRun = true
            animator.reset()
            physics.respawnAtCheckpoint(lastCheckpointX, lastCheckpointY)
            reviveCountdownSec = 3.6f
            lastCountdownBeep = 4
            reviveShieldTimer = 3.0f
            mode = GameMode.REVIVE_COUNTDOWN
            inputAccelerate = false
            inputBrake = false
            inputLeanBack = false
            inputLeanForward = false
            lastTelemetry = physics.step(0f, false, false, 0f, activeLevel, false)
            camera.position.set(lastTelemetry.chassisX + 2.5f, lastTelemetry.chassisY + 1.2f, 0f)
            camera.update()
            emitHudSnapshot()
        }
    }

    override fun resize(width: Int, height: Int) {
        if (width <= 0 || height <= 0) return
        val aspect = width.toFloat() / height.toFloat()
        camera.viewportHeight = 11.2f
        camera.viewportWidth = 11.2f * aspect
        camera.update()
    }

    override fun render() {
        drainCommands()
        rebuildSpritesIfNeeded()

        val dt = Gdx.graphics.deltaTime.coerceIn(0.001f, 0.05f)
        showcaseClock += dt

        Gdx.gl.glClearColor(0.04f, 0.14f, 0.31f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        when (mode) {
            GameMode.MENU_SHOWCASE, GameMode.GARAGE_SHOWCASE -> renderShowcase(dt)
            GameMode.RACING -> stepAndRenderRace(dt)
            GameMode.PAUSED -> renderFrozenRace()
            GameMode.REVIVE_COUNTDOWN -> stepReviveCountdown(dt)
            GameMode.CRASHED -> stepCrashedScene(dt)
            GameMode.VICTORY -> stepVictoryScene(dt)
        }
    }

    private fun renderShowcase(dt: Float) {
        val isGarage = mode == GameMode.GARAGE_SHOWCASE
        camera.zoom = 1.0f
        camera.position.set(0f, 0f, 0f)
        camera.update()

        batch.projectionMatrix = camera.combined
        batch.begin()
        val bg = if (isGarage) commonTextures.garageBackdrop else commonTextures.menuBackdrop
        if (bg != null) {
            batch.draw(bg, -camera.viewportWidth * 0.5f, -camera.viewportHeight * 0.5f, camera.viewportWidth, camera.viewportHeight)
        }

        val sprites = bikeSprites
        if (sprites != null) {
            val anim = if (showcaseClock % 5f > 3.6f) RiderAnimState.ACCELERATING else RiderAnimState.IDLE
            animator.reset()
            animator.update(dt, anim)

            val scale = if (isGarage) 1.75f else 1.55f
            val bx = if (isGarage) -camera.viewportWidth * 0.19f else -camera.viewportWidth * 0.22f
            val by = if (isGarage) -1.55f else -1.55f + sin(showcaseClock * 2.4f) * 0.03f
            val wheelSpin = -(showcaseClock * (if (isGarage) 95f else 35f))

            batch.end()
            // Render scaled showcase rider/bike with temporary zoom around target
            val savedZoom = camera.zoom
            camera.zoom = 1f / scale
            camera.position.set(-bx * (scale - 1f) / scale, -by * (scale - 1f) / scale, 0f)
            camera.update()
            batch.projectionMatrix = camera.combined
            batch.begin()
            animator.render(
                batch = batch,
                sprites = sprites,
                chassisX = bx,
                chassisY = by,
                chassisAngleDeg = if (isGarage) 3f else 6f,
                frontWheelX = bx + 0.74f,
                frontWheelY = by - 0.36f,
                frontWheelAngleDeg = wheelSpin,
                rearWheelX = bx - 0.72f,
                rearWheelY = by - 0.36f,
                rearWheelAngleDeg = wheelSpin
            )
            camera.zoom = savedZoom
        }
        batch.end()
    }

    private fun stepAndRenderRace(dt: Float) {
        raceElapsedSec += dt
        if (reviveShieldTimer > 0f) reviveShieldTimer = (reviveShieldTimer - dt).coerceAtLeast(0f)
        if (stuntBannerTimer > 0f) {
            stuntBannerTimer -= dt
            if (stuntBannerTimer <= 0f) stuntBanner = ""
        }

        val lean = computeLeanInput()
        accumulator += dt
        val fixedDt = 1f / 60f
        while (accumulator >= fixedDt) {
            lastTelemetry = physics.step(
                dt = fixedDt,
                accelerate = inputAccelerate,
                brake = inputBrake,
                leanInput = lean,
                level = activeLevel,
                victoryReached = false
            )
            handleTelemetryEvents(lastTelemetry)
            accumulator -= fixedDt
        }

        if (inputAccelerate && (lastTelemetry.rearGrounded || lastTelemetry.frontGrounded)) {
            worldRenderer.emitExhaust(
                lastTelemetry.chassisX - 0.85f,
                lastTelemetry.chassisY + 0.05f,
                lastTelemetry.velocityX * 0.2f,
                lastTelemetry.velocityY * 0.2f,
                isBoosting = lastTelemetry.speedKmh > 65
            )
        }

        audio.updateEngineTelemetry(
            speedNorm = (lastTelemetry.speedKmh / 110f).coerceIn(0f, 1f),
            throttleActive = inputAccelerate,
            activeInRace = true
        )

        animator.update(dt, lastTelemetry.animState)
        worldRenderer.updateParticles(dt)
        updateRaceCamera(dt)
        drawRaceFrame()

        hudEmitTimer += dt
        if (hudEmitTimer >= 0.06f) {
            hudEmitTimer = 0f
            emitHudSnapshot()
        }
    }

    private fun handleTelemetryEvents(t: PhysicsTelemetry) {
        if (t.landedIntensity > 0f) {
            animator.triggerLanding(t.landedIntensity)
            audio.playLanding(t.landedIntensity)
            worldRenderer.emitLandingDust(t.rearWheelX, t.rearWheelY - 0.35f)
            if (t.landedIntensity > 0.72f) {
                listener.onPerfectLanding()
                showStunt("SMOOTH LANDING!")
            }
        }

        if (t.flipEarned < 0) {
            backflipsCount++
            showStunt("BACKFLIP! +50")
            audio.playCoin()
        } else if (t.flipEarned > 0) {
            frontflipsCount++
            showStunt("FRONTFLIP! +50")
            audio.playCoin()
        }

        if (t.wheelieMetersDelta > 0f) {
            wheelieMeters += t.wheelieMetersDelta
        }

        // Coin collection
        activeLevel.coins.forEachIndexed { idx, coin ->
            if (idx !in collectedCoins) {
                val dx = t.chassisX - coin.x
                val dy = t.chassisY - coin.y
                if (dx * dx + dy * dy <= 1.85f * 1.85f) {
                    collectedCoins.add(idx)
                    audio.playCoin()
                    worldRenderer.emitSparkBurst(coin.x, coin.y, count = 8)
                }
            }
        }

        // Checkpoints
        activeLevel.checkpoints.forEachIndexed { idx, cp ->
            if (idx !in activatedCheckpoints && t.chassisX >= cp.x) {
                activatedCheckpoints.add(idx)
                lastCheckpointX = cp.x
                lastCheckpointY = cp.y
                audio.playCheckpoint()
                showStunt("CHECKPOINT!")
            }
        }

        // Crash check
        if (t.crashedNow && mode == GameMode.RACING) {
            mode = GameMode.CRASHED
            crashDelayTimer = 0.9f
            animator.triggerCrash(t.chassisX, t.chassisY + 0.75f, t.velocityX, t.velocityY)
            worldRenderer.emitSparkBurst(t.chassisX, t.chassisY, count = 20)
            audio.playCrash()
            audio.updateEngineTelemetry(0f, throttleActive = false, activeInRace = false)
            emitHudSnapshot()
            listener.onRaceCrashed(buildSnapshot(), backflipsCount, frontflipsCount)
            return
        }

        // Finish line check
        if (t.chassisX >= activeLevel.finishX && mode == GameMode.RACING) {
            mode = GameMode.VICTORY
            victoryTimer = 0f
            audio.playVictory()
            audio.updateEngineTelemetry(0.1f, throttleActive = false, activeInRace = false)
            worldRenderer.emitConfetti(t.chassisX, t.chassisY + 1.0f)
            val snap = buildVictorySnapshot()
            emitHudSnapshot(snap)
            listener.onRaceVictory(snap, backflipsCount, frontflipsCount)
        }
    }

    private fun stepReviveCountdown(dt: Float) {
        reviveCountdownSec -= dt
        val num = when {
            reviveCountdownSec > 2.6f -> 3
            reviveCountdownSec > 1.6f -> 2
            reviveCountdownSec > 0.6f -> 1
            else -> 0
        }
        if (num != lastCountdownBeep) {
            lastCountdownBeep = num
            audio.playCountdown(isGo = num == 0)
            emitHudSnapshot()
        }
        animator.update(dt, RiderAnimState.IDLE)
        worldRenderer.updateParticles(dt)
        drawRaceFrame()

        if (reviveCountdownSec <= 0f) {
            mode = GameMode.RACING
            audio.startEngineLoop()
            emitHudSnapshot()
        }
    }

    private fun stepCrashedScene(dt: Float) {
        crashDelayTimer = (crashDelayTimer - dt).coerceAtLeast(0f)
        animator.update(dt, RiderAnimState.CRASH)
        worldRenderer.updateParticles(dt)
        drawRaceFrame()
    }

    private fun stepVictoryScene(dt: Float) {
        victoryTimer += dt
        lastTelemetry = physics.step(dt.coerceAtMost(1f / 60f), false, false, 0f, activeLevel, victoryReached = true)
        animator.update(dt, RiderAnimState.VICTORY)
        worldRenderer.updateParticles(dt)
        updateRaceCamera(dt)
        drawRaceFrame()
    }

    private fun renderFrozenRace() {
        drawRaceFrame()
    }

    private fun updateRaceCamera(dt: Float) {
        val targetX = lastTelemetry.chassisX + 3.4f + (lastTelemetry.velocityX * 0.14f).coerceIn(-1f, 3.2f)
        val targetY = lastTelemetry.chassisY + 1.3f
        val targetZoom = (1.0f + (lastTelemetry.speedKmh / 160f) * 0.28f).coerceIn(1.0f, 1.32f)
        val lerp = (dt * 6.5f).coerceIn(0f, 1f)
        camera.position.x += (targetX - camera.position.x) * lerp
        camera.position.y += (targetY - camera.position.y) * lerp
        camera.zoom += (targetZoom - camera.zoom) * (dt * 3f).coerceIn(0f, 1f)
        camera.update()
    }

    private fun drawRaceFrame() {
        worldRenderer.renderWorld(
            shape = shape,
            batch = batch,
            camera = camera,
            level = activeLevel,
            common = commonTextures,
            collectedCoins = collectedCoins,
            activatedCheckpoints = activatedCheckpoints,
            reviveShieldActive = reviveShieldTimer > 0f || mode == GameMode.REVIVE_COUNTDOWN,
            bikeX = lastTelemetry.chassisX,
            bikeY = lastTelemetry.chassisY
        )

        val sprites = bikeSprites ?: return
        batch.projectionMatrix = camera.combined
        batch.begin()
        animator.render(
            batch = batch,
            sprites = sprites,
            chassisX = lastTelemetry.chassisX,
            chassisY = lastTelemetry.chassisY,
            chassisAngleDeg = lastTelemetry.chassisAngleDeg,
            frontWheelX = lastTelemetry.frontWheelX,
            frontWheelY = lastTelemetry.frontWheelY,
            frontWheelAngleDeg = lastTelemetry.frontWheelAngleDeg,
            rearWheelX = lastTelemetry.rearWheelX,
            rearWheelY = lastTelemetry.rearWheelY,
            rearWheelAngleDeg = lastTelemetry.rearWheelAngleDeg
        )
        batch.end()
    }

    private fun computeLeanInput(): Float {
        var lean = 0f
        if (inputLeanBack) lean -= 1f
        if (inputLeanForward) lean += 1f
        if (tiltEnabled) {
            // In landscape orientation on Android, accelerometerY reads phone tilt left/right
            val ay = Gdx.input.accelerometerY
            val tiltNormalized = (ay / 4.5f).coerceIn(-1f, 1f)
            if (abs(tiltNormalized) > 0.12f) {
                lean = (lean + tiltNormalized).coerceIn(-1f, 1f)
            }
        }
        return lean
    }

    private fun showStunt(label: String) {
        stuntBanner = label
        stuntBannerTimer = 1.4f
    }

    private fun buildSnapshot(): RaceHudSnapshot {
        val progress = ((lastTelemetry.chassisX - activeLevel.startX) /
            (activeLevel.finishX - activeLevel.startX).coerceAtLeast(1f)).coerceIn(0f, 1f)
        val countdown = when {
            mode != GameMode.REVIVE_COUNTDOWN -> 0
            reviveCountdownSec > 2.6f -> 3
            reviveCountdownSec > 1.6f -> 2
            reviveCountdownSec > 0.6f -> 1
            else -> 0
        }
        return RaceHudSnapshot(
            mode = mode,
            levelId = activeLevel.id,
            worldId = activeLevel.world.id,
            elapsedSec = raceElapsedSec,
            speedKmh = lastTelemetry.speedKmh,
            coinsCollected = collectedCoins.size,
            totalLevelCoins = activeLevel.coins.size,
            checkpointsReached = activatedCheckpoints.size,
            totalCheckpoints = activeLevel.checkpoints.size,
            flipsCount = backflipsCount + frontflipsCount,
            wheelieMeters = wheelieMeters.toInt(),
            stuntBanner = stuntBanner,
            reviveUsedInRun = reviveUsedInRun,
            countdownNumber = countdown,
            activeAnimState = lastTelemetry.animState,
            progressFraction = progress
        )
    }

    private fun buildVictorySnapshot(): RaceHudSnapshot {
        val stars = when {
            raceElapsedSec <= activeLevel.parTimeThreeStarsSec -> 3
            raceElapsedSec <= activeLevel.parTimeTwoStarsSec -> 2
            else -> 1
        }
        val stuntBonus = (backflipsCount + frontflipsCount) * 50
        val coinBonus = collectedCoins.size * 25
        val starBonus = stars * 30
        val totalReward = activeLevel.baseRewardCoins + stuntBonus + coinBonus + starBonus

        return buildSnapshot().copy(
            mode = GameMode.VICTORY,
            starsEarned = stars,
            rewardCoinsEarned = totalReward,
            progressFraction = 1f
        )
    }

    private fun emitHudSnapshot(override: RaceHudSnapshot? = null) {
        listener.onHudUpdated(override ?: buildSnapshot())
    }

    private fun drainCommands() {
        while (true) {
            val next = synchronized(queueLock) {
                if (commandQueue.isEmpty()) null else commandQueue.removeFirst()
            } ?: break
            next()
        }
    }

    private fun rebuildSpritesIfNeeded() {
        val cfg = pendingLoadout ?: return
        pendingLoadout = null
        bikeSprites?.dispose()
        bikeSprites = BikeAssetFactory.createBikeAndRiderSprites(
            spec = cfg.bikeSpec,
            bikePrimaryColor = cfg.bikePrimaryColor,
            bikeAccentColor = cfg.bikeAccentColor,
            skinId = cfg.skinId,
            outfitPrimaryColor = cfg.outfitPrimaryColor,
            outfitSecondaryColor = cfg.outfitSecondaryColor,
            helmetPrimaryColor = cfg.helmetPrimaryColor,
            helmetVisorColor = cfg.helmetVisorColor
        )
    }

    override fun pause() {
        audio.stopEngineLoop()
        audio.stopMusic()
    }

    override fun resume() {
        audio.startMusic(racing = mode == GameMode.RACING)
        if (mode == GameMode.RACING) {
            audio.startEngineLoop()
        }
    }

    override fun dispose() {
        bikeSprites?.dispose()
        commonTextures.dispose()
        physics.dispose()
        batch.dispose()
        shape.dispose()
    }
}
