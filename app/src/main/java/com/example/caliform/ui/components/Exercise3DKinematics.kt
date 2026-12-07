package com.example.caliform.ui.components

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class Vec3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(other: Vec3): Vec3 = Vec3(x + other.x, y + other.y, z + other.z)
    operator fun minus(other: Vec3): Vec3 = Vec3(x - other.x, y - other.y, z - other.z)
    operator fun times(scalar: Float): Vec3 = Vec3(x * scalar, y * scalar, z * scalar)

    fun length(): Float = sqrt(x * x + y * y + z * z)

    fun normalized(): Vec3 {
        val len = length()
        return if (len > 1e-5f) Vec3(x / len, y / len, z / len) else Vec3(0f, 1f, 0f)
    }

    fun dot(other: Vec3): Float = x * other.x + y * other.y + z * other.z

    fun cross(other: Vec3): Vec3 = Vec3(
        y * other.z - z * other.y,
        z * other.x - x * other.z,
        x * other.y - y * other.x
    )
}

enum class ApparatusType {
    LOW_BAR_175,
    HIGH_BAR_225,
    PARALLEL_BARS_100,
    AB_BENCH,
    FLOOR
}

enum class ActiveMuscleZone {
    CHEST_ARMS,
    BACK_ARMS,
    CORE,
    LEGS,
    FULL_BODY
}

data class Exercise3DPose(
    val apparatus: ApparatusType,
    val activeZone: ActiveMuscleZone,
    val focusCenter: Vec3,
    val head: Vec3,
    val neck: Vec3,
    val chest: Vec3,
    val pelvis: Vec3,
    val leftShoulder: Vec3,
    val rightShoulder: Vec3,
    val leftElbow: Vec3,
    val rightElbow: Vec3,
    val leftHand: Vec3,
    val rightHand: Vec3,
    val leftHip: Vec3,
    val rightHip: Vec3,
    val leftKnee: Vec3,
    val rightKnee: Vec3,
    val leftFoot: Vec3,
    val rightFoot: Vec3,
    val barHeightY: Float = 0f
)

object Exercise3DKinematics {

    private const val UPPER_ARM_LEN = 0.29f
    private const val FOREARM_LEN = 0.27f
    private const val THIGH_LEN = 0.42f
    private const val SHIN_LEN = 0.41f
    private const val SHOULDER_HALF_W = 0.22f
    private const val HIP_HALF_W = 0.12f

    fun pingPongProgress(rawPhase: Float): Float {
        val wrapped = ((rawPhase % 1f) + 1f) % 1f
        val tri = if (wrapped <= 0.5f) wrapped * 2f else (1f - wrapped) * 2f
        // Smooth easeInOutSine
        return (0.5f * (1f - cos(tri * PI.toFloat())))
    }

    fun computePose(
        exerciseId: String,
        visualType: String,
        progress: Float
    ): Exercise3DPose {
        val t = progress.coerceIn(0f, 1f)
        return when (exerciseId) {
            "remada_barra_175" -> poseAustralianRow(t)
            "flexao_barra_175" -> poseInclineBarPushup(t)
            "pushup_solo" -> poseFloorPushup(t)
            "abdominais_banco" -> poseBenchCrunch(t)
            "elevacao_pernas_banco" -> poseBenchLegRaise(t)
            "dragon_flag_banco" -> poseDragonFlag(t)
            "suporte_paralelas_1m" -> poseParallelSupport(t)
            "dips_paralelas_1m" -> poseParallelDips(t)
            "lsit_paralelas_1m" -> poseParallelLSit(t)
            "elevacoes_barra_225" -> posePullUp(t)
            "elevacao_pernas_barra_225" -> poseHangingLegRaise(t)
            "muscle_up_barra_225" -> poseMuscleUp(t)
            "squat_solo" -> poseDeepSquat(t)
            "plank_solo" -> poseHollowPlank(t)
            "pistol_squat" -> posePistolSquat(t)
            else -> when (visualType.lowercase()) {
                "pushup" -> poseFloorPushup(t)
                "pullup" -> posePullUp(t)
                "dip" -> poseParallelDips(t)
                "lsit" -> poseParallelLSit(t)
                "muscleup" -> poseMuscleUp(t)
                "squat" -> poseDeepSquat(t)
                "handstand" -> poseHandstand(t)
                else -> poseHollowPlank(t)
            }
        }
    }

