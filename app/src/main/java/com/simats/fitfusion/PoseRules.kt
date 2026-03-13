package com.simats.fitfusion

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

object PoseRules {

    data class Feedback(
        val good: List<String>,
        val bad: List<String>
    )

    fun evaluate(
        exerciseName: String,
        pose: List<com.google.mediapipe.tasks.components.containers.NormalizedLandmark>
    ): Feedback {
        return when (exerciseName.trim().lowercase()) {
            "jumping squats" -> jumpingSquats(pose)
            "squat reach" -> squatReach(pose)
            "punches" -> punches(pose)
            "single leg hip rotation" -> singleLegHipRotation(pose) // ✅ ADDED
            else -> Feedback(
                good = listOf("Pose detected ✅"),
                bad = listOf("Rules not added yet for this exercise")
            )
        }
    }

    // ---------------------------
    // ✅ Single Leg Hip Rotation (NEW)
    // Lift one leg -> rotate outward (left leg left, right leg right) -> return to center
    // This screen feedback is per-frame guidance (rep counting is in VideoPoseAnalyzer)
    // ---------------------------
    private fun singleLegHipRotation(
        pose: List<com.google.mediapipe.tasks.components.containers.NormalizedLandmark>
    ): Feedback {

        val lHip = lm(pose, 23)
        val rHip = lm(pose, 24)
        val lKnee = lm(pose, 25)
        val rKnee = lm(pose, 26)

        val visOk = minVisibility(lHip, rHip, lKnee, rKnee) >= 0.35f
        if (!visOk) {
            return Feedback(
                good = emptyList(),
                bad = listOf("Move back and keep hips + knees visible")
            )
        }

        val leftLift = (lHip.y() - lKnee.y()) >= 0.08f
        val rightLift = (rHip.y() - rKnee.y()) >= 0.08f

        val leftRotate = (lHip.x() - lKnee.x()) >= 0.10f     // left knee goes left
        val rightRotate = (rKnee.x() - rHip.x()) >= 0.10f    // right knee goes right

        val leftReturn = abs(lKnee.x() - lHip.x()) <= 0.05f
        val rightReturn = abs(rKnee.x() - rHip.x()) <= 0.05f

        // If both lifted together, warn
        if (leftLift && rightLift) {
            return Feedback(
                good = listOf("Pose detected ✅"),
                bad = listOf("Lift only ONE leg at a time")
            )
        }

        // No lift yet
        if (!leftLift && !rightLift) {
            return Feedback(
                good = listOf("Standing position ✅"),
                bad = listOf("Lift one knee up first")
            )
        }

        // LEFT leg guidance
        if (leftLift) {
            if (!leftRotate) {
                return Feedback(
                    good = listOf("Left leg lifted ✅"),
                    bad = listOf("Rotate left knee outward to LEFT side")
                )
            }
            if (!leftReturn) {
                return Feedback(
                    good = listOf("Left rotation ✅"),
                    bad = listOf("Return left leg back to center")
                )
            }
            return Feedback(
                good = listOf("Left leg cycle ✅"),
                bad = listOf("Now do the same with RIGHT leg")
            )
        }

        // RIGHT leg guidance
        if (rightLift) {
            if (!rightRotate) {
                return Feedback(
                    good = listOf("Right leg lifted ✅"),
                    bad = listOf("Rotate right knee outward to RIGHT side")
                )
            }
            if (!rightReturn) {
                return Feedback(
                    good = listOf("Right rotation ✅"),
                    bad = listOf("Return right leg back to center")
                )
            }
            return Feedback(
                good = listOf("Right leg cycle ✅"),
                bad = listOf("Now do the same with LEFT leg")
            )
        }

        return Feedback(
            good = listOf("Pose detected ✅"),
            bad = listOf("Lift → Rotate outward → Return to center")
        )
    }

