package com.simats.fitfusion

import android.content.Context
import android.graphics.Bitmap
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.framework.image.MPImage
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarker
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarkerResult

class PoseHelper(
    context: Context,
    private val onResult: (PoseLandmarkerResult) -> Unit,
    private val onError: (Throwable) -> Unit
) {
    private var landmarker: PoseLandmarker? = null

    init {
        try {
            val baseOptions = BaseOptions.builder()
                .setModelAssetPath("pose_landmarker_lite.task")
                .build()

            val options = PoseLandmarker.PoseLandmarkerOptions.builder()
                .setBaseOptions(baseOptions)
                .setRunningMode(RunningMode.LIVE_STREAM)
                .setNumPoses(1)
                .setMinPoseDetectionConfidence(0.5f)
                .setMinPosePresenceConfidence(0.5f)
                .setMinTrackingConfidence(0.5f)
                .setResultListener { result, _ -> onResult(result) }
                .setErrorListener { e -> onError(e) }
                .build()

            landmarker = PoseLandmarker.createFromOptions(context, options)
        } catch (t: Throwable) {
            onError(t)
        }
    }

    fun detectAsync(bitmap: Bitmap, timestampMs: Long) {
        try {
            val mpImage: MPImage = BitmapImageBuilder(bitmap).build()
            landmarker?.detectAsync(mpImage, timestampMs)
        } catch (t: Throwable) {
            onError(t)
        }
    }

    fun close() {
        landmarker?.close()
        landmarker = null
    }
}