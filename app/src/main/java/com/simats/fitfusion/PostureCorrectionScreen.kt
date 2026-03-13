package com.simats.fitfusion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * ✅ This wrapper switches between:
 * 1) PostureCorrectionScreen (UI page)
 * 2) PoseCameraScreen (MediaPipe live camera)  -> Form Check
 * 3) AnalyzeVideoScreen (Upload recorded video) -> Analyze Video
 * 4) WorkoutResultScreen (Result: reps/correct/wrong/corrections)
 *
 * Use this instead of navigation for now.
 */
private enum class PCFlowScreen { POSTURE_UI, CAMERA, VIDEO_UPLOAD, VIDEO_RESULT }

@Composable
fun PostureCorrectionFlow(
    exerciseName: String,
    onBack: () -> Unit
) {
    var screen by remember { mutableStateOf(PCFlowScreen.POSTURE_UI) }
    var videoResult by remember { mutableStateOf<AnalysisResult?>(null) }

    when (screen) {
        PCFlowScreen.POSTURE_UI -> {
            PostureCorrectionScreen(
                onBack = onBack,
                onStartCamera = { screen = PCFlowScreen.CAMERA },
                onAnalyzeVideo = { screen = PCFlowScreen.VIDEO_UPLOAD }
            )
        }

        PCFlowScreen.CAMERA -> {
            // ✅ Form Check = Live camera
            PoseCameraScreen(
                exerciseName = exerciseName,
                onExit = { screen = PCFlowScreen.POSTURE_UI }
            )
        }

        PCFlowScreen.VIDEO_UPLOAD -> {
            // ✅ Analyze Video = Upload screen
            AnalyzeVideoScreen(
                exerciseName = exerciseName,
                onBack = { screen = PCFlowScreen.POSTURE_UI },
                onResult = { result ->
                    videoResult = result
                    screen = PCFlowScreen.VIDEO_RESULT
                }
            )
        }

        PCFlowScreen.VIDEO_RESULT -> {
            val res = videoResult
            if (res == null) {
                screen = PCFlowScreen.POSTURE_UI
            } else {
                // ✅ Result Screen
                WorkoutAnalysisResultScreen(
                    result = res,
                    onAnalyzeAnotherVideo = {
                        videoResult = null
                        screen = PCFlowScreen.VIDEO_UPLOAD
                    },
                    onBackToExercise = {
                        videoResult = null
                        screen = PCFlowScreen.POSTURE_UI
                    }
                )
            }
        }
    }
}

@Composable
fun PostureCorrectionScreen(
    onBack: () -> Unit,
    onStartCamera: () -> Unit,
    onAnalyzeVideo: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .shadow(4.dp, RoundedCornerShape(12.dp))
                    .background(Color.White, RoundedCornerShape(12.dp))
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow_back),
                    contentDescription = "Back",
                    tint = Color(0xFF1D2A38)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Posture Correction",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1D2A38)
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Large Camera Placeholder Box
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp),
            shape = RoundedCornerShape(40.dp),
            color = Color(0xFFF8FAFC)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(80.dp),
                    tint = Color(0xFFCBD5E1)
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = "Master Your Form",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1D2A38)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Form correction provides real-time guidance and suggestions, not strict blocking.",
            fontSize = 16.sp,
            color = Color(0xFF64748B),
            lineHeight = 24.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        FeatureItem("Real-time guidance suggestions")
        Spacer(modifier = Modifier.height(16.dp))
        FeatureItem("Camera-based posture analysis")
        Spacer(modifier = Modifier.height(16.dp))
        FeatureItem("Upload video for rep counting + accuracy")

        Spacer(modifier = Modifier.weight(1f))

        // ✅ Button 1: Form Check (Camera)
        Button(
            onClick = onStartCamera,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = Color(0xFF009688)),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF009688))
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Form Check (Camera)",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // ✅ Button 2: Analyze Video (Upload)
        OutlinedButton(
            onClick = onAnalyzeVideo,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF009688)),
            border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.VideoLibrary,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = Color(0xFF009688)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Analyze Video (Upload)",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF009688)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun FeatureItem(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            painter = painterResource(id = R.drawable.ic_check_circle),
            contentDescription = null,
            tint = Color(0xFF2DD4BF),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = text,
            fontSize = 15.sp,
            color = Color(0xFF475569)
        )
    }
}