package com.simats.fitfusion

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import com.google.mediapipe.tasks.components.containers.NormalizedLandmark
import kotlin.math.max

class PoseOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val dotPaint = Paint().apply {
        style = Paint.Style.FILL
        isAntiAlias = true
        strokeWidth = 8f
    }

    private val linePaint = Paint().apply {
        style = Paint.Style.STROKE
        isAntiAlias = true
        strokeWidth = 6f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private var landmarks: List<NormalizedLandmark> = emptyList()
    private var srcWidth: Int = 0
    private var srcHeight: Int = 0

    // MediaPipe Pose landmark index connections (basic skeleton)
    private val connections = listOf(
        // Face (simple)
        0 to 1, 1 to 2, 2 to 3, 3 to 7,
        0 to 4, 4 to 5, 5 to 6, 6 to 8,

        // Shoulders + arms
        11 to 12,
        11 to 13, 13 to 15,
        12 to 14, 14 to 16,

        // Torso
        11 to 23,
        12 to 24,
        23 to 24,

        // Legs
        23 to 25, 25 to 27,
        24 to 26, 26 to 28,

        // Feet (optional, makes it look better)
        27 to 31, 31 to 29,
        28 to 32, 32 to 30
    )

    fun setResult(newLandmarks: List<NormalizedLandmark>, imageWidth: Int, imageHeight: Int) {
        landmarks = newLandmarks
        srcWidth = imageWidth
        srcHeight = imageHeight
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (landmarks.isEmpty() || srcWidth == 0 || srcHeight == 0) return

        // Colors
        dotPaint.setARGB(255, 0, 255, 140)     // green dots
        linePaint.setARGB(220, 0, 255, 140)    // green lines (slightly transparent)

        val viewW = width.toFloat()
        val viewH = height.toFloat()

        // PreviewView behaves like CENTER_CROP, so we match that
        val scale = max(viewW / srcWidth.toFloat(), viewH / srcHeight.toFloat())
        val scaledW = srcWidth * scale
        val scaledH = srcHeight * scale
        val dx = (viewW - scaledW) / 2f
        val dy = (viewH - scaledH) / 2f

        fun mapX(lm: NormalizedLandmark): Float {
            val xInImage = lm.x() * srcWidth
            return xInImage * scale + dx
        }

        fun mapY(lm: NormalizedLandmark): Float {
            val yInImage = lm.y() * srcHeight
            return yInImage * scale + dy
        }

        // ✅ 1) Draw skeleton lines first
        for ((a, b) in connections) {
            if (a < landmarks.size && b < landmarks.size) {
                val p1 = landmarks[a]
                val p2 = landmarks[b]
                canvas.drawLine(mapX(p1), mapY(p1), mapX(p2), mapY(p2), linePaint)
            }
        }

        // ✅ 2) Draw dots on top
        for (lm in landmarks) {
            canvas.drawCircle(mapX(lm), mapY(lm), 8f, dotPaint)
        }
    }
}