    // ---------------------------
    // ✅ Punches (front view)
    // ---------------------------
    private fun punches(
        pose: List<com.google.mediapipe.tasks.components.containers.NormalizedLandmark>
    ): Feedback {

        val nose = lm(pose, 0)
        val lShoulder = lm(pose, 11)
        val rShoulder = lm(pose, 12)
        val lElbow = lm(pose, 13)
        val rElbow = lm(pose, 14)
        val lWrist = lm(pose, 15)
        val rWrist = lm(pose, 16)

        val lHip = lm(pose, 23)
        val rHip = lm(pose, 24)
        val lKnee = lm(pose, 25)
        val rKnee = lm(pose, 26)
        val lAnkle = lm(pose, 27)
        val rAnkle = lm(pose, 28)

        val visOk = minVisibility(
            lShoulder, rShoulder,
            lElbow, rElbow,
            lWrist, rWrist,
            lHip, rHip,
            lKnee, rKnee,
            lAnkle, rAnkle
        ) >= 0.35f

        if (!visOk) {
            return Feedback(
                good = emptyList(),
                bad = listOf("Move back and keep full body visible")
            )
        }

        val leftElbowAngle = angleDeg(lShoulder, lElbow, lWrist)
        val rightElbowAngle = angleDeg(rShoulder, rElbow, rWrist)

        val leftForward = abs(lWrist.x() - lShoulder.x())
        val rightForward = abs(rWrist.x() - rShoulder.x())

        val leftPunch = leftElbowAngle > 150f && leftForward > 0.12f
        val rightPunch = rightElbowAngle > 150f && rightForward > 0.12f

        val leftGuard = leftElbowAngle < 120f || leftForward < 0.07f
        val rightGuard = rightElbowAngle < 120f || rightForward < 0.07f

        // block squat-like posture hint
        val leftKneeAngle = angleDeg(lHip, lKnee, lAnkle)
        val rightKneeAngle = angleDeg(rHip, rKnee, rAnkle)
        val kneeAvg = (leftKneeAngle + rightKneeAngle) / 2f
        if (kneeAvg < 145f) {
            return Feedback(
                good = listOf("Pose detected ✅"),
                bad = listOf("For punches: keep knees mostly straight (don’t squat)")
            )
        }

        if (!leftPunch && !rightPunch) {
            return Feedback(
                good = listOf("Ready stance ✅"),
                bad = listOf("Punch forward with one arm (other hand stays guard)")
            )
        }

        // If both arms punching at once -> warn
        if (leftPunch && rightPunch) {
            return Feedback(
                good = listOf("Punch detected ✅"),
                bad = listOf("Punch one arm at a time (keep the other in guard)")
            )
        }

        // Single arm punch: check other in guard
        val otherOk = if (leftPunch) rightGuard else leftGuard
        if (!otherOk) {
            return Feedback(
                good = listOf("Good punch extension ✅"),
                bad = listOf("Keep the other hand near face/guard")
            )
        }

        // Great
        return Feedback(
            good = listOf("✅ Perfect punch form"),
            bad = emptyList()
        )
    }

    // ---------------------------
    // ✅ Squat Reach (your existing code)
    // ---------------------------
    private fun squatReach(
        pose: List<com.google.mediapipe.tasks.components.containers.NormalizedLandmark>
    ): Feedback {

        val nose = lm(pose, 0)

        val lShoulder = lm(pose, 11)
        val rShoulder = lm(pose, 12)

        val lElbow = lm(pose, 13)
        val rElbow = lm(pose, 14)

        val lWrist = lm(pose, 15)
        val rWrist = lm(pose, 16)

        val lHip = lm(pose, 23)
        val rHip = lm(pose, 24)

        val lKnee = lm(pose, 25)
        val rKnee = lm(pose, 26)

        val lAnkle = lm(pose, 27)
        val rAnkle = lm(pose, 28)

        val visOk = minVisibility(
            lShoulder, rShoulder,
            lHip, rHip,
            lKnee, rKnee,
            lAnkle, rAnkle
        ) >= 0.35f

        if (!visOk) {
            return Feedback(
                good = emptyList(),
                bad = listOf("Move back a little — keep full body visible")
            )
        }

        val leftKneeAngle = angleDeg(lHip, lKnee, lAnkle)
        val rightKneeAngle = angleDeg(rHip, rKnee, rAnkle)
        val kneeAvg = (leftKneeAngle + rightKneeAngle) / 2f

        val leftElbowAngle = angleDeg(lShoulder, lElbow, lWrist)
        val rightElbowAngle = angleDeg(rShoulder, rElbow, rWrist)

        val hipCenterY = (lHip.y() + rHip.y()) / 2f
        val kneeCenterY = (lKnee.y() + rKnee.y()) / 2f
        val shoulderCenterY = (lShoulder.y() + rShoulder.y()) / 2f

        val kneesBent = kneeAvg < 155f
        val hipsLowered = hipCenterY > (kneeCenterY - 0.12f)
        val inSquat = kneesBent && hipsLowered

        val kneesStraightEnough = kneeAvg > 160f
        val hipsHigh = hipCenterY < (kneeCenterY - 0.16f)
        val standing = kneesStraightEnough || hipsHigh

        val leftReach = (lWrist.y() < nose.y()) || (lWrist.y() < lShoulder.y() - 0.02f)
        val rightReach = (rWrist.y() < nose.y()) || (rWrist.y() < rShoulder.y() - 0.02f)
        val hasReach = leftReach || rightReach

        val leftArmOk = leftElbowAngle > 130f
        val rightArmOk = rightElbowAngle > 130f
        val reachArmOk = (leftReach && leftArmOk) || (rightReach && rightArmOk)

        if (inSquat) {
            val good = mutableListOf("Good squat ✅")
            val bad = mutableListOf<String>()
            if (kneeAvg > 145f) bad += "Go a little lower (optional)"
            if (shoulderCenterY > hipCenterY - 0.06f) bad += "Keep chest up"
            bad += "Now stand up"
            return Feedback(good = good.take(2), bad = bad.distinct().take(3))
        }

        if (standing && !hasReach) {
            return Feedback(
                good = listOf("Standing detected ✅"),
                bad = listOf("Now raise one arm up (reach)")
            )
        }

        if (standing && hasReach) {
            val bad = mutableListOf<String>()
            if (!reachArmOk) bad += "Try to straighten the raised arm a bit"
            if (bad.isEmpty()) return Feedback(good = listOf("✅ Perfect Squat Reach posture"), bad = emptyList())
            return Feedback(good = listOf("Standing + Reach ✅"), bad = bad.distinct().take(2))
        }

        return Feedback(
            good = listOf("Pose detected ✅"),
            bad = listOf("Do squat → then stand → then reach")
        )
    }

