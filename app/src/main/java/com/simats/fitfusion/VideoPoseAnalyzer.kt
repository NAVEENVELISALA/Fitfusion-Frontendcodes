package com.simats.fitfusion

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.components.containers.NormalizedLandmark
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarker
import kotlin.math.*

object VideoPoseAnalyzer {

    private const val FRAME_INTERVAL = 180L

    private const val SQUAT_THRESHOLD = 140.0
    private const val GOOD_SQUAT = 130.0
    private const val JUMP_THRESHOLD = 0.08f

    private const val PUNCH_DISTANCE = 0.15f
    private const val PUNCH_RESET = 0.07f

    private const val HIP_ROTATION_THRESHOLD = 0.06f
    private const val HIP_RESET_THRESHOLD = 0.03f

    private const val STAND_THRESHOLD = 165.0
    private const val ARM_RAISE_HEIGHT = 0.05f

    private const val JACK_LEG_OPEN = 0.28f
    private const val JACK_LEG_CLOSE = 0.20f

    fun analyzeVideo(
        context: Context,
        videoUri: Uri,
        exerciseName: String
    ): AnalysisResult {

        return when (exerciseName.lowercase()) {

            "jumping squats" ->
                analyzeJumpingSquat(context, videoUri)

            "punches" ->
                analyzePunches(context, videoUri)

            "single leg hip rotation" ->
                analyzeSingleLegHipRotation(context, videoUri)

            "squat reach" ->
                analyzeSquatReach(context, videoUri)

            "jumping jack" ->
                analyzeJumpingJack(context, videoUri)

            else ->
                AnalysisResult(
                    exerciseName,
                    0,
                    0,
                    0,
                    0,
                    listOf("Exercise not supported")
                )
        }
    }

    // ---------------- Jumping Squats ----------------

    private fun analyzeJumpingSquat(
        context: Context,
        videoUri: Uri
    ): AnalysisResult {

        val retriever = MediaMetadataRetriever()
        retriever.setDataSource(context, videoUri)

        val pose = createPose(context)

        val duration =
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLong() ?: 0

        var time = 0L

        var squatDetected = false
        var squatHip = 0f
        var minKneeAngle = 180.0

        var correctReps = 0
        var wrongReps = 0

        while (time < duration) {

            val frame = retriever.getFrameAtTime(time * 1000)
            if (frame == null) {
                time += FRAME_INTERVAL
                continue
            }

            val result = pose.detect(BitmapImageBuilder(frame).build())
            if (result.landmarks().isEmpty()) {
                time += FRAME_INTERVAL
                continue
            }

            val lm = result.landmarks()[0]

            val kneeAngle = min(
                angle(lm[23], lm[25], lm[27]),
                angle(lm[24], lm[26], lm[28])
            )

            val hipY = (lm[23].y() + lm[24].y()) / 2f

            if (!squatDetected && kneeAngle < SQUAT_THRESHOLD) {

                squatDetected = true
                squatHip = hipY
                minKneeAngle = kneeAngle
            }

            if (squatDetected) {

                minKneeAngle = min(minKneeAngle, kneeAngle)

                val jumpHeight = squatHip - hipY

                if (jumpHeight > JUMP_THRESHOLD) {

                    if (minKneeAngle < GOOD_SQUAT)
                        correctReps++
                    else
                        wrongReps++

                    squatDetected = false
                    minKneeAngle = 180.0
                }
            }

            time += FRAME_INTERVAL
        }

        retriever.release()
        pose.close()

        val totalReps = correctReps + wrongReps
        val accuracy = if (totalReps > 0) (correctReps * 100) / totalReps else 0

        val corrections = mutableListOf<String>()

        if (totalReps == 0)
            corrections.add("Perform squat before jumping.")

        if (wrongReps > 0)
            corrections.add("Squat deeper before jumping.")

        if (accuracy >= 80)
            corrections.add("Good jumping squat form.")

        return AnalysisResult(
            "Jumping Squats",
            totalReps,
            correctReps,
            wrongReps,
            accuracy,
            corrections
        )
    }

    // ---------------- Punches ----------------