    private fun poseAustralianRow(t: Float): Exercise3DPose {
        val barY = 1.05f
        val barZ = 0.25f
        val bodyAngle = lerp(0.52f, 0.92f, t) // radians above floor from feet pivot
        val feetPivot = Vec3(0f, 0.06f, -0.78f)
        val dir = Vec3(0f, sin(bodyAngle), cos(bodyAngle)).normalized()
        val pelvis = feetPivot + dir * 0.88f
        val chest = feetPivot + dir * 1.32f
        val neck = feetPivot + dir * 1.44f
        val head = feetPivot + dir * 1.59f

        val lHand = Vec3(-0.24f, barY, barZ)
        val rHand = Vec3(0.24f, barY, barZ)
        val lSh = chest + Vec3(-SHOULDER_HALF_W, 0f, 0f)
        val rSh = chest + Vec3(SHOULDER_HALF_W, 0f, 0f)
        val lEl = solveTwoBoneIk(lSh, lHand, UPPER_ARM_LEN, FOREARM_LEN, Vec3(-0.35f, -0.6f, -0.7f))
        val rEl = solveTwoBoneIk(rSh, rHand, UPPER_ARM_LEN, FOREARM_LEN, Vec3(0.35f, -0.6f, -0.7f))

        val lHip = pelvis + Vec3(-HIP_HALF_W, 0f, 0f)
        val rHip = pelvis + Vec3(HIP_HALF_W, 0f, 0f)
        val lFoot = feetPivot + Vec3(-HIP_HALF_W, 0f, 0f)
        val rFoot = feetPivot + Vec3(HIP_HALF_W, 0f, 0f)
        val lKnee = lerpVec3(lHip, lFoot, 0.5f)
        val rKnee = lerpVec3(rHip, rFoot, 0.5f)

        return Exercise3DPose(
            apparatus = ApparatusType.LOW_BAR_175,
            activeZone = ActiveMuscleZone.BACK_ARMS,
            focusCenter = Vec3(0f, 0.65f, -0.15f),
            head = head, neck = neck, chest = chest, pelvis = pelvis,
            leftShoulder = lSh, rightShoulder = rSh,
            leftElbow = lEl, rightElbow = rEl,
            leftHand = lHand, rightHand = rHand,
            leftHip = lHip, rightHip = rHip,
            leftKnee = lKnee, rightKnee = rKnee,
            leftFoot = lFoot, rightFoot = rFoot,
            barHeightY = barY
        )
    }

    private fun poseInclineBarPushup(t: Float): Exercise3DPose {
        val barY = 0.96f
        val barZ = 0.35f
        val bodyAngle = lerp(0.84f, 0.50f, t)
        val feetPivot = Vec3(0f, 0.06f, -0.78f)
        val dir = Vec3(0f, sin(bodyAngle), cos(bodyAngle)).normalized()
        val pelvis = feetPivot + dir * 0.86f
        val chest = feetPivot + dir * 1.30f
        val neck = feetPivot + dir * 1.42f
        val head = feetPivot + dir * 1.56f

        val lHand = Vec3(-0.24f, barY, barZ)
        val rHand = Vec3(0.24f, barY, barZ)
        val lSh = chest + Vec3(-SHOULDER_HALF_W, 0f, 0f)
        val rSh = chest + Vec3(SHOULDER_HALF_W, 0f, 0f)
        val lEl = solveTwoBoneIk(lSh, lHand, UPPER_ARM_LEN, FOREARM_LEN, Vec3(-0.55f, 0.25f, -0.8f))
        val rEl = solveTwoBoneIk(rSh, rHand, UPPER_ARM_LEN, FOREARM_LEN, Vec3(0.55f, 0.25f, -0.8f))

        val lHip = pelvis + Vec3(-HIP_HALF_W, 0f, 0f)
        val rHip = pelvis + Vec3(HIP_HALF_W, 0f, 0f)
        val lFoot = feetPivot + Vec3(-HIP_HALF_W, 0f, 0f)
        val rFoot = feetPivot + Vec3(HIP_HALF_W, 0f, 0f)
        val lKnee = lerpVec3(lHip, lFoot, 0.5f)
        val rKnee = lerpVec3(rHip, rFoot, 0.5f)

        return Exercise3DPose(
            apparatus = ApparatusType.LOW_BAR_175,
            activeZone = ActiveMuscleZone.CHEST_ARMS,
            focusCenter = Vec3(0f, 0.72f, -0.15f),
            head = head, neck = neck, chest = chest, pelvis = pelvis,
            leftShoulder = lSh, rightShoulder = rSh,
            leftElbow = lEl, rightElbow = rEl,
            leftHand = lHand, rightHand = rHand,
            leftHip = lHip, rightHip = rHip,
            leftKnee = lKnee, rightKnee = rKnee,
            leftFoot = lFoot, rightFoot = rFoot,
            barHeightY = barY
        )
    }

    private fun poseFloorPushup(t: Float): Exercise3DPose {
        val bodyAngle = lerp(0.36f, 0.11f, t)
        val feetPivot = Vec3(0f, 0.06f, -0.78f)
        val dir = Vec3(0f, sin(bodyAngle), cos(bodyAngle)).normalized()
        val pelvis = feetPivot + dir * 0.85f
        val chest = feetPivot + dir * 1.30f
        val neck = feetPivot + dir * 1.42f
        val head = feetPivot + dir * 1.56f + Vec3(0f, 0.03f, 0f)

        val handZ = 0.45f
        val lHand = Vec3(-0.24f, 0.03f, handZ)
        val rHand = Vec3(0.24f, 0.03f, handZ)
        val lSh = chest + Vec3(-SHOULDER_HALF_W, 0f, 0f)
        val rSh = chest + Vec3(SHOULDER_HALF_W, 0f, 0f)
        // Cotovelos a 45 graus para tras e fora
        val lEl = solveTwoBoneIk(lSh, lHand, UPPER_ARM_LEN, FOREARM_LEN, Vec3(-0.55f, 0.45f, -0.70f))
        val rEl = solveTwoBoneIk(rSh, rHand, UPPER_ARM_LEN, FOREARM_LEN, Vec3(0.55f, 0.45f, -0.70f))

        val lHip = pelvis + Vec3(-HIP_HALF_W, 0f, 0f)
        val rHip = pelvis + Vec3(HIP_HALF_W, 0f, 0f)
        val lFoot = feetPivot + Vec3(-HIP_HALF_W, 0f, 0f)
        val rFoot = feetPivot + Vec3(HIP_HALF_W, 0f, 0f)
        val lKnee = lerpVec3(lHip, lFoot, 0.5f)
        val rKnee = lerpVec3(rHip, rFoot, 0.5f)

        return Exercise3DPose(
            apparatus = ApparatusType.FLOOR,
            activeZone = ActiveMuscleZone.CHEST_ARMS,
            focusCenter = Vec3(0f, 0.28f, -0.10f),
            head = head, neck = neck, chest = chest, pelvis = pelvis,
            leftShoulder = lSh, rightShoulder = rSh,
            leftElbow = lEl, rightElbow = rEl,
            leftHand = lHand, rightHand = rHand,
            leftHip = lHip, rightHip = rHip,
            leftKnee = lKnee, rightKnee = rKnee,
            leftFoot = lFoot, rightFoot = rFoot
        )
    }

