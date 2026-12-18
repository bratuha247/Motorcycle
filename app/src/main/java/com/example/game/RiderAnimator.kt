package com.example.game

import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.example.model.RiderAnimState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Drives all 12 physics-connected character & motorcycle animations:
 * 1. Idle, 2. Acceleration, 3. Braking, 4. Front wheel lift, 5. Back wheel lift,
 * 6. Jump, 7. Landing compression, 8. Forward rotation, 9. Backward rotation,
 * 10. Crash separation/ragdoll, 11. Victory fist-pump, 12. Wheel spin rotation.
 */
class RiderAnimator {

    data class Pose(
        val hipOffsetX: Float = 0f,
        val hipOffsetY: Float = 0f,
        val torsoAngleDeg: Float = -14f,
        val headAngleDeg: Float = -4f,
        val thighAngleDeg: Float = -35f,
        val shinAngleDeg: Float = -82f,
        val upperArmAngleDeg: Float = 16f,
        val forearmAngleDeg: Float = -6f,
        val victoryArmAngleDeg: Float = 0f,
        val showVictoryPump: Boolean = false
    )

    private var animTimer = 0f
    private var landingImpulse = 0f
    private var currentPose = Pose()

    // Crash ragdoll state
    var crashed = false
        private set
    private var ragdollX = 0f
    private var ragdollY = 0f
    private var ragdollVx = 0f
    private var ragdollVy = 0f
    private var ragdollAngle = 0f
    private var ragdollSpin = 0f

    fun triggerLanding(intensity: Float) {
        landingImpulse = intensity.coerceIn(0.3f, 1.0f)
    }

    fun triggerCrash(riderWorldX: Float, riderWorldY: Float, bikeVx: Float, bikeVy: Float) {
        crashed = true
        ragdollX = riderWorldX
        ragdollY = riderWorldY
        ragdollVx = bikeVx * 0.75f + 1.5f
        ragdollVy = (bikeVy * 0.5f + 5.8f).coerceAtLeast(4.5f)
        ragdollAngle = 15f
        ragdollSpin = -340f
    }

    fun reset() {
        crashed = false
        landingImpulse = 0f
        animTimer = 0f
        currentPose = Pose()
    }

