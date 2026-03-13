package com.simats.fitfusion

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.*
import android.os.Handler
import android.os.Looper
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executors

/* --------------------------------------------------------------------------------------- */
/* --------------------------------- CAMERA SCREEN (UNCHANGED) --------------------------- */
/* --------------------------------------------------------------------------------------- */

@Composable
fun PoseCameraScreen(
    exerciseName: String,
    onExit: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    val hasPermission = remember {
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
    }

    var feedback by remember {
        mutableStateOf(
            PoseRules.Feedback(
                good = emptyList(),
                bad = emptyList()
            )
        )
    }

    val overlayView = remember { PoseOverlayView(context) }

    val helper = remember {
        PoseLandmarkerHelper(
            context = context,
            onResult = { result ->
                val pose = result.landmarks().firstOrNull()
                if (pose != null) {
                    feedback = PoseRules.evaluate(exerciseName, pose)
                } else {
                    feedback = PoseRules.Feedback(
                        good = emptyList(),
                        bad = listOf("Stand fully inside the camera frame")
                    )
                }
            },
            onError = { err ->
                feedback = PoseRules.Feedback(
                    good = emptyList(),
                    bad = listOf(err)
                )
            }
        )
    }

    DisposableEffect(Unit) {
        onDispose { helper.close() }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {

        if (!hasPermission) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Camera permission not allowed.", color = Color.White)
                Spacer(Modifier.height(12.dp))
                Button(onClick = onExit) { Text("Back") }
            }
            return@Box
        }

        val previewView = remember {
            PreviewView(context).apply {
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
        }

        AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
        AndroidView(factory = { overlayView }, modifier = Modifier.fillMaxSize())

        LaunchedEffect(Unit) {
            val cameraProvider = ProcessCameraProvider.getInstance(context).get()

            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }

            val analysisExecutor = Executors.newSingleThreadExecutor()

            val imageAnalysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .setTargetRotation(previewView.display.rotation)
                .build()

            val selector = CameraSelector.Builder()
                .requireLensFacing(CameraSelector.LENS_FACING_FRONT)
                .build()

            imageAnalysis.setAnalyzer(analysisExecutor) { imageProxy ->
                try {
                    val rotation = imageProxy.imageInfo.rotationDegrees

                    val bmp = imageProxy.toBitmap() ?: run {
                        imageProxy.close()
                        return@setAnalyzer
                    }

                    val rotated = bmp.rotate(rotation)
                    val fixed = rotated.mirrorHorizontally()

                    val result = helper.detectAndReturn(fixed)

                    val pose = result?.landmarks()?.firstOrNull()
                    if (pose != null) {
                        mainHandler.post {
                            overlayView.setResult(pose, fixed.width, fixed.height)
                            feedback = PoseRules.evaluate(exerciseName, pose)
                        }
                    }

                } catch (_: Exception) {
                } finally {
                    imageProxy.close()
                }
            }

            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview, imageAnalysis)
        }

        // Bottom Feedback Panel
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF111111))
                .padding(16.dp)
        ) {

            Text(
                text = "Checking: $exerciseName",
                color = Color.White
            )

            Spacer(Modifier.height(12.dp))

            feedback.bad.forEach {
                Surface(
                    color = Color(0xFF7F0000),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Text(
                        text = it,
                        color = Color.White,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            feedback.good.forEach {
                Surface(
                    color = Color(0xFF004D40),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Text(
                        text = it,
                        color = Color.White,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = onExit,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A2A2A))
            ) {
                Text("Exit", color = Color.White)
            }
        }
    }
}

/* --------- Helpers (unchanged) ---------- */

private fun ImageProxy.toBitmap(): Bitmap? {
    val yBuffer = planes[0].buffer
    val uBuffer = planes[1].buffer
    val vBuffer = planes[2].buffer

    val ySize = yBuffer.remaining()
    val uSize = uBuffer.remaining()
    val vSize = vBuffer.remaining()

    val nv21 = ByteArray(ySize + uSize + vSize)
    yBuffer.get(nv21, 0, ySize)
    vBuffer.get(nv21, ySize, vSize)
    uBuffer.get(nv21, ySize + vSize, uSize)

    val yuvImage = YuvImage(nv21, ImageFormat.NV21, width, height, null)
    val out = ByteArrayOutputStream()
    yuvImage.compressToJpeg(Rect(0, 0, width, height), 90, out)
    val imageBytes = out.toByteArray()
    return BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
}

private fun Bitmap.rotate(degrees: Int): Bitmap {
    if (degrees == 0) return this
    val m = Matrix().apply { postRotate(degrees.toFloat()) }
    return Bitmap.createBitmap(this, 0, 0, width, height, m, true)
}

private fun Bitmap.mirrorHorizontally(): Bitmap {
    val m = Matrix().apply { preScale(-1f, 1f) }
    return Bitmap.createBitmap(this, 0, 0, width, height, m, true)
}