    private fun poseBenchCrunch(t: Float): Exercise3DPose {
        val pelvis = Vec3(0f, 0.42f, -0.10f)
        val torsoAngle = lerp(0.28f, 1.15f, t) // curl up from bench surface
        val backDir = Vec3(0f, sin(torsoAngle), -cos(torsoAngle)).normalized()
        val chest = pelvis + backDir * 0.46f
        val neck = pelvis + backDir * 0.58f
        val head = pelvis + backDir * 0.72f + Vec3(0f, 0.04f * t, 0.05f * t)

        val lSh = chest + Vec3(-SHOULDER_HALF_W, 0f, 0f)
        val rSh = chest + Vec3(SHOULDER_HALF_W, 0f, 0f)
        val lHand = head + Vec3(-0.12f, -0.02f, 0.03f)
        val rHand = head + Vec3(0.12f, -0.02f, 0.03f)
        val lEl = solveTwoBoneIk(lSh, lHand, UPPER_ARM_LEN, FOREARM_LEN, Vec3(-0.7f, 0.4f, 0.5f))
        val rEl = solveTwoBoneIk(rSh, rHand, UPPER_ARM_LEN, FOREARM_LEN, Vec3(0.7f, 0.4f, 0.5f))

        val lHip = pelvis + Vec3(-HIP_HALF_W, 0f, 0f)
        val rHip = pelvis + Vec3(HIP_HALF_W, 0f, 0f)
        val lKnee = Vec3(-HIP_HALF_W, 0.64f, 0.25f)
        val rKnee = Vec3(HIP_HALF_W, 0.64f, 0.25f)
        val lFoot = Vec3(-HIP_HALF_W, 0.50f, 0.58f)
        val rFoot = Vec3(HIP_HALF_W, 0.50f, 0.58f)

        return Exercise3DPose(
            apparatus = ApparatusType.AB_BENCH,
            activeZone = ActiveMuscleZone.CORE,
            focusCenter = Vec3(0f, 0.56f, 0.02f),
            head = head, neck = neck, chest = chest, pelvis = pelvis,
            leftShoulder = lSh, rightShoulder = rSh,
            leftElbow = lEl, rightElbow = rEl,
            leftHand = lHand, rightHand = rHand,
            leftHip = lHip, rightHip = rHip,
            leftKnee = lKnee, rightKnee = rKnee,
            leftFoot = lFoot, rightFoot = rFoot
        )
    }

    private fun poseBenchLegRaise(t: Float): Exercise3DPose {
        val benchSlope = 0.26f
        val chest = Vec3(0f, 0.56f, 0.25f)
        val neck = chest + Vec3(0f, 0.03f, 0.12f)
        val head = neck + Vec3(0f, 0.04f, 0.14f)
        val pelvisLift = if (t > 0.75f) (t - 0.75f) * 0.40f else 0f
        val pelvis = Vec3(0f, 0.44f + pelvisLift, -0.20f)

        val lSh = chest + Vec3(-SHOULDER_HALF_W, 0f, 0f)
        val rSh = chest + Vec3(SHOULDER_HALF_W, 0f, 0f)
        val lHand = Vec3(-0.18f, 0.64f, 0.58f)
        val rHand = Vec3(0.18f, 0.64f, 0.58f)
        val lEl = solveTwoBoneIk(lSh, lHand, UPPER_ARM_LEN, FOREARM_LEN, Vec3(-0.4f, 0.6f, 0.2f))
        val rEl = solveTwoBoneIk(rSh, rHand, UPPER_ARM_LEN, FOREARM_LEN, Vec3(0.4f, 0.6f, 0.2f))

        val legAngle = lerp(-benchSlope + 0.08f, 1.52f, t)
        val legDir = Vec3(0f, sin(legAngle), -cos(legAngle)).normalized()
        val lHip = pelvis + Vec3(-HIP_HALF_W, 0f, 0f)
        val rHip = pelvis + Vec3(HIP_HALF_W, 0f, 0f)
        val lKnee = lHip + legDir * THIGH_LEN
        val rKnee = rHip + legDir * THIGH_LEN
        val lFoot = lKnee + legDir * SHIN_LEN
        val rFoot = rKnee + legDir * SHIN_LEN

        return Exercise3DPose(
            apparatus = ApparatusType.AB_BENCH,
            activeZone = ActiveMuscleZone.CORE,
            focusCenter = Vec3(0f, 0.65f, -0.10f),
            head = head, neck = neck, chest = chest, pelvis = pelvis,
            leftShoulder = lSh, rightShoulder = rSh,
            leftElbow = lEl, rightElbow = rEl,
            leftHand = lHand, rightHand = rHand,
            leftHip = lHip, rightHip = rHip,
            leftKnee = lKnee, rightKnee = rKnee,
            leftFoot = lFoot, rightFoot = rFoot
        )
    }