    fun update(dt: Float, state: RiderAnimState) {
        animTimer += dt
        if (landingImpulse > 0f) {
            landingImpulse = (landingImpulse - dt * 3.4f).coerceAtLeast(0f)
        }

        if (crashed) {
            ragdollVy -= 18f * dt
            ragdollX += ragdollVx * dt
            ragdollY += ragdollVy * dt
            ragdollAngle += ragdollSpin * dt
            if (ragdollY < -15f) ragdollVy = 0f
            return
        }

        val breath = sin(animTimer * 4.5f) * 0.025f
        val compressY = -landingImpulse * 0.16f

        val target = when (state) {
            RiderAnimState.IDLE -> Pose(
                hipOffsetX = 0f,
                hipOffsetY = breath,
                torsoAngleDeg = -14f + sin(animTimer * 3f) * 2f,
                headAngleDeg = -4f + sin(animTimer * 3f) * 1.5f,
                thighAngleDeg = -34f,
                shinAngleDeg = -84f,
                upperArmAngleDeg = 18f,
                forearmAngleDeg = -8f
            )
            RiderAnimState.ACCELERATING -> Pose(
                hipOffsetX = 0.05f,
                hipOffsetY = -0.04f + compressY,
                torsoAngleDeg = -28f, // Lean forward over tank
                headAngleDeg = 8f,
                thighAngleDeg = -28f,
                shinAngleDeg = -88f,
                upperArmAngleDeg = 32f,
                forearmAngleDeg = -12f
            )
            RiderAnimState.BRAKING -> Pose(
                hipOffsetX = -0.10f,
                hipOffsetY = 0.02f + compressY,
                torsoAngleDeg = 10f, // Brace back against deceleration
                headAngleDeg = -6f,
                thighAngleDeg = -40f,
                shinAngleDeg = -76f,
                upperArmAngleDeg = 6f,
                forearmAngleDeg = 4f
            )
            RiderAnimState.FRONT_WHEEL_LIFT -> Pose(
                hipOffsetX = -0.14f,
                hipOffsetY = 0.05f,
                torsoAngleDeg = 16f, // Shift weight back for wheelie
                headAngleDeg = -14f,
                thighAngleDeg = -44f,
                shinAngleDeg = -74f,
                upperArmAngleDeg = -4f,
                forearmAngleDeg = 12f
            )
            RiderAnimState.BACK_WHEEL_LIFT -> Pose(
                hipOffsetX = 0.14f,
                hipOffsetY = 0.04f,
                torsoAngleDeg = -34f, // Weight over front wheel for stoppie
                headAngleDeg = 12f,
                thighAngleDeg = -22f,
                shinAngleDeg = -96f,
                upperArmAngleDeg = 38f,
                forearmAngleDeg = -16f
            )
            RiderAnimState.JUMP -> Pose(
                hipOffsetX = -0.02f,
                hipOffsetY = 0.14f, // Stand/tuck off seat
                torsoAngleDeg = -22f,
                headAngleDeg = 4f,
                thighAngleDeg = -18f,
                shinAngleDeg = -98f,
                upperArmAngleDeg = 28f,
                forearmAngleDeg = -14f
            )
            RiderAnimState.LANDING -> Pose(
                hipOffsetX = 0f,
                hipOffsetY = -0.14f + compressY,
                torsoAngleDeg = -32f,
                headAngleDeg = 6f,
                thighAngleDeg = -16f,
                shinAngleDeg = -102f,
                upperArmAngleDeg = 40f,
                forearmAngleDeg = -20f
            )
            RiderAnimState.ROTATE_FORWARD -> Pose(
                hipOffsetX = 0.10f,
                hipOffsetY = 0.06f,
                torsoAngleDeg = -42f, // Aerodynamic frontflip tuck
                headAngleDeg = -18f,
                thighAngleDeg = -10f,
                shinAngleDeg = -110f,
                upperArmAngleDeg = 46f,
                forearmAngleDeg = -24f
            )
            RiderAnimState.ROTATE_BACKWARD -> Pose(
                hipOffsetX = -0.12f,
                hipOffsetY = 0.12f,
                torsoAngleDeg = 20f, // Open chest backflip whip
                headAngleDeg = -16f,
                thighAngleDeg = -46f,
                shinAngleDeg = -70f,
                upperArmAngleDeg = -6f,
                forearmAngleDeg = 16f
            )
            RiderAnimState.CRASH -> currentPose
            RiderAnimState.VICTORY -> Pose(
                hipOffsetX = -0.04f,
                hipOffsetY = 0.12f + sin(animTimer * 8f) * 0.04f,
                torsoAngleDeg = 4f,
                headAngleDeg = -6f,
                thighAngleDeg = -34f,
                shinAngleDeg = -84f,
                upperArmAngleDeg = 14f,
                forearmAngleDeg = 4f,
                victoryArmAngleDeg = 125f + sin(animTimer * 12f) * 18f,
                showVictoryPump = true
            )
        }

        val lerp = (dt * 12f).coerceIn(0f, 1f)
        currentPose = Pose(
            hipOffsetX = currentPose.hipOffsetX + (target.hipOffsetX - currentPose.hipOffsetX) * lerp,
            hipOffsetY = currentPose.hipOffsetY + (target.hipOffsetY - currentPose.hipOffsetY) * lerp,
            torsoAngleDeg = currentPose.torsoAngleDeg + (target.torsoAngleDeg - currentPose.torsoAngleDeg) * lerp,
            headAngleDeg = currentPose.headAngleDeg + (target.headAngleDeg - currentPose.headAngleDeg) * lerp,
            thighAngleDeg = currentPose.thighAngleDeg + (target.thighAngleDeg - currentPose.thighAngleDeg) * lerp,
            shinAngleDeg = currentPose.shinAngleDeg + (target.shinAngleDeg - currentPose.shinAngleDeg) * lerp,
            upperArmAngleDeg = currentPose.upperArmAngleDeg + (target.upperArmAngleDeg - currentPose.upperArmAngleDeg) * lerp,
            forearmAngleDeg = currentPose.forearmAngleDeg + (target.forearmAngleDeg - currentPose.forearmAngleDeg) * lerp,
            victoryArmAngleDeg = target.victoryArmAngleDeg,
            showVictoryPump = target.showVictoryPump
        )
    }

