package com.example.game

import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.physics.box2d.Body
import com.badlogic.gdx.physics.box2d.BodyDef
import com.badlogic.gdx.physics.box2d.ChainShape
import com.badlogic.gdx.physics.box2d.CircleShape
import com.badlogic.gdx.physics.box2d.Contact
import com.badlogic.gdx.physics.box2d.ContactImpulse
import com.badlogic.gdx.physics.box2d.ContactListener
import com.badlogic.gdx.physics.box2d.Fixture
import com.badlogic.gdx.physics.box2d.FixtureDef
import com.badlogic.gdx.physics.box2d.Manifold
import com.badlogic.gdx.physics.box2d.PolygonShape
import com.badlogic.gdx.physics.box2d.World
import com.badlogic.gdx.physics.box2d.joints.WheelJoint
import com.badlogic.gdx.physics.box2d.joints.WheelJointDef
import com.example.data.BikeProgressEntity
import com.example.model.BikeSpec
import com.example.model.LevelDefinition
import com.example.model.RiderAnimState
import com.example.model.SurfaceType
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

enum class PhysicsEventType {
    CRASH,
    LANDING,
    BOOST
}

data class PhysicsTelemetry(
    val chassisX: Float = 0f,
    val chassisY: Float = 0f,
    val chassisAngleDeg: Float = 0f,
    val frontWheelX: Float = 0f,
    val frontWheelY: Float = 0f,
    val frontWheelAngleDeg: Float = 0f,
    val rearWheelX: Float = 0f,
    val rearWheelY: Float = 0f,
    val rearWheelAngleDeg: Float = 0f,
    val velocityX: Float = 0f,
    val velocityY: Float = 0f,
    val speedKmh: Int = 0,
    val frontGrounded: Boolean = false,
    val rearGrounded: Boolean = false,
    val animState: RiderAnimState = RiderAnimState.IDLE,
    val flipEarned: Int = 0, // +1 frontflip, -1 backflip
    val wheelieMetersDelta: Float = 0f,
    val crashedNow: Boolean = false,
    val landedIntensity: Float = 0f,
    val boostTriggered: Boolean = false
)

class BikePhysicsController {

    private var world: World? = null
    private lateinit var chassis: Body
    private lateinit var frontWheel: Body
    private lateinit var rearWheel: Body
    private lateinit var rearJoint: WheelJoint
    private lateinit var frontJoint: WheelJoint

    private val movingPlatforms = mutableListOf<Pair<Body, com.example.model.MovingPlatformDef>>()
    private var boostFixtureSet = HashSet<Fixture>()
    private var terrainFixtureSet = HashSet<Fixture>()

    private var frontGroundContacts = 0
    private var rearGroundContacts = 0
    private var riderCrashHit = false
    private var boostHit = false
    private var wasAirborne = false
    private var prevAirVy = 0f
    private var airRotationAccumRad = 0f
    private var prevChassisAngle = 0f
    private var invulnerableTimer = 0f
    private var simTime = 0f

    // Effective bike performance scalars
    private var maxMotorSpeed = 30f
    private var maxMotorTorque = 24f
    private var airTorque = 15f
    private var jumpImpulse = 4.5f

    fun buildLevelWorld(level: LevelDefinition, bikeSpec: BikeSpec, progress: BikeProgressEntity?) {
        dispose()
        val g = level.world.gravity
        val w = World(Vector2(0f, g), true)
        world = w

        frontGroundContacts = 0
        rearGroundContacts = 0
        riderCrashHit = false
        boostHit = false
        wasAirborne = false
        airRotationAccumRad = 0f
        invulnerableTimer = 0f
        simTime = 0f
        boostFixtureSet.clear()
        terrainFixtureSet.clear()
        movingPlatforms.clear()

        // Compute effective bike stats with 1..5 upgrade tiers
        val sTier = ((progress?.speedTier ?: 1) - 1) * 0.045f
        val aTier = ((progress?.accelTier ?: 1) - 1) * 0.045f
        val hTier = ((progress?.handlingTier ?: 1) - 1) * 0.045f
        val jTier = ((progress?.jumpTier ?: 1) - 1) * 0.045f

        val speedStat = (bikeSpec.baseSpeed + sTier).coerceIn(0.4f, 1.25f)
        val accelStat = (bikeSpec.baseAcceleration + aTier).coerceIn(0.4f, 1.25f)
        val handlingStat = (bikeSpec.baseHandling + hTier).coerceIn(0.4f, 1.25f)
        val jumpStat = (bikeSpec.baseJump + jTier).coerceIn(0.4f, 1.25f)

        maxMotorSpeed = 24f + speedStat * 20f
        maxMotorTorque = 22f + accelStat * 24f
        airTorque = 14f + handlingStat * 14f
        jumpImpulse = 2.6f + jumpStat * 3.0f

        buildTerrain(w, level)
        buildMovingPlatforms(w, level)
        spawnMotorcycle(w, level.startX, level.startY, bikeSpec, handlingStat)
        installContactListener(w)
    }