    private fun poseDragonFlag(t: Float): Exercise3DPose {
        val shoulderAnchor = Vec3(0f, 0.58f, 0.30f)
        val neck = shoulderAnchor + Vec3(0f, 0.02f, 0.12f)
        val head = neck + Vec3(0f, 0.03f, 0.14f)
        val bodyAngle = lerp(1.38f, 0.38f, t) // vertical to nearly parallel to bench
        val dir = Vec3(0f, sin(bodyAngle), -cos(bodyAngle)).normalized()
        val chest = shoulderAnchor
        val pelvis = chest + dir * 0.48f

        val lSh = chest + Vec3(-SHOULDER_HALF_W, 0f, 0f)
        val rSh = chest + Vec3(SHOULDER_HALF_W, 0f, 0f)
        val lHand = Vec3(-0.18f, 0.64f, 0.62f)
        val rHand = Vec3(0.18f, 0.64f, 0.62f)
        val lEl = solveTwoBoneIk(lSh, lHand, UPPER_ARM_LEN, FOREARM_LEN, Vec3(-0.4f, 0.7f, 0.3f))
        val rEl = solveTwoBoneIk(rSh, rHand, UPPER_ARM_LEN, FOREARM_LEN, Vec3(0.4f, 0.7f, 0.3f))

        val lHip = pelvis + Vec3(-HIP_HALF_W, 0f, 0f)
        val rHip = pelvis + Vec3(HIP_HALF_W, 0f, 0f)
        val lKnee = lHip + dir * THIGH_LEN
        val rKnee = rHip + dir * THIGH_LEN
        val lFoot = lKnee + dir * SHIN_LEN
        val rFoot = rKnee + dir * SHIN_LEN

        return Exercise3DPose(
            apparatus = ApparatusType.AB_BENCH,
            activeZone = ActiveMuscleZone.CORE,
            focusCenter = Vec3(0f, 0.85f, -0.05f),
            head = head, neck = neck, chest = chest, pelvis = pelvis,
            leftShoulder = lSh, rightShoulder = rSh,
            leftElbow = lEl, rightElbow = rEl,
            leftHand = lHand, rightHand = rHand,
            leftHip = lHip, rightHip = rHip,
            leftKnee = lKnee, rightKnee = rKnee,
            leftFoot = lFoot, rightFoot = rFoot
        )
    }

    private fun poseParallelSupport(t: Float): Exercise3DPose {
        val barY = 1.00f
        val barHalfW = 0.27f
        val scapulaPulse = sin(t * PI.toFloat()) * 0.025f
        val chest = Vec3(0f, 1.46f + scapulaPulse, 0f)
        val neck = chest + Vec3(0f, 0.13f, 0f)
        val head = neck + Vec3(0f, 0.15f, 0f)
        val pelvis = chest + Vec3(0f, -0.46f, 0f)

        val lSh = chest + Vec3(-SHOULDER_HALF_W, 0f, 0f)
        val rSh = chest + Vec3(SHOULDER_HALF_W, 0f, 0f)
        val lHand = Vec3(-barHalfW, barY, 0.02f)
        val rHand = Vec3(barHalfW, barY, 0.02f)
        val lEl = lerpVec3(lSh, lHand, 0.5f)
        val rEl = lerpVec3(rSh, rHand, 0.5f)

        val lHip = pelvis + Vec3(-HIP_HALF_W, 0f, 0f)
        val rHip = pelvis + Vec3(HIP_HALF_W, 0f, 0f)
        val lKnee = lHip + Vec3(0f, -THIGH_LEN, 0.04f)
        val rKnee = rHip + Vec3(0f, -THIGH_LEN, 0.04f)
        val lFoot = lKnee + Vec3(0f, -SHIN_LEN, -0.04f)
        val rFoot = rKnee + Vec3(0f, -SHIN_LEN, -0.04f)

        return Exercise3DPose(
            apparatus = ApparatusType.PARALLEL_BARS_100,
            activeZone = ActiveMuscleZone.CHEST_ARMS,
            focusCenter = Vec3(0f, 1.05f, 0f),
            head = head, neck = neck, chest = chest, pelvis = pelvis,
            leftShoulder = lSh, rightShoulder = rSh,
            leftElbow = lEl, rightElbow = rEl,
            leftHand = lHand, rightHand = rHand,
            leftHip = lHip, rightHip = rHip,
            leftKnee = lKnee, rightKnee = rKnee,
            leftFoot = lFoot, rightFoot = rFoot,
            barHeightY = barY
        )
    }