    private fun analyzePunches(
        context: Context,
        videoUri: Uri
    ): AnalysisResult {

        val retriever = MediaMetadataRetriever()
        retriever.setDataSource(context, videoUri)

        val pose = createPose(context)

        val duration =
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLong() ?: 0

        var time = 0L

        var leftReady = true
        var rightReady = true

        var correctReps = 0
        var wrongReps = 0

        var cooldown = 0

        var punchMovementDetected = false

        while (time < duration) {

            val frame =
                retriever.getFrameAtTime(time * 1000, MediaMetadataRetriever.OPTION_CLOSEST)

            if (frame == null) {
                time += FRAME_INTERVAL
                continue
            }

            val result =
                pose.detect(BitmapImageBuilder(frame).build())

            if (result.landmarks().isEmpty()) {
                time += FRAME_INTERVAL
                continue
            }

            val lm = result.landmarks()[0]

            val leftHorizontal = abs(lm[15].x() - lm[11].x())
            val rightHorizontal = abs(lm[16].x() - lm[12].x())

            val leftVertical = abs(lm[15].y() - lm[11].y())
            val rightVertical = abs(lm[16].y() - lm[12].y())

            val leftElbowAngle = angle(lm[11], lm[13], lm[15])
            val rightElbowAngle = angle(lm[12], lm[14], lm[16])

            val leftPunch =
                leftHorizontal > PUNCH_DISTANCE &&
                        leftHorizontal > leftVertical &&
                        leftVertical < 0.10f &&
                        leftElbowAngle > 150 &&
                        lm[15].y() > lm[11].y() - 0.02f

            val rightPunch =
                rightHorizontal > PUNCH_DISTANCE &&
                        rightHorizontal > rightVertical &&
                        rightVertical < 0.10f &&
                        rightElbowAngle > 150 &&
                        lm[16].y() > lm[12].y() - 0.02f

            val leftReset = leftHorizontal < PUNCH_RESET
            val rightReset = rightHorizontal < PUNCH_RESET

            if (leftPunch || rightPunch)
                punchMovementDetected = true

            if (cooldown > 0) {
                cooldown--
                time += FRAME_INTERVAL
                continue
            }

            if (leftPunch && rightPunch) {

                wrongReps++
                cooldown = 4
            }

            else if (leftPunch && leftReady) {

                correctReps++
                leftReady = false
                cooldown = 3
            }

            else if (rightPunch && rightReady) {

                correctReps++
                rightReady = false
                cooldown = 3
            }

            if (leftReset) leftReady = true
            if (rightReset) rightReady = true

            time += FRAME_INTERVAL
        }

        retriever.release()
        pose.close()

        if (!punchMovementDetected) {

            return AnalysisResult(
                "Punches",
                0,
                0,
                0,
                0,
                listOf("Upload a correct punches exercise video.")
            )
        }

        val totalReps = correctReps + wrongReps

        val accuracy =
            if (totalReps > 0)
                (correctReps * 100) / totalReps
            else
                0

        val corrections = mutableListOf<String>()

        if (wrongReps > 0)
            corrections.add("Avoid punching both arms together.")

        if (accuracy >= 80)
            corrections.add("Great punch form.")

        return AnalysisResult(
            "Punches",
            totalReps,
            correctReps,
            wrongReps,
            accuracy,
            corrections
        )
    }

    // ---------------- Single Leg Hip Rotation ----------------