    // ---------------------------
    // ✅ Jumping Squats (your existing code)
    // ---------------------------
    private fun jumpingSquats(
        pose: List<com.google.mediapipe.tasks.components.containers.NormalizedLandmark>
    ): Feedback {

        val lShoulder = lm(pose, 11)
        val rShoulder = lm(pose, 12)
        val lHip = lm(pose, 23)
        val rHip = lm(pose, 24)
        val lKnee = lm(pose, 25)
        val rKnee = lm(pose, 26)
        val lAnkle = lm(pose, 27)
        val rAnkle = lm(pose, 28)

        val visOk = minVisibility(lHip, rHip, lKnee, rKnee, lAnkle, rAnkle) >= 0.45f
        if (!visOk) {
            return Feedback(
                good = emptyList(),
                bad = listOf("Move back a little — keep full body visible in frame")
            )
        }

        val leftKneeAngle = angleDeg(lHip, lKnee, lAnkle)
        val rightKneeAngle = angleDeg(rHip, rKnee, rAnkle)

        val hipCenterY = (lHip.y() + rHip.y()) / 2f
        val kneeCenterY = (lKnee.y() + rKnee.y()) / 2f

        val kneeBent = (leftKneeAngle < 135f) || (rightKneeAngle < 135f)
        val hipsLowered = (hipCenterY > kneeCenterY - 0.05f)

        val inSquat = kneeBent && hipsLowered

        if (!inSquat) {
            return Feedback(
                good = listOf("Pose detected ✅"),
                bad = listOf("Go down into a squat (bend your knees)")
            )
        }

        val bad = mutableListOf<String>()
        val good = mutableListOf<String>()

        val kneeAvg = (leftKneeAngle + rightKneeAngle) / 2f

        if (kneeAvg > 120f) bad += "Go a little lower"
        else good += "Good depth ✅"

        val leftKneeOverAnkle = abs(lKnee.x() - lAnkle.x()) < 0.10f
        val rightKneeOverAnkle = abs(rKnee.x() - rAnkle.x()) < 0.10f

        if (!leftKneeOverAnkle || !rightKneeOverAnkle) bad += "Keep knees aligned over feet"
        else good += "Knees aligned ✅"

        val shoulderCenterY = (lShoulder.y() + rShoulder.y()) / 2f
        val torsoTooLow = (shoulderCenterY > hipCenterY - 0.10f)
        if (torsoTooLow) bad += "Keep chest up (don’t lean too much)"
        else good += "Chest position good ✅"

        val ankleDist = abs(lAnkle.x() - rAnkle.x())
        if (ankleDist < 0.18f) bad += "Keep feet a bit wider (shoulder-width)"
        else good += "Stance looks stable ✅"

        if (bad.isEmpty()) {
            return Feedback(
                good = listOf("✅ Perfect squat posture"),
                bad = emptyList()
            )
        }

        return Feedback(
            good = good.distinct().take(3),
            bad = bad.distinct().take(3)
        )
    }

    // ---------------------------
    // Helpers
    // ---------------------------
    private fun lm(
        pose: List<com.google.mediapipe.tasks.components.containers.NormalizedLandmark>,
        index: Int
    ): com.google.mediapipe.tasks.components.containers.NormalizedLandmark = pose[index]

    private fun minVisibility(
        vararg pts: com.google.mediapipe.tasks.components.containers.NormalizedLandmark
    ): Float {
        var m = 1f
        for (p in pts) m = min(m, p.visibility().orElse(1f))
        return m
    }

    private fun angleDeg(
        a: com.google.mediapipe.tasks.components.containers.NormalizedLandmark,
        b: com.google.mediapipe.tasks.components.containers.NormalizedLandmark,
        c: com.google.mediapipe.tasks.components.containers.NormalizedLandmark
    ): Float {
        val abx = a.x() - b.x()
        val aby = a.y() - b.y()
        val cbx = c.x() - b.x()
        val cby = c.y() - b.y()

        val dot = (abx * cbx + aby * cby).toDouble()
        val ab = sqrt((abx * abx + aby * aby).toDouble())
        val cb = sqrt((cbx * cbx + cby * cby).toDouble())
        val denom = max(1e-6, ab * cb)

        var cos = (dot / denom)
        cos = max(-1.0, min(1.0, cos))

        val rad = kotlin.math.acos(cos)
        return (rad * 180.0 / Math.PI).toFloat()
    }
}