    private fun buildTerrain(w: World, level: LevelDefinition) {
        val pts = level.points
        if (pts.size < 2) return

        for (i in 0 until pts.size - 1) {
            val p1 = pts[i]
            val p2 = pts[i + 1]
            // Skip creating collision across vertical pit walls if too steep? Keep chain segments for all continuous ground
            val bDef = BodyDef().apply { type = BodyDef.BodyType.StaticBody }
            val body = w.createBody(bDef)
            val edge = ChainShape().apply {
                createChain(floatArrayOf(p1.x, p1.y, p2.x, p2.y))
            }
            val friction = when (p1.surface) {
                SurfaceType.ICE -> 0.36f
                SurfaceType.SAND -> 0.78f
                SurfaceType.WOOD_BRIDGE -> 0.88f
                SurfaceType.BOOST_PAD -> 1.05f
                else -> level.world.baseFriction
            }
            val fDef = FixtureDef().apply {
                shape = edge
                this.friction = friction
                restitution = 0.04f
                filter.categoryBits = CAT_TERRAIN
            }
            val fix = body.createFixture(fDef)
            terrainFixtureSet.add(fix)
            if (p1.surface == SurfaceType.BOOST_PAD) {
                boostFixtureSet.add(fix)
            }
            edge.dispose()
        }

        // Left wall behind spawn so player can't reverse off the world
        val wallBody = w.createBody(BodyDef().apply { type = BodyDef.BodyType.StaticBody })
        val wallShape = ChainShape().apply { createChain(floatArrayOf(-7f, -10f, -7f, 20f)) }
        wallBody.createFixture(wallShape, 0f)
        wallShape.dispose()
    }

    private fun buildMovingPlatforms(w: World, level: LevelDefinition) {
        level.platforms.forEach { plat ->
            val bDef = BodyDef().apply {
                type = BodyDef.BodyType.KinematicBody
                position.set(plat.centerX, plat.centerY)
            }
            val body = w.createBody(bDef)
            val shape = PolygonShape().apply { setAsBox(plat.halfWidth, 0.25f) }
            val fix = body.createFixture(FixtureDef().apply {
                this.shape = shape
                friction = 0.95f
                filter.categoryBits = CAT_TERRAIN
            })
            terrainFixtureSet.add(fix)
            shape.dispose()
            movingPlatforms.add(body to plat)
        }
    }