    private fun poseParallelDips(t: Float): Exercise3DPose {
        val barY = 1.00f
        val barHalfW = 0.27f
        val drop = t * 0.30f
        val forwardLean = t * 0.14f
        val chest = Vec3(0f, 1.48f - drop, forwardLean)
        val neck = chest + Vec3(0f, 0.13f, forwardLean * 0.15f)
        val head = neck + Vec3(0f, 0.15f, forwardLean * 0.10f)
        val pelvis = chest + Vec3(0f, -0.45f, -forwardLean * 0.8f)

        val lSh = chest + Vec3(-SHOULDER_HALF_W, 0f, 0f)
        val rSh = chest + Vec3(SHOULDER_HALF_W, 0f, 0f)
        val lHand = Vec3(-barHalfW, barY, 0.02f)
        val rHand = Vec3(barHalfW, barY, 0.02f)
        val lEl = solveTwoBoneIk(lSh, lHand, UPPER_ARM_LEN, FOREARM_LEN, Vec3(-0.22f, 0.25f, -0.95f))
        val rEl = solveTwoBoneIk(rSh, rHand, UPPER_ARM_LEN, FOREARM_LEN, Vec3(0.22f, 0.25f, -0.95f))

        val lHip = pelvis + Vec3(-HIP_HALF_W, 0f, 0f)
        val rHip = pelvis + Vec3(HIP_HALF_W, 0f, 0f)
        val lKnee = lHip + Vec3(0f, -0.38f, -0.10f)
        val rKnee = rHip + Vec3(0f, -0.38f, -0.10f)
        val lFoot = lKnee + Vec3(0f, -0.32f, -0.22f)
        val rFoot = rKnee + Vec3(0f, -0.32f, -0.22f)

        return Exercise3DPose(
            apparatus = ApparatusType.PARALLEL_BARS_100,
            activeZone = ActiveMuscleZone.CHEST_ARMS,
            focusCenter = Vec3(0f, 1.02f, 0f),
            head = head, neck = neck, chest = chest, pelvis = pelvis,
            leftShoulder = lSh, rightShoulder = rSh,
            leftElbow = lEl, rightElbow = rEl,
            leftHand = lHand, rightHand = rHand,
            leftHip = lHip, rightHip = rHip,
            leftKnee = lKnee, rightKnee = rKnee,
            leftFoot = lFoot, rightFoot = rFoot,
            barHeightY = barY
        )
    }

    private fun poseParallelLSit(t: Float): Exercise3DPose {
        val barY = 1.00f
        val barHalfW = 0.27f
        val chest = Vec3(0f, 1.46f, -0.04f)
        val neck = chest + Vec3(0f, 0.13f, 0f)
        val head = neck + Vec3(0f, 0.15f, 0f)
        val pelvis = Vec3(0f, 1.02f, -0.02f)

        val lSh = chest + Vec3(-SHOULDER_HALF_W, 0f, 0f)
        val rSh = chest + Vec3(SHOULDER_HALF_W, 0f, 0f)
        val lHand = Vec3(-barHalfW, barY, 0.02f)
        val rHand = Vec3(barHalfW, barY, 0.02f)
        val lEl = lerpVec3(lSh, lHand, 0.5f)
        val rEl = lerpVec3(rSh, rHand, 0.5f)

        // Sutil oscilacao de tensao de 78 deg a 92 deg em L
        val legRaise = lerp(-0.08f, 0.03f, t)
        val lHip = pelvis + Vec3(-HIP_HALF_W, 0f, 0f)
        val rHip = pelvis + Vec3(HIP_HALF_W, 0f, 0f)
        val lKnee = lHip + Vec3(0f, legRaise * 0.5f, THIGH_LEN)
        val rKnee = rHip + Vec3(0f, legRaise * 0.5f, THIGH_LEN)
        val lFoot = lKnee + Vec3(0f, legRaise * 0.5f, SHIN_LEN)
        val rFoot = rKnee + Vec3(0f, legRaise * 0.5f, SHIN_LEN)

        return Exercise3DPose(
            apparatus = ApparatusType.PARALLEL_BARS_100,
            activeZone = ActiveMuscleZone.CORE,
            focusCenter = Vec3(0f, 1.12f, 0.18f),
            head = head, neck = neck, chest = chest, pelvis = pelvis,
            leftShoulder = lSh, rightShoulder = rSh,
            leftElbow = lEl, rightElbow = rEl,
            leftHand = lHand, rightHand = rHand,
            leftHip = lHip, rightHip = rHip,
            leftKnee = lKnee, rightKnee = rKnee,
            leftFoot = lFoot, rightFoot = rFoot,
            barHeightY = barY
        )
    }

    private fun posePullUp(t: Float): Exercise3DPose {
        val barY = 2.25f
        val pullUpHeight = t * 0.48f
        val chest = Vec3(0f, 1.66f + pullUpHeight, -0.05f * t)
        val neck = chest + Vec3(0f, 0.13f, 0f)
        val head = neck + Vec3(0f, 0.15f, 0f)
        val pelvis = chest + Vec3(0f, -0.46f, 0.03f)

        val lSh = chest + Vec3(-SHOULDER_HALF_W, 0f, 0f)
        val rSh = chest + Vec3(SHOULDER_HALF_W, 0f, 0f)
        val lHand = Vec3(-0.30f, barY, 0f)
        val rHand = Vec3(0.30f, barY, 0f)
        val lEl = solveTwoBoneIk(lSh, lHand, UPPER_ARM_LEN, FOREARM_LEN, Vec3(-0.7f, -0.2f, 0.35f))
        val rEl = solveTwoBoneIk(rSh, rHand, UPPER_ARM_LEN, FOREARM_LEN, Vec3(0.7f, -0.2f, 0.35f))

        val lHip = pelvis + Vec3(-HIP_HALF_W, 0f, 0f)
        val rHip = pelvis + Vec3(HIP_HALF_W, 0f, 0f)
        val lKnee = lHip + Vec3(0f, -THIGH_LEN, 0.08f)
        val rKnee = rHip + Vec3(0f, -THIGH_LEN, 0.08f)
        val lFoot = lKnee + Vec3(0f, -SHIN_LEN, 0.06f)
        val rFoot = rKnee + Vec3(0f, -SHIN_LEN, 0.06f)

        return Exercise3DPose(
            apparatus = ApparatusType.HIGH_BAR_225,
            activeZone = ActiveMuscleZone.BACK_ARMS,
            focusCenter = Vec3(0f, 1.55f, 0f),
            head = head, neck = neck, chest = chest, pelvis = pelvis,
            leftShoulder = lSh, rightShoulder = rSh,
            leftElbow = lEl, rightElbow = rEl,
            leftHand = lHand, rightHand = rHand,
            leftHip = lHip, rightHip = rHip,
            leftKnee = lKnee, rightKnee = rKnee,
            leftFoot = lFoot, rightFoot = rFoot,
            barHeightY = barY
        )
    }