    fun render(
        batch: SpriteBatch,
        sprites: BikeSpriteSet,
        chassisX: Float,
        chassisY: Float,
        chassisAngleDeg: Float,
        frontWheelX: Float,
        frontWheelY: Float,
        frontWheelAngleDeg: Float,
        rearWheelX: Float,
        rearWheelY: Float,
        rearWheelAngleDeg: Float
    ) {
        // 1. Rear Swingarm connecting chassis pivot to rear wheel axle
        drawSpriteCentered(
            batch, sprites.swingarm,
            (chassisX + rearWheelX) * 0.5f, (chassisY + rearWheelY) * 0.5f - 0.04f,
            0.96f, 0.34f,
            chassisAngleDeg
        )

        // 2. Front Fork connecting headtube to front wheel axle
        val rad = chassisAngleDeg * PI.toFloat() / 180f
        val forkTopX = chassisX + cos(rad) * 0.58f - sin(rad) * 0.35f
        val forkTopY = chassisY + sin(rad) * 0.58f + cos(rad) * 0.35f
        drawSpriteCentered(
            batch, sprites.frontFork,
            (forkTopX + frontWheelX) * 0.5f, (forkTopY + frontWheelY) * 0.5f,
            0.46f, 1.02f,
            chassisAngleDeg - 18f
        )

        // 3. Wheels (Animation #12: Wheel spinning synchronized with Box2D angular velocity)
        drawSpriteCentered(batch, sprites.wheelRear, rearWheelX, rearWheelY, 0.90f, 0.90f, rearWheelAngleDeg)
        drawSpriteCentered(batch, sprites.wheelFront, frontWheelX, frontWheelY, 0.90f, 0.90f, frontWheelAngleDeg)

        // 4. Main Motorcycle Chassis Body
        drawSpriteCentered(batch, sprites.bikeBody, chassisX, chassisY + 0.14f, 2.30f, 1.32f, chassisAngleDeg)

        // 5. Rider (either attached to chassis kinematics OR separated in ragdoll crash)
        if (crashed) {
            renderCrashedRider(batch, sprites)
        } else {
            renderAttachedRider(batch, sprites, chassisX, chassisY, chassisAngleDeg)
        }
    }