    private fun analyzeSingleLegHipRotation(
        context: Context,
        videoUri: Uri
    ): AnalysisResult {

        val retriever = MediaMetadataRetriever()
        retriever.setDataSource(context, videoUri)

        val pose = createPose(context)

        val duration =
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLong() ?: 0

        var time = 0L

        var leftReady = true
        var rightReady = true

        var lastLeg = "NONE"

        var correctReps = 0
        var wrongReps = 0

        while (time < duration) {

            val frame =
                retriever.getFrameAtTime(time * 1000, MediaMetadataRetriever.OPTION_CLOSEST)

            if (frame == null) {
                time += FRAME_INTERVAL
                continue
            }

            val result = pose.detect(BitmapImageBuilder(frame).build())

            if (result.landmarks().isEmpty()) {
                time += FRAME_INTERVAL
                continue
            }

            val lm = result.landmarks()[0]

            val leftHip = lm[23]
            val rightHip = lm[24]

            val leftKnee = lm[25]
            val rightKnee = lm[26]

            val leftRotate =
                leftKnee.x() < leftHip.x() - HIP_ROTATION_THRESHOLD

            val rightRotate =
                rightKnee.x() > rightHip.x() + HIP_ROTATION_THRESHOLD

            val leftReset =
                abs(leftKnee.x() - leftHip.x()) < HIP_RESET_THRESHOLD

            val rightReset =
                abs(rightKnee.x() - rightHip.x()) < HIP_RESET_THRESHOLD

            if (leftRotate && leftReady) {

                if (lastLeg == "RIGHT") {
                    correctReps++
                    lastLeg = "NONE"
                } else if (lastLeg == "LEFT") {
                    wrongReps++
                    lastLeg = "NONE"
                } else {
                    lastLeg = "LEFT"
                }

                leftReady = false
            }

            if (rightRotate && rightReady) {

                if (lastLeg == "LEFT") {
                    correctReps++
                    lastLeg = "NONE"
                } else if (lastLeg == "RIGHT") {
                    wrongReps++
                    lastLeg = "NONE"
                } else {
                    lastLeg = "RIGHT"
                }

                rightReady = false
            }

            if (leftReset) leftReady = true
            if (rightReset) rightReady = true

            time += FRAME_INTERVAL
        }

        retriever.release()
        pose.close()

        val totalReps = correctReps + wrongReps

        val accuracy =
            if (totalReps > 0)
                (correctReps * 100) / totalReps
            else
                0

        val corrections = mutableListOf<String>()

        if (totalReps == 0)
            corrections.add("Lift leg and rotate outward.")
        else if (wrongReps > 0)
            corrections.add("Alternate legs during rotation.")
        else
            corrections.add("Great hip rotation form.")

        return AnalysisResult(
            "Single Leg Hip Rotation",
            totalReps,
            correctReps,
            wrongReps,
            accuracy,
            corrections
        )
    }

    // ---------------- Squat Reach ----------------

    private fun analyzeSquatReach(
        context: Context,
        videoUri: Uri
    ): AnalysisResult {

        val retriever = MediaMetadataRetriever()
        retriever.setDataSource(context, videoUri)

        val pose = createPose(context)

        val duration =
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLong() ?: 0

        var time = 0L

        var squatDetected = false
        var standDetected = false

        var firstArm = "NONE"

        var correctReps = 0
        var wrongReps = 0

        while (time < duration) {

            val frame = retriever.getFrameAtTime(time * 1000)
            if (frame == null) {
                time += FRAME_INTERVAL
                continue
            }

            val result = pose.detect(BitmapImageBuilder(frame).build())

            if (result.landmarks().isEmpty()) {
                time += FRAME_INTERVAL
                continue
            }

            val lm = result.landmarks()[0]

            val kneeAngle = min(
                angle(lm[23], lm[25], lm[27]),
                angle(lm[24], lm[26], lm[28])
            )

            val leftWrist = lm[15]
            val rightWrist = lm[16]

            val leftShoulder = lm[11]
            val rightShoulder = lm[12]

            val leftReach =
                leftWrist.y() < leftShoulder.y() - ARM_RAISE_HEIGHT &&
                        leftWrist.x() > rightShoulder.x()

            val rightReach =
                rightWrist.y() < rightShoulder.y() - ARM_RAISE_HEIGHT &&
                        rightWrist.x() < leftShoulder.x()

            // detect squat
            if (kneeAngle < SQUAT_THRESHOLD)
                squatDetected = true

            // detect stand after squat
            if (squatDetected && kneeAngle > STAND_THRESHOLD)
                standDetected = true

            if (standDetected) {

                if (leftReach) {

                    if (firstArm == "NONE") {

                        firstArm = "LEFT"

                    } else if (firstArm == "RIGHT") {

                        correctReps++
                        firstArm = "NONE"

                    } else {

                        wrongReps++
                        firstArm = "NONE"
                    }

                    squatDetected = false
                    standDetected = false
                }

                if (rightReach) {

                    if (firstArm == "NONE") {

                        firstArm = "RIGHT"

                    } else if (firstArm == "LEFT") {

                        correctReps++
                        firstArm = "NONE"

                    } else {

                        wrongReps++
                        firstArm = "NONE"
                    }

                    squatDetected = false
                    standDetected = false
                }
            }

            time += FRAME_INTERVAL
        }

        retriever.release()
        pose.close()

        val totalReps = correctReps + wrongReps
        val accuracy =
            if (totalReps > 0)
                (correctReps * 100) / totalReps
            else
                0

        val corrections = mutableListOf<String>()

        if (totalReps == 0)
            corrections.add("Perform squat then diagonal reach with both arms.")

        else if (wrongReps > 0)
            corrections.add("Use both arms alternately after each squat.")

        else
            corrections.add("Great squat reach form.")

        return AnalysisResult(
            "Squat Reach",
            totalReps,
            correctReps,
            wrongReps,
            accuracy,
            corrections
        )
    }

