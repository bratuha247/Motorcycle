package com.example.game

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.Gdx
import com.example.model.LevelDefinition
import com.example.model.SurfaceType
import com.example.model.WorldTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class WorldRenderer {

    private data class Particle(
        var x: Float,
        var y: Float,
        var vx: Float,
        var vy: Float,
        var size: Float,
        var life: Float,
        var maxLife: Float,
        val r: Float,
        val g: Float,
        val b: Float
    )

    private val particles = ArrayList<Particle>(128)
    private var animClock = 0f

    private data class WorldPalette(
        val skyTop: Color,
        val skyBottom: Color,
        val farHill: Color,
        val midHill: Color,
        val terrainFill: Color,
        val terrainCrust: Color,
        val terrainEdge: Color
    )

    private fun paletteFor(world: WorldTheme): WorldPalette = when (world) {
        WorldTheme.GREEN_HILLS -> WorldPalette(
            skyTop = Color.valueOf("38BDF8"),
            skyBottom = Color.valueOf("E0F2FE"),
            farHill = Color.valueOf("7DD3FC"),
            midHill = Color.valueOf("22C55E"),
            terrainFill = Color.valueOf("78350F"),
            terrainCrust = Color.valueOf("4ADE80"),
            terrainEdge = Color.valueOf("14532D")
        )
        WorldTheme.DESERT_ADVENTURE -> WorldPalette(
            skyTop = Color.valueOf("0284C7"),
            skyBottom = Color.valueOf("FDE68A"),
            farHill = Color.valueOf("F59E0B"),
            midHill = Color.valueOf("D97706"),
            terrainFill = Color.valueOf("9A3412"),
            terrainCrust = Color.valueOf("FBBF24"),
            terrainEdge = Color.valueOf("451A03")
        )
        WorldTheme.SNOW_MOUNTAINS -> WorldPalette(
            skyTop = Color.valueOf("1D4ED8"),
            skyBottom = Color.valueOf("DBEAFE"),
            farHill = Color.valueOf("93C5FD"),
            midHill = Color.valueOf("60A5FA"),
            terrainFill = Color.valueOf("334155"),
            terrainCrust = Color.valueOf("F8FAFC"),
            terrainEdge = Color.valueOf("0F172A")
        )
        WorldTheme.DANGEROUS_FACTORY -> WorldPalette(
            skyTop = Color.valueOf("1E293B"),
            skyBottom = Color.valueOf("475569"),
            farHill = Color.valueOf("334155"),
            midHill = Color.valueOf("1E293B"),
            terrainFill = Color.valueOf("1F2937"),
            terrainCrust = Color.valueOf("94A3B8"),
            terrainEdge = Color.valueOf("0F172A")
        )
        WorldTheme.VOLCANO_ISLAND -> WorldPalette(
            skyTop = Color.valueOf("450A0A"),
            skyBottom = Color.valueOf("EA580C"),
            farHill = Color.valueOf("7C2D12"),
            midHill = Color.valueOf("431407"),
            terrainFill = Color.valueOf("1C1917"),
            terrainCrust = Color.valueOf("DC2626"),
            terrainEdge = Color.valueOf("09090B")
        )
    }

    fun emitExhaust(x: Float, y: Float, vx: Float, vy: Float, isBoosting: Boolean) {
        if (particles.size > 110) return
        val r = if (isBoosting) 1f else 0.85f
        val g = if (isBoosting) 0.6f else 0.85f
        val b = if (isBoosting) 0.1f else 0.9f
        particles.add(
            Particle(
                x = x,
                y = y,
                vx = vx - 1.5f + Random.nextFloat() * 0.8f,
                vy = vy + 0.4f + Random.nextFloat() * 0.7f,
                size = if (isBoosting) 0.42f else 0.28f,
                life = 0.35f,
                maxLife = 0.35f,
                r = r, g = g, b = b
            )
        )
    }

    fun emitLandingDust(x: Float, y: Float, count: Int = 8) {
        repeat(count) {
            if (particles.size > 120) return
            val ang = Random.nextFloat() * PI.toFloat()
            val spd = 1.5f + Random.nextFloat() * 3.5f
            particles.add(
                Particle(
                    x = x, y = y,
                    vx = cos(ang) * spd, vy = sin(ang) * spd * 0.7f,
                    size = 0.32f, life = 0.45f, maxLife = 0.45f,
                    r = 0.92f, g = 0.82f, b = 0.62f
                )
            )
        }
    }

    fun emitSparkBurst(x: Float, y: Float, count: Int = 14) {
        repeat(count) {
            if (particles.size > 125) return
            val ang = Random.nextFloat() * 2f * PI.toFloat()
            val spd = 2.5f + Random.nextFloat() * 5.5f
            particles.add(
                Particle(
                    x = x, y = y,
                    vx = cos(ang) * spd, vy = sin(ang) * spd,
                    size = 0.24f, life = 0.55f, maxLife = 0.55f,
                    r = 1f, g = 0.72f, b = 0.15f
                )
            )
        }
    }

    fun emitConfetti(x: Float, y: Float) {
        val colors = listOf(
            Triple(1f, 0.85f, 0.1f),
            Triple(0.2f, 0.85f, 0.4f),
            Triple(0.25f, 0.7f, 1f),
            Triple(0.95f, 0.3f, 0.4f)
        )
        repeat(24) {
            if (particles.size > 125) return
            val (r, g, b) = colors[it % colors.size]
            particles.add(
                Particle(
                    x = x + (Random.nextFloat() - 0.5f) * 2.5f,
                    y = y + 1.5f + Random.nextFloat() * 2f,
                    vx = (Random.nextFloat() - 0.5f) * 6f,
                    vy = 3f + Random.nextFloat() * 5f,
                    size = 0.26f, life = 1.2f, maxLife = 1.2f,
                    r = r, g = g, b = b
                )
            )
        }
    }

    fun updateParticles(dt: Float) {
        animClock += dt
        val iter = particles.iterator()
        while (iter.hasNext()) {
            val p = iter.next()
            p.life -= dt
            if (p.life <= 0f) {
                iter.remove()
            } else {
                p.vy -= 5.0f * dt
                p.x += p.vx * dt
                p.y += p.vy * dt
            }
        }
    }

    fun clearParticles() = particles.clear()

    fun renderWorld(
        shape: ShapeRenderer,
        batch: SpriteBatch,
        camera: OrthographicCamera,
        level: LevelDefinition,
        common: CommonGameTextures,
        collectedCoins: Set<Int>,
        activatedCheckpoints: Set<Int>,
        reviveShieldActive: Boolean,
        bikeX: Float,
        bikeY: Float
    ) {
        val pal = paletteFor(level.world)
        val left = camera.position.x - camera.viewportWidth * camera.zoom * 0.55f
        val right = camera.position.x + camera.viewportWidth * camera.zoom * 0.55f
        val bottom = camera.position.y - camera.viewportHeight * camera.zoom * 0.55f
        val top = camera.position.y + camera.viewportHeight * camera.zoom * 0.55f

        // 1. Sky gradient + parallax hills
        shape.projectionMatrix = camera.combined
        shape.begin(ShapeRenderer.ShapeType.Filled)
        shape.rect(left, bottom, right - left, top - bottom, pal.skyBottom, pal.skyBottom, pal.skyTop, pal.skyTop)

        // Sun / volcano glow
        shape.color = if (level.world == WorldTheme.VOLCANO_ISLAND) Color.valueOf("FB923C") else Color.valueOf("FEF08A")
        shape.circle(camera.position.x + camera.viewportWidth * 0.25f, camera.position.y + camera.viewportHeight * 0.28f, 1.8f, 24)

        // Parallax distant mountain silhouettes
        drawParallaxLayer(shape, camera, left, right, bottom, factor = 0.25f, baseOffset = -1.5f, amp = 3.2f, freq = 0.08f, color = pal.farHill)
        drawParallaxLayer(shape, camera, left, right, bottom, factor = 0.5f, baseOffset = -2.8f, amp = 2.1f, freq = 0.13f, color = pal.midHill)

        // 2. Hazards (Lava / Acid / Pit glow)
        level.hazards.forEach { hz ->
            if (hz.endX >= left && hz.startX <= right) {
                shape.color = when (level.world) {
                    WorldTheme.VOLCANO_ISLAND -> Color.valueOf("F97316")
                    WorldTheme.DANGEROUS_FACTORY -> Color.valueOf("84CC16")
                    else -> Color.valueOf("0EA5E9")
                }
                shape.rect(hz.startX, hz.surfaceY - 3f, hz.endX - hz.startX, 3.0f)
            }
        }

        // 3. Solid Terrain Fill
        val pts = level.points
        val deepBottom = bottom - 18f
        for (i in 0 until pts.size - 1) {
            val p1 = pts[i]
            val p2 = pts[i + 1]
            if (p2.x < left - 4f || p1.x > right + 4f) continue

            shape.color = pal.terrainFill
            shape.triangle(p1.x, p1.y, p2.x, p2.y, p2.x, deepBottom)
            shape.triangle(p1.x, p1.y, p2.x, deepBottom, p1.x, deepBottom)

            // Crust strip
            val crustColor = when (p1.surface) {
                SurfaceType.WOOD_BRIDGE -> Color.valueOf("B45309")
                SurfaceType.BOOST_PAD -> Color.valueOf("FACC15")
                SurfaceType.STEEL -> Color.valueOf("94A3B8")
                SurfaceType.ICE -> Color.valueOf("E0F2FE")
                else -> pal.terrainCrust
            }
            val thickness = if (p1.surface == SurfaceType.WOOD_BRIDGE) 0.42f else 0.38f
            shape.color = crustColor
            shape.triangle(p1.x, p1.y, p2.x, p2.y, p2.x, p2.y - thickness)
            shape.triangle(p1.x, p1.y, p2.x, p2.y - thickness, p1.x, p1.y - thickness)

            // Crisp comic outline along top edge
            shape.color = pal.terrainEdge
            shape.rectLine(p1.x, p1.y, p2.x, p2.y, 0.09f)
        }

        // 4. Moving Platforms (Factory/Volcano)
        level.platforms.forEach { plat ->
            val py = plat.centerY + sin(animClock * plat.speed) * plat.amplitudeY
            shape.color = Color.valueOf("475569")
            shape.rect(plat.centerX - plat.halfWidth, py - 0.25f, plat.halfWidth * 2f, 0.5f)
            shape.color = Color.valueOf("F59E0B")
            shape.rect(plat.centerX - plat.halfWidth, py + 0.14f, plat.halfWidth * 2f, 0.12f)
        }
        shape.end()

        // 5. Sprites: Checkpoints, Finish Arch, Coins
        batch.projectionMatrix = camera.combined
        batch.begin()

        // Checkpoints
        level.checkpoints.forEachIndexed { idx, cp ->
            if (cp.x in (left - 3f)..(right + 3f)) {
                val active = idx in activatedCheckpoints
                batch.draw(common.checkpointPole, cp.x - 0.15f, cp.y, 0.3f, 2.5f)
                batch.color = if (active) Color.GREEN else Color.valueOf("FB923C")
                val wave = sin(animClock * 6f) * 0.08f
                batch.draw(common.checkpointFlag, cp.x + 0.05f, cp.y + 1.55f + wave, 1.3f, 0.85f)
                batch.color = Color.WHITE
            }
        }

        // Finish Line Arch
        if (level.finishX in (left - 5f)..(right + 5f)) {
            batch.draw(common.checkpointPole, level.finishX - 0.15f, level.finishY, 0.35f, 3.6f)
            batch.draw(common.finishArch, level.finishX + 0.05f, level.finishY + 2.3f, 2.1f, 1.2f)
        }

        // Coins (bobbing & spinning illusion)
        level.coins.forEachIndexed { idx, coin ->
            if (idx !in collectedCoins && coin.x in (left - 2f)..(right + 2f)) {
                val bob = sin(animClock * 4.5f + idx) * 0.14f
                val spinWidth = 0.85f * (0.45f + 0.55f * kotlin.math.abs(cos(animClock * 3.8f + idx)))
                batch.draw(common.coin, coin.x - spinWidth * 0.5f, coin.y + bob - 0.42f, spinWidth, 0.85f)
            }
        }

        // Revive Shield Aura
        if (reviveShieldActive) {
            val pulse = 2.6f + sin(animClock * 12f) * 0.3f
            batch.setColor(0.25f, 0.85f, 1f, 0.45f)
            batch.draw(common.particleSoft, bikeX - pulse * 0.5f, bikeY - pulse * 0.5f + 0.3f, pulse, pulse)
            batch.color = Color.WHITE
        }

        // Particles
        Gdx.gl.glEnable(GL20.GL_BLEND)
        particles.forEach { p ->
            val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
            batch.setColor(p.r, p.g, p.b, alpha)
            batch.draw(common.particleSoft, p.x - p.size * 0.5f, p.y - p.size * 0.5f, p.size, p.size)
        }
        batch.color = Color.WHITE
        batch.end()
    }

    private fun drawParallaxLayer(
        shape: ShapeRenderer,
        camera: OrthographicCamera,
        left: Float,
        right: Float,
        bottom: Float,
        factor: Float,
        baseOffset: Float,
        amp: Float,
        freq: Float,
        color: Color
    ) {
        shape.color = color
        val step = 1.6f
        val startX = (left - step)
        var x = startX
        while (x < right + step) {
            val wx = x + camera.position.x * (1f - factor)
            val y1 = camera.position.y + baseOffset + sin(wx * freq) * amp + cos(wx * freq * 0.47f) * (amp * 0.5f)
            val wx2 = (x + step) + camera.position.x * (1f - factor)
            val y2 = camera.position.y + baseOffset + sin(wx2 * freq) * amp + cos(wx2 * freq * 0.47f) * (amp * 0.5f)
            shape.triangle(x, y1, x + step, y2, x + step, bottom)
            shape.triangle(x, y1, x + step, bottom, x, bottom)
            x += step
        }
    }
}
