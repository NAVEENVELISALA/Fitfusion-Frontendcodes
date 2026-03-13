package com.simats.fitfusion

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarker
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarkerResult

class PoseLandmarkerHelper(
    context: Context,
    private val onResult: (PoseLandmarkerResult) -> Unit,
    private val onError: (String) -> Unit
) {
    private var landmarker: PoseLandmarker? = null

    init {
        try {
            val baseOptions = BaseOptions.builder()
                .setModelAssetPath("pose_landmarker_lite.task")
                .build()

            val options = PoseLandmarker.PoseLandmarkerOptions.builder()
                .setBaseOptions(baseOptions)
                .setRunningMode(RunningMode.IMAGE)
                // slightly higher -> less noisy
                .setMinPoseDetectionConfidence(0.6f)
                .setMinPosePresenceConfidence(0.6f)
                .setMinTrackingConfidence(0.6f)
                .build()

            landmarker = PoseLandmarker.createFromOptions(context, options)
        } catch (e: Exception) {
            onError("PoseLandmarker init failed: ${e.message}")
        }
    }

    fun detectAndReturn(bitmap: Bitmap): PoseLandmarkerResult? {
        val mpImage = BitmapImageBuilder(bitmap).build()
        return try {
            val result = landmarker?.detect(mpImage)
            if (result != null) onResult(result)
            result
        } catch (e: Exception) {
            Log.e("PoseLandmarkerHelper", "detect failed", e)
            onError("Detect failed: ${e.message}")
            null
        }
    }

    fun close() {
        landmarker?.close()
        landmarker = null
    }
}