    private fun poseHangingLegRaise(t: Float): Exercise3DPose {
        val barY = 2.25f
        val chest = Vec3(0f, 1.66f, -0.05f * t)
        val neck = chest + Vec3(0f, 0.13f, 0f)
        val head = neck + Vec3(0f, 0.15f, 0f)
        val pelvis = chest + Vec3(0f, -0.46f, 0.04f * t)

        val lSh = chest + Vec3(-SHOULDER_HALF_W, 0f, 0f)
        val rSh = chest + Vec3(SHOULDER_HALF_W, 0f, 0f)
        val lHand = Vec3(-0.27f, barY, 0f)
        val rHand = Vec3(0.27f, barY, 0f)
        val lEl = lerpVec3(lSh, lHand, 0.5f)
        val rEl = lerpVec3(rSh, rHand, 0.5f)

        val legRaiseAngle = lerp(-1.52f, 0.35f, t) // -87 deg down -> +20 deg above horizontal
        val legDir = Vec3(0f, sin(legRaiseAngle), cos(legRaiseAngle)).normalized()
        val lHip = pelvis + Vec3(-HIP_HALF_W, 0f, 0f)
        val rHip = pelvis + Vec3(HIP_HALF_W, 0f, 0f)
        val lKnee = lHip + legDir * THIGH_LEN
        val rKnee = rHip + legDir * THIGH_LEN
        val lFoot = lKnee + legDir * SHIN_LEN
        val rFoot = rKnee + legDir * SHIN_LEN

        return Exercise3DPose(
            apparatus = ApparatusType.HIGH_BAR_225,
            activeZone = ActiveMuscleZone.CORE,
            focusCenter = Vec3(0f, 1.48f, 0.10f),
            head = head, neck = neck, chest = chest, pelvis = pelvis,
            leftShoulder = lSh, rightShoulder = rSh,
            leftElbow = lEl, rightElbow = rEl,
            leftHand = lHand, rightHand = rHand,
            leftHip = lHip, rightHip = rHip,
            leftKnee = lKnee, rightKnee = rKnee,
            leftFoot = lFoot, rightFoot = rFoot,
            barHeightY = barY
        )
    }

    private fun poseMuscleUp(t: Float): Exercise3DPose {
        val barY = 2.05f
        // Fase 0..0.45: puxada explosiva em arco; 0.45..0.7: transicao; 0.7..1.0: lockout acima da barra
        val chestY: Float
        val chestZ: Float
        val elbowPole: Vec3
        when {
            t < 0.45f -> {
                val u = t / 0.45f
                chestY = lerp(1.46f, 2.04f, u)
                chestZ = lerp(0.0f, -0.16f, sin(u * PI.toFloat()))
                elbowPole = Vec3(0f, -0.4f, 0.9f)
            }
            t < 0.72f -> {
                val u = (t - 0.45f) / 0.27f
                chestY = lerp(2.04f, 2.22f, u)
                chestZ = lerp(-0.08f, 0.12f, u)
                elbowPole = Vec3(0f, 0.3f, -0.95f)
            }
            else -> {
                val u = (t - 0.72f) / 0.28f
                chestY = lerp(2.22f, 2.50f, u)
                chestZ = lerp(0.12f, 0.04f, u)
                elbowPole = Vec3(0f, 0.1f, -0.95f)
            }
        }
        val chest = Vec3(0f, chestY, chestZ)
        val neck = chest + Vec3(0f, 0.13f, 0f)
        val head = neck + Vec3(0f, 0.15f, 0f)
        val pelvis = chest + Vec3(0f, -0.45f, -chestZ * 0.5f)

        val lSh = chest + Vec3(-SHOULDER_HALF_W, 0f, 0f)
        val rSh = chest + Vec3(SHOULDER_HALF_W, 0f, 0f)
        val lHand = Vec3(-0.28f, barY, 0f)
        val rHand = Vec3(0.28f, barY, 0f)
        val lEl = solveTwoBoneIk(lSh, lHand, UPPER_ARM_LEN, FOREARM_LEN, Vec3(-0.45f, elbowPole.y, elbowPole.z))
        val rEl = solveTwoBoneIk(rSh, rHand, UPPER_ARM_LEN, FOREARM_LEN, Vec3(0.45f, elbowPole.y, elbowPole.z))

        val lHip = pelvis + Vec3(-HIP_HALF_W, 0f, 0f)
        val rHip = pelvis + Vec3(HIP_HALF_W, 0f, 0f)
        val legForward = if (t < 0.45f) 0.14f * (t / 0.45f) else 0.05f
        val lKnee = lHip + Vec3(0f, -THIGH_LEN, legForward)
        val rKnee = rHip + Vec3(0f, -THIGH_LEN, legForward)
        val lFoot = lKnee + Vec3(0f, -SHIN_LEN, 0f)
        val rFoot = rKnee + Vec3(0f, -SHIN_LEN, 0f)

        return Exercise3DPose(
            apparatus = ApparatusType.HIGH_BAR_225,
            activeZone = ActiveMuscleZone.FULL_BODY,
            focusCenter = Vec3(0f, 1.85f, 0f),
            head = head, neck = neck, chest = chest, pelvis = pelvis,
            leftShoulder = lSh, rightShoulder = rSh,
            leftElbow = lEl, rightElbow = rEl,
            leftHand = lHand, rightHand = rHand,
            leftHip = lHip, rightHip = rHip,
            leftKnee = lKnee, rightKnee = rKnee,
            leftFoot = lFoot, rightFoot = rFoot,
            barHeightY = barY
        )
    }