    private fun spawnMotorcycle(w: World, x: Float, y: Float, spec: BikeSpec, handlingStat: Float) {
        val densityScale = 0.85f + spec.baseWeight * 0.45f

        val chassisDef = BodyDef().apply {
            type = BodyDef.BodyType.DynamicBody
            position.set(x, y)
            angularDamping = 1.6f
            linearDamping = 0.08f
        }
        chassis = w.createBody(chassisDef)

        // Main chassis lower hull
        val hullShape = PolygonShape().apply { setAsBox(0.82f, 0.22f, Vector2(0f, 0.08f), 0f) }
        chassis.createFixture(FixtureDef().apply {
            shape = hullShape
            density = 2.6f * densityScale
            friction = 0.3f
            filter.categoryBits = CAT_BIKE
            filter.maskBits = CAT_TERRAIN
        }).apply { userData = TAG_CHASSIS }
        hullShape.dispose()

        // Rider head & upper torso crash sensor (contact with terrain crashes!)
        val riderHead = CircleShape().apply {
            radius = 0.28f
            position = Vector2(-0.08f, 1.12f)
        }
        chassis.createFixture(FixtureDef().apply {
            shape = riderHead
            density = 0.25f
            isSensor = false
            filter.categoryBits = CAT_RIDER_HEAD
            filter.maskBits = CAT_TERRAIN
        }).apply { userData = TAG_RIDER_HEAD }
        riderHead.dispose()

        // Wheels
        val wheelRadius = 0.43f
        val wheelShape = CircleShape().apply { radius = wheelRadius }
        val wheelFixDef = FixtureDef().apply {
            shape = wheelShape
            density = 1.5f
            friction = 1.35f
            restitution = 0.08f
            filter.categoryBits = CAT_BIKE
            filter.maskBits = CAT_TERRAIN
        }

        rearWheel = w.createBody(BodyDef().apply {
            type = BodyDef.BodyType.DynamicBody
            position.set(x - 0.72f, y - 0.36f)
        }).apply {
            createFixture(wheelFixDef).userData = TAG_REAR_WHEEL
        }

        frontWheel = w.createBody(BodyDef().apply {
            type = BodyDef.BodyType.DynamicBody
            position.set(x + 0.74f, y - 0.36f)
        }).apply {
            createFixture(wheelFixDef).userData = TAG_FRONT_WHEEL
        }
        wheelShape.dispose()

        val suspFreq = 6.2f + handlingStat * 2.2f
        val suspDamp = 0.72f + handlingStat * 0.14f

        rearJoint = w.createJoint(WheelJointDef().apply {
            initialize(chassis, rearWheel, rearWheel.worldCenter, Vector2(0f, 1f))
            enableMotor = true
            motorSpeed = 0f
            maxMotorTorque = this@BikePhysicsController.maxMotorTorque
            frequencyHz = suspFreq
            dampingRatio = suspDamp
        }) as WheelJoint

        frontJoint = w.createJoint(WheelJointDef().apply {
            initialize(chassis, frontWheel, frontWheel.worldCenter, Vector2(0f, 1f))
            enableMotor = false
            motorSpeed = 0f
            maxMotorTorque = this@BikePhysicsController.maxMotorTorque * 0.7f
            frequencyHz = suspFreq * 1.05f
            dampingRatio = suspDamp
        }) as WheelJoint

        prevChassisAngle = chassis.angle
    }

    private fun installContactListener(w: World) {
        w.setContactListener(object : ContactListener {
            override fun beginContact(contact: Contact) {
                val a = contact.fixtureA
                val b = contact.fixtureB
                handleContact(a, b, isBegin = true)
                handleContact(b, a, isBegin = true)
            }

            override fun endContact(contact: Contact) {
                val a = contact.fixtureA
                val b = contact.fixtureB
                handleContact(a, b, isBegin = false)
                handleContact(b, a, isBegin = false)
            }

            override fun preSolve(contact: Contact?, oldManifold: Manifold?) {}
            override fun postSolve(contact: Contact?, impulse: ContactImpulse?) {}
        })
    }

    private fun handleContact(bikeSide: Fixture, other: Fixture, isBegin: Boolean) {
        if (other !in terrainFixtureSet) return
        when (bikeSide.userData) {
            TAG_FRONT_WHEEL -> {
                if (isBegin) {
                    frontGroundContacts++
                    if (other in boostFixtureSet) boostHit = true
                } else {
                    frontGroundContacts = (frontGroundContacts - 1).coerceAtLeast(0)
                }
            }
            TAG_REAR_WHEEL -> {
                if (isBegin) {
                    rearGroundContacts++
                    if (other in boostFixtureSet) boostHit = true
                } else {
                    rearGroundContacts = (rearGroundContacts - 1).coerceAtLeast(0)
                }
            }
            TAG_RIDER_HEAD -> {
                if (isBegin && invulnerableTimer <= 0f) {
                    riderCrashHit = true
                }
            }
        }
    }