    private fun renderAttachedRider(
        batch: SpriteBatch,
        sprites: BikeSpriteSet,
        chassisX: Float,
        chassisY: Float,
        chassisAngleDeg: Float
    ) {
        val rad = chassisAngleDeg * PI.toFloat() / 180f
        val cosA = cos(rad)
        val sinA = sin(rad)

        fun toWorld(lx: Float, ly: Float): Pair<Float, Float> {
            return (chassisX + lx * cosA - ly * sinA) to (chassisY + lx * sinA + ly * cosA)
        }

        val hipLx = -0.22f + currentPose.hipOffsetX
        val hipLy = 0.44f + currentPose.hipOffsetY
        val (hipWx, hipWy) = toWorld(hipLx, hipLy)

        // Thigh + Knee
        val thighAng = chassisAngleDeg + currentPose.thighAngleDeg
        val thighRad = thighAng * PI.toFloat() / 180f
        val kneeWx = hipWx + cos(thighRad) * 0.40f
        val kneeWy = hipWy + sin(thighRad) * 0.40f
        drawSpriteCentered(batch, sprites.thigh, (hipWx + kneeWx) * 0.5f, (hipWy + kneeWy) * 0.5f, 0.54f, 0.30f, thighAng)

        // Shin + Racing Boot
        val shinAng = chassisAngleDeg + currentPose.shinAngleDeg
        val shinRad = shinAng * PI.toFloat() / 180f
        val bootWx = kneeWx + cos(shinRad) * 0.34f
        val bootWy = kneeWy + sin(shinRad) * 0.34f
        drawSpriteCentered(batch, sprites.shinBoot, (kneeWx + bootWx) * 0.5f, (kneeWy + bootWy) * 0.5f, 0.44f, 0.64f, shinAng + 90f)

        // Torso Jacket
        val torsoAng = chassisAngleDeg + currentPose.torsoAngleDeg
        val torsoRad = (torsoAng + 90f) * PI.toFloat() / 180f
        val shoulderWx = hipWx + cos(torsoRad) * 0.52f
        val shoulderWy = hipWy + sin(torsoRad) * 0.52f
        drawSpriteCentered(batch, sprites.torso, (hipWx + shoulderWx) * 0.5f, (hipWy + shoulderWy) * 0.5f, 0.66f, 0.78f, torsoAng)

        // Helmet (with visor)
        val headAng = chassisAngleDeg + currentPose.headAngleDeg
        val headWx = shoulderWx + cos(torsoRad) * 0.28f
        val headWy = shoulderWy + sin(torsoRad) * 0.28f
        drawSpriteCentered(batch, sprites.helmet, headWx, headWy, 0.58f, 0.58f, headAng)

        // Arms (either gripping bars OR victory fist pump!)
        val armAng = if (currentPose.showVictoryPump) {
            chassisAngleDeg + currentPose.victoryArmAngleDeg
        } else {
            chassisAngleDeg + currentPose.upperArmAngleDeg
        }
        val armRad = armAng * PI.toFloat() / 180f
        val elbowWx = shoulderWx + cos(armRad) * 0.34f
        val elbowWy = shoulderWy + sin(armRad) * 0.34f
        drawSpriteCentered(batch, sprites.upperArm, (shoulderWx + elbowWx) * 0.5f, (shoulderWy + elbowWy) * 0.5f, 0.44f, 0.24f, armAng)

        val forearmAng = if (currentPose.showVictoryPump) {
            armAng + 18f
        } else {
            chassisAngleDeg + currentPose.forearmAngleDeg
        }
        val forearmRad = forearmAng * PI.toFloat() / 180f
        val handWx = elbowWx + cos(forearmRad) * 0.36f
        val handWy = elbowWy + sin(forearmRad) * 0.36f
        drawSpriteCentered(batch, sprites.forearmGlove, (elbowWx + handWx) * 0.5f, (elbowWy + handWy) * 0.5f, 0.48f, 0.24f, forearmAng)
    }

    private fun renderCrashedRider(batch: SpriteBatch, sprites: BikeSpriteSet) {
        drawSpriteCentered(batch, sprites.thigh, ragdollX - 0.16f, ragdollY - 0.18f, 0.52f, 0.28f, ragdollAngle + 45f)
        drawSpriteCentered(batch, sprites.shinBoot, ragdollX - 0.36f, ragdollY - 0.34f, 0.42f, 0.60f, ragdollAngle + 115f)
        drawSpriteCentered(batch, sprites.torso, ragdollX, ragdollY, 0.66f, 0.76f, ragdollAngle)
        drawSpriteCentered(batch, sprites.upperArm, ragdollX + 0.18f, ragdollY + 0.22f, 0.44f, 0.24f, ragdollAngle - 40f)
        drawSpriteCentered(batch, sprites.forearmGlove, ragdollX + 0.42f, ragdollY + 0.34f, 0.46f, 0.24f, ragdollAngle - 20f)
        drawSpriteCentered(batch, sprites.helmet, ragdollX + 0.08f, ragdollY + 0.44f, 0.56f, 0.56f, ragdollAngle * 1.15f)
    }

    private fun drawSpriteCentered(
        batch: SpriteBatch,
        region: TextureRegion,
        worldX: Float,
        worldY: Float,
        width: Float,
        height: Float,
        angleDeg: Float
    ) {
        batch.draw(
            region,
            worldX - width * 0.5f,
            worldY - height * 0.5f,
            width * 0.5f,
            height * 0.5f,
            width,
            height,
            1f,
            1f,
            angleDeg
        )
    }
}