    private fun poseDeepSquat(t: Float): Exercise3DPose {
        val pelvisY = lerp(0.86f, 0.42f, t)
        val pelvisZ = lerp(0f, -0.22f, t)
        val pelvis = Vec3(0f, pelvisY, pelvisZ)
        val torsoLean = lerp(0.08f, 0.46f, t)
        val torsoDir = Vec3(0f, cos(torsoLean), sin(torsoLean)).normalized()
        val chest = pelvis + torsoDir * 0.44f
        val neck = chest + torsoDir * 0.13f
        val head = neck + torsoDir * 0.15f

        val lSh = chest + Vec3(-SHOULDER_HALF_W, 0f, 0f)
        val rSh = chest + Vec3(SHOULDER_HALF_W, 0f, 0f)
        // Bracos sobem a frente para contrapeso durante a descida
        val armForwardZ = lerp(0.08f, 0.48f, t)
        val armY = lerp(chest.y - 0.48f, chest.y + 0.02f, t)
        val lHand = Vec3(-SHOULDER_HALF_W * 0.9f, armY, chest.z + armForwardZ)
        val rHand = Vec3(SHOULDER_HALF_W * 0.9f, armY, chest.z + armForwardZ)
        val lEl = lerpVec3(lSh, lHand, 0.5f) + Vec3(-0.02f, -0.02f, 0f)
        val rEl = lerpVec3(rSh, rHand, 0.5f) + Vec3(0.02f, -0.02f, 0f)

        val lHip = pelvis + Vec3(-HIP_HALF_W, 0f, 0f)
        val rHip = pelvis + Vec3(HIP_HALF_W, 0f, 0f)
        val lFoot = Vec3(-0.18f, 0.04f, 0.04f)
        val rFoot = Vec3(0.18f, 0.04f, 0.04f)
        val lKnee = solveTwoBoneIk(lHip, lFoot, THIGH_LEN, SHIN_LEN, Vec3(-0.22f, 0.2f, 0.95f))
        val rKnee = solveTwoBoneIk(rHip, rFoot, THIGH_LEN, SHIN_LEN, Vec3(0.22f, 0.2f, 0.95f))

        return Exercise3DPose(
            apparatus = ApparatusType.FLOOR,
            activeZone = ActiveMuscleZone.LEGS,
            focusCenter = Vec3(0f, 0.78f, 0f),
            head = head, neck = neck, chest = chest, pelvis = pelvis,
            leftShoulder = lSh, rightShoulder = rSh,
            leftElbow = lEl, rightElbow = rEl,
            leftHand = lHand, rightHand = rHand,
            leftHip = lHip, rightHip = rHip,
            leftKnee = lKnee, rightKnee = rKnee,
            leftFoot = lFoot, rightFoot = rFoot
        )
    }

    private fun posePistolSquat(t: Float): Exercise3DPose {
        val pelvisY = lerp(0.86f, 0.34f, t)
        val pelvisZ = lerp(0f, -0.24f, t)
        val pelvis = Vec3(0f, pelvisY, pelvisZ)
        val torsoLean = lerp(0.10f, 0.56f, t)
        val torsoDir = Vec3(0f, cos(torsoLean), sin(torsoLean)).normalized()
        val chest = pelvis + torsoDir * 0.44f
        val neck = chest + torsoDir * 0.13f
        val head = neck + torsoDir * 0.15f

        val lSh = chest + Vec3(-SHOULDER_HALF_W, 0f, 0f)
        val rSh = chest + Vec3(SHOULDER_HALF_W, 0f, 0f)
        val lHand = Vec3(-0.18f, chest.y - 0.10f, chest.z + 0.46f)
        val rHand = Vec3(0.18f, chest.y - 0.10f, chest.z + 0.46f)
        val lEl = lerpVec3(lSh, lHand, 0.5f)
        val rEl = lerpVec3(rSh, rHand, 0.5f)

        val lHip = pelvis + Vec3(-HIP_HALF_W, 0f, 0f)
        val rHip = pelvis + Vec3(HIP_HALF_W, 0f, 0f)

        // Perna direita apoia no solo; perna esquerda estendida a frente
        val rFoot = Vec3(0.08f, 0.04f, 0.04f)
        val rKnee = solveTwoBoneIk(rHip, rFoot, THIGH_LEN, SHIN_LEN, Vec3(0.10f, 0.25f, 0.95f))

        val freeAngle = lerp(-0.95f, 0.12f, t)
        val freeDir = Vec3(0f, sin(freeAngle), cos(freeAngle)).normalized()
        val lKnee = lHip + freeDir * THIGH_LEN
        val lFoot = lKnee + freeDir * SHIN_LEN

        return Exercise3DPose(
            apparatus = ApparatusType.FLOOR,
            activeZone = ActiveMuscleZone.LEGS,
            focusCenter = Vec3(0f, 0.72f, 0.05f),
            head = head, neck = neck, chest = chest, pelvis = pelvis,
            leftShoulder = lSh, rightShoulder = rSh,
            leftElbow = lEl, rightElbow = rEl,
            leftHand = lHand, rightHand = rHand,
            leftHip = lHip, rightHip = rHip,
            leftKnee = lKnee, rightKnee = rKnee,
            leftFoot = lFoot, rightFoot = rFoot
        )
    }