    fun step(
        dt: Float,
        accelerate: Boolean,
        brake: Boolean,
        leanInput: Float, // -1f (lean back / counter-clockwise) .. +1f (lean forward / clockwise)
        level: LevelDefinition,
        victoryReached: Boolean
    ): PhysicsTelemetry {
        val w = world ?: return PhysicsTelemetry()
        simTime += dt
        if (invulnerableTimer > 0f) invulnerableTimer = (invulnerableTimer - dt).coerceAtLeast(0f)

        // Move kinematic platforms
        movingPlatforms.forEach { (body, def) ->
            val targetY = def.centerY + sin(simTime * def.speed) * def.amplitudeY
            val vy = (targetY - body.position.y) / dt.coerceAtLeast(0.001f)
            body.setLinearVelocity(0f, vy)
        }

        // Drive motors (note: in Box2D CCW is +, so forward right-rolling is negative angular velocity!)
        if (victoryReached) {
            rearJoint.enableMotor(true)
            rearJoint.motorSpeed = -6f
            rearJoint.maxMotorTorque = 8f
            frontJoint.enableMotor(false)
        } else if (accelerate && !brake) {
            rearJoint.enableMotor(true)
            rearJoint.motorSpeed = -maxMotorSpeed
            rearJoint.maxMotorTorque = maxMotorTorque
            frontJoint.enableMotor(false)
        } else if (brake) {
            rearJoint.enableMotor(true)
            frontJoint.enableMotor(true)
            val vx = chassis.linearVelocity.x
            if (vx > 1.2f) {
                // Strong braking
                rearJoint.motorSpeed = 0f
                rearJoint.maxMotorTorque = maxMotorTorque * 1.4f
                frontJoint.motorSpeed = 0f
                frontJoint.maxMotorTorque = maxMotorTorque * 1.1f
            } else {
                // Reverse crawl
                rearJoint.motorSpeed = maxMotorSpeed * 0.42f
                rearJoint.maxMotorTorque = maxMotorTorque * 0.85f
                frontJoint.enableMotor(false)
            }
        } else {
            rearJoint.enableMotor(false)
            frontJoint.enableMotor(false)
        }

        val groundedAny = frontGroundContacts > 0 || rearGroundContacts > 0

        // Lean / Air Rotation torque
        if (abs(leanInput) > 0.05f && !victoryReached) {
            // leanInput < 0 -> lean back (CCW +torque); leanInput > 0 -> lean forward (CW -torque)
            val torqueScale = if (groundedAny) airTorque * 0.85f else airTorque * 1.35f
            chassis.applyTorque(-leanInput * torqueScale, true)
        }

        // Small jump pop when accelerating up a steep kick or tapping wheelie
        if (boostHit) {
            boostHit = false
            chassis.applyLinearImpulse(Vector2(jumpImpulse * 2.2f, jumpImpulse * 0.7f), chassis.worldCenter, true)
        }

        prevAirVy = chassis.linearVelocity.y
        w.step(dt, 8, 3)

        val frontGrounded = frontGroundContacts > 0
        val rearGrounded = rearGroundContacts > 0
        val nowGrounded = frontGrounded || rearGrounded

        var landedIntensity = 0f
        var flipEarned = 0

        if (nowGrounded && wasAirborne) {
            val impact = abs(prevAirVy)
            if (impact > 4.2f) {
                landedIntensity = ((impact - 4.2f) / 14f).coerceIn(0.35f, 1.0f)
            }
            airRotationAccumRad = 0f
        }

        if (!nowGrounded) {
            // Track cumulative rotation for backflip/frontflip detection
            var deltaAng = chassis.angle - prevChassisAngle
            while (deltaAng > PI.toFloat()) deltaAng -= (2f * PI.toFloat())
            while (deltaAng < -PI.toFloat()) deltaAng += (2f * PI.toFloat())
            airRotationAccumRad += deltaAng
            if (airRotationAccumRad >= 5.5f) { // ~315 deg CCW = Backflip
                flipEarned = -1
                airRotationAccumRad = 0f
            } else if (airRotationAccumRad <= -5.5f) { // ~315 deg CW = Frontflip
                flipEarned = 1
                airRotationAccumRad = 0f
            }
        } else {
            airRotationAccumRad = 0f
        }

        prevChassisAngle = chassis.angle
        wasAirborne = !nowGrounded

        // Hazard zone check
        val cx = chassis.position.x
        val cy = chassis.position.y
        if (invulnerableTimer <= 0f) {
            for (hz in level.hazards) {
                if (cx in hz.startX..hz.endX && cy <= hz.surfaceY + 0.35f) {
                    riderCrashHit = true
                }
            }
            if (cy < -25f) riderCrashHit = true
        }

        // Wheelie distance tracking
        var wheelieDelta = 0f
        if (rearGrounded && !frontGrounded && chassis.linearVelocity.x > 2.5f) {
            wheelieDelta = chassis.linearVelocity.x * dt
        }

        val crashedNow = riderCrashHit
        riderCrashHit = false

        val speedMs = chassis.linearVelocity.len()
        val speedKmh = (speedMs * 4.2f).toInt()

        val animState = when {
            victoryReached -> RiderAnimState.VICTORY
            crashedNow -> RiderAnimState.CRASH
            !nowGrounded && chassis.angularVelocity > 1.8f -> RiderAnimState.ROTATE_BACKWARD
            !nowGrounded && chassis.angularVelocity < -1.8f -> RiderAnimState.ROTATE_FORWARD
            !nowGrounded -> RiderAnimState.JUMP
            landedIntensity > 0f -> RiderAnimState.LANDING
            rearGrounded && !frontGrounded -> RiderAnimState.FRONT_WHEEL_LIFT
            frontGrounded && !rearGrounded -> RiderAnimState.BACK_WHEEL_LIFT
            brake -> RiderAnimState.BRAKING
            accelerate -> RiderAnimState.ACCELERATING
            else -> RiderAnimState.IDLE
        }

        val boostFired = boostHit
        return PhysicsTelemetry(
            chassisX = cx,
            chassisY = cy,
            chassisAngleDeg = Math.toDegrees(chassis.angle.toDouble()).toFloat(),
            frontWheelX = frontWheel.position.x,
            frontWheelY = frontWheel.position.y,
            frontWheelAngleDeg = Math.toDegrees(frontWheel.angle.toDouble()).toFloat(),
            rearWheelX = rearWheel.position.x,
            rearWheelY = rearWheel.position.y,
            rearWheelAngleDeg = Math.toDegrees(rearWheel.angle.toDouble()).toFloat(),
            velocityX = chassis.linearVelocity.x,
            velocityY = chassis.linearVelocity.y,
            speedKmh = speedKmh,
            frontGrounded = frontGrounded,
            rearGrounded = rearGrounded,
            animState = animState,
            flipEarned = flipEarned,
            wheelieMetersDelta = wheelieDelta,
            crashedNow = crashedNow,
            landedIntensity = landedIntensity,
            boostTriggered = boostFired
        )
    }

