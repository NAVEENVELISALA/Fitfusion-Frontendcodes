package com.simats.fitfusion

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun WorkoutAnalysisResultScreen(
    result: AnalysisResult,                 // ✅ CHANGED
    onAnalyzeAnotherVideo: () -> Unit,
    onBackToExercise: () -> Unit
) {
    // ✅ Use dynamic list: if analyzer returns empty corrections, show fallback
    val correctionsToShow = if (result.corrections.isNotEmpty()) {
        result.corrections
    } else {
        listOf(
            "No reps detected (maybe wrong video).",
            "Try full body visible video.",
            "Try side view and good lighting."
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Back Button
        IconButton(
            onClick = onBackToExercise,
            modifier = Modifier
                .size(48.dp)
                .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_arrow_back),
                contentDescription = "Back",
                tint = Color(0xFF1D2A38)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Workout Analysis Result",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1D2A38)
        )

        Spacer(modifier = Modifier.height(8.dp))

        val displayExerciseName = when (result.exerciseName.trim().lowercase()) {
            "jumping squats" -> "Jumping Squats"
            "squat reach" -> "Squat Reach"
            "punches" -> "Punches"
            "single leg hip rotation" -> "Single Leg Hip Rotation"
            "jumping jack" -> "Jumping Jack"
            else -> result.exerciseName.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Exercise: ",
                fontSize = 18.sp,
                color = Color(0xFF64748B)
            )
            Text(
                text = displayExerciseName,    // ✅ CHANGED
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1D2A38)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Metrics Row (✅ dynamic values)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            MetricCard(
                modifier = Modifier.weight(1f),
                iconContainerColor = Color(0xFFCCFBF1),
                iconColor = Color(0xFF0D9488),
                value = result.totalReps.toString(),       // ✅ CHANGED
                label = "Total Reps",
                borderColor = Color(0xFFE2E8F0)
            )

            MetricCard(
                modifier = Modifier.weight(1f),
                iconContainerColor = Color(0xFFDCFCE7),
                iconColor = Color(0xFF16A34A),
                value = result.correctReps.toString(),     // ✅ CHANGED
                label = "Correct",
                borderColor = Color(0xFFBBF7D0),
                backgroundColor = Color(0xFFF0FDF4)
            )

            MetricCard(
                modifier = Modifier.weight(1f),
                iconContainerColor = Color(0xFFFFE4E6),
                iconColor = Color(0xFFE11D48),
                value = result.wrongReps.toString(),       // ✅ CHANGED
                label = "Wrong",
                borderColor = Color(0xFFFECDD3),
                backgroundColor = Color(0xFFFFF1F2)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Overall Accuracy Card (✅ dynamic)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(32.dp), spotColor = Color(0xFF009688)),
            shape = RoundedCornerShape(32.dp),
            color = Color(0xFF009688)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Overall Accuracy",
                    fontSize = 16.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${result.accuracyPercent}%",     // ✅ CHANGED
                    fontSize = 64.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (result.totalReps == 0) "No reps detected" else "Great form!",
                    fontSize = 16.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Common Corrections (✅ dynamic)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(32.dp)),
            shape = RoundedCornerShape(32.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(32.dp),
                        shape = CircleShape,
                        color = Color(0xFFFEF3C7)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "💡",
                                fontSize = 16.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Common Corrections",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1D2A38)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Show up to 3 corrections
                correctionsToShow.take(3).forEachIndexed { index, item ->
                    CorrectionItem(number = "${index + 1}", text = item)
                    if (index != 2) Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Buttons
        Button(
            onClick = onAnalyzeAnotherVideo,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = RoundedCornerShape(32.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF009688))
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = Color.White
                )
                // Spacer(modifier = Modifier.width(8.dp)) // Already has enough padding in button content?
                Text(
                    text = "    Analyze Another Video",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onBackToExercise,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(bottom = 24.dp),
            shape = RoundedCornerShape(32.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF009688)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF009688))
        ) {
            Text(
                text = "Back to Exercise",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun MetricCard(
    modifier: Modifier = Modifier,
    iconContainerColor: Color,
    iconColor: Color,
    value: String,
    label: String,
    borderColor: Color,
    backgroundColor: Color = Color.White
) {
    Surface(
        modifier = modifier
            .border(1.dp, borderColor, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        color = backgroundColor
    ) {
        Column(
            modifier = Modifier
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = iconContainerColor
            ) {
                Box(contentAlignment = Alignment.Center) {
                    when (label) {
                        "Total Reps" -> Text("~", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = iconColor)
                        "Correct" -> Icon(
                            painter = painterResource(id = R.drawable.ic_check_circle),
                            contentDescription = null,
                            tint = iconColor,
                            modifier = Modifier.size(16.dp)
                        )
                        "Wrong" -> Text("×", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = iconColor)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = value,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1D2A38)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                color = if (label == "Wrong") Color(0xFFE11D48) else if (label == "Correct") Color(0xFF16A34A) else Color(0xFF64748B)
            )
        }
    }
}

@Composable
fun CorrectionItem(number: String, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            modifier = Modifier.size(24.dp),
            shape = CircleShape,
            color = Color(0xFFFEF3C7)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = number,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD97706)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            fontSize = 16.sp,
            color = Color(0xFF475569),
            lineHeight = 24.sp
        )
    }
}