    private fun poseHollowPlank(t: Float): Exercise3DPose {
        val pulse = sin(t * PI.toFloat()) * 0.015f
        val chest = Vec3(0f, 0.34f + pulse, 0.38f)
        val neck = Vec3(0f, 0.35f + pulse, 0.50f)
        val head = Vec3(0f, 0.35f + pulse, 0.64f)
        val pelvis = Vec3(0f, 0.30f + pulse, -0.08f)

        val lSh = chest + Vec3(-SHOULDER_HALF_W, 0f, 0f)
        val rSh = chest + Vec3(SHOULDER_HALF_W, 0f, 0f)
        val lEl = Vec3(-SHOULDER_HALF_W, 0.05f, 0.38f)
        val rEl = Vec3(SHOULDER_HALF_W, 0.05f, 0.38f)
        val lHand = Vec3(-0.18f, 0.04f, 0.64f)
        val rHand = Vec3(0.18f, 0.04f, 0.64f)

        val lHip = pelvis + Vec3(-HIP_HALF_W, 0f, 0f)
        val rHip = pelvis + Vec3(HIP_HALF_W, 0f, 0f)
        val lFoot = Vec3(-HIP_HALF_W, 0.06f, -0.86f)
        val rFoot = Vec3(HIP_HALF_W, 0.06f, -0.86f)
        val lKnee = lerpVec3(lHip, lFoot, 0.5f)
        val rKnee = lerpVec3(rHip, rFoot, 0.5f)

        return Exercise3DPose(
            apparatus = ApparatusType.FLOOR,
            activeZone = ActiveMuscleZone.CORE,
            focusCenter = Vec3(0f, 0.25f, -0.05f),
            head = head, neck = neck, chest = chest, pelvis = pelvis,
            leftShoulder = lSh, rightShoulder = rSh,
            leftElbow = lEl, rightElbow = rEl,
            leftHand = lHand, rightHand = rHand,
            leftHip = lHip, rightHip = rHip,
            leftKnee = lKnee, rightKnee = rKnee,
            leftFoot = lFoot, rightFoot = rFoot
        )
    }

    private fun poseHandstand(t: Float): Exercise3DPose {
        val swayZ = (t - 0.5f) * 0.04f
        val lHand = Vec3(-0.22f, 0.04f, 0f)
        val rHand = Vec3(0.22f, 0.04f, 0f)
        val chest = Vec3(0f, 0.62f, swayZ * 0.3f)
        val neck = Vec3(0f, 0.49f, swayZ * 0.2f)
        val head = Vec3(0f, 0.35f, swayZ * 0.2f)
        val pelvis = Vec3(0f, 1.08f, swayZ * 0.6f)

        val lSh = chest + Vec3(-SHOULDER_HALF_W, 0f, 0f)
        val rSh = chest + Vec3(SHOULDER_HALF_W, 0f, 0f)
        val lEl = lerpVec3(lSh, lHand, 0.5f)
        val rEl = lerpVec3(rSh, rHand, 0.5f)

        val lHip = pelvis + Vec3(-HIP_HALF_W, 0f, 0f)
        val rHip = pelvis + Vec3(HIP_HALF_W, 0f, 0f)
        val lKnee = lHip + Vec3(0f, THIGH_LEN, swayZ * 0.4f)
        val rKnee = rHip + Vec3(0f, THIGH_LEN, swayZ * 0.4f)
        val lFoot = lKnee + Vec3(0f, SHIN_LEN, swayZ * 0.4f)
        val rFoot = rKnee + Vec3(0f, SHIN_LEN, swayZ * 0.4f)

        return Exercise3DPose(
            apparatus = ApparatusType.FLOOR,
            activeZone = ActiveMuscleZone.FULL_BODY,
            focusCenter = Vec3(0f, 0.95f, 0f),
            head = head, neck = neck, chest = chest, pelvis = pelvis,
            leftShoulder = lSh, rightShoulder = rSh,
            leftElbow = lEl, rightElbow = rEl,
            leftHand = lHand, rightHand = rHand,
            leftHip = lHip, rightHip = rHip,
            leftKnee = lKnee, rightKnee = rKnee,
            leftFoot = lFoot, rightFoot = rFoot
        )
    }

    /**
     * Solver analitico de cinematica inversa para 2 ossos (ex.: ombro -> cotovelo -> mao).
     */
    fun solveTwoBoneIk(
        root: Vec3,
        target: Vec3,
        len1: Float,
        len2: Float,
        poleDirection: Vec3
    ): Vec3 {
        val toTarget = target - root
        val maxReach = (len1 + len2) * 0.995f
        val minReach = kotlin.math.abs(len1 - len2) + 0.02f
        val dist = toTarget.length().coerceIn(minReach, maxReach)
        val dir = toTarget.normalized()

        val cosAngle = ((len1 * len1 + dist * dist - len2 * len2) / (2f * len1 * dist)).coerceIn(-1f, 1f)
        val sinAngle = sqrt((1f - cosAngle * cosAngle).coerceAtLeast(0f))

        // Projetar poleDirection perpendicular a dir
        val proj = poleDirection - dir * poleDirection.dot(dir)
        val bendDir = if (proj.length() > 1e-4f) proj.normalized() else Vec3(0f, 1f, 0f)

        return root + dir * (len1 * cosAngle) + bendDir * (len1 * sinAngle)
    }

    private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

    private fun lerpVec3(a: Vec3, b: Vec3, t: Float): Vec3 = Vec3(
        lerp(a.x, b.x, t),
        lerp(a.y, b.y, t),
        lerp(a.z, b.z, t)
    )
}