    // ---------------- Jumping Jack (MODIFIED ONLY HERE) ----------------

    private fun analyzeJumpingJack(
        context: Context,
        videoUri: Uri
    ): AnalysisResult {

        val retriever = MediaMetadataRetriever()
        retriever.setDataSource(context, videoUri)

        val pose = createPose(context)

        val duration =
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLong() ?: 0

        var time = 0L

        var readyForOpen = false
        var openDetected = false
        var armsRaisedDuringOpen = false

        var correctReps = 0
        var wrongReps = 0

        while (time < duration) {

            val frame = retriever.getFrameAtTime(time * 1000)

            if (frame == null) {
                time += FRAME_INTERVAL
                continue
            }

            val result = pose.detect(BitmapImageBuilder(frame).build())

            if (result.landmarks().isEmpty()) {
                time += FRAME_INTERVAL
                continue
            }

            val lm = result.landmarks()[0]

            val legDistance = abs(lm[27].x() - lm[28].x())

            val legsOpen = legDistance > JACK_LEG_OPEN
            val legsClose = legDistance < JACK_LEG_CLOSE

            val armsUp =
                lm[15].y() < lm[11].y() &&
                        lm[16].y() < lm[12].y()

            if (legsClose && !openDetected)
                readyForOpen = true

            if (readyForOpen && legsOpen) {

                openDetected = true

                if (armsUp)
                    armsRaisedDuringOpen = true
            }

            if (openDetected && legsClose) {

                if (armsRaisedDuringOpen)
                    correctReps++
                else
                    wrongReps++

                readyForOpen = false
                openDetected = false
                armsRaisedDuringOpen = false
            }

            time += FRAME_INTERVAL
        }

        retriever.release()
        pose.close()

        val totalReps = correctReps + wrongReps

        val accuracy =
            if (totalReps > 0)
                (correctReps * 100) / totalReps
            else
                0

        return AnalysisResult(
            "Jumping Jack",
            totalReps,
            correctReps,
            wrongReps,
            accuracy,
            listOf("Raise arms while jumping.")
        )
    }

    private fun createPose(context: Context): PoseLandmarker {

        val options =
            PoseLandmarker.PoseLandmarkerOptions.builder()
                .setBaseOptions(
                    BaseOptions.builder()
                        .setModelAssetPath("pose_landmarker_lite.task")
                        .build()
                )
                .setRunningMode(RunningMode.IMAGE)
                .build()

        return PoseLandmarker.createFromOptions(context, options)
    }

    private fun angle(
        a: NormalizedLandmark,
        b: NormalizedLandmark,
        c: NormalizedLandmark
    ): Double {

        val abx = (a.x() - b.x()).toDouble()
        val aby = (a.y() - b.y()).toDouble()

        val cbx = (c.x() - b.x()).toDouble()
        val cby = (c.y() - b.y()).toDouble()

        val dot = abx * cbx + aby * cby

        val mag1 = sqrt(abx * abx + aby * aby)
        val mag2 = sqrt(cbx * cbx + cby * cby)

        val cos = dot / (mag1 * mag2)

        return Math.toDegrees(acos(cos.coerceIn(-1.0, 1.0)))
    }
}