    fun respawnAtCheckpoint(x: Float, y: Float) {
        val safeY = y + 1.8f
        invulnerableTimer = 2.5f
        riderCrashHit = false
        airRotationAccumRad = 0f

        chassis.setTransform(x, safeY, 0f)
        chassis.setLinearVelocity(0f, 0f)
        chassis.angularVelocity = 0f

        rearWheel.setTransform(x - 0.72f, safeY - 0.36f, 0f)
        rearWheel.setLinearVelocity(0f, 0f)
        rearWheel.angularVelocity = 0f

        frontWheel.setTransform(x + 0.74f, safeY - 0.36f, 0f)
        frontWheel.setLinearVelocity(0f, 0f)
        frontWheel.angularVelocity = 0f

        prevChassisAngle = 0f
    }

    fun dispose() {
        world?.dispose()
        world = null
        movingPlatforms.clear()
        boostFixtureSet.clear()
        terrainFixtureSet.clear()
    }

    companion object {
        private const val CAT_TERRAIN: Short = 0x0001
        private const val CAT_BIKE: Short = 0x0002
        private const val CAT_RIDER_HEAD: Short = 0x0004
        private const val TAG_CHASSIS = "chassis"
        private const val TAG_FRONT_WHEEL = "front_wheel"
        private const val TAG_REAR_WHEEL = "rear_wheel"
        private const val TAG_RIDER_HEAD = "rider_head"
    }
}
