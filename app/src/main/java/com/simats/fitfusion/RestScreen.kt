package com.simats.fitfusion

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun RestScreen(
    nextExerciseName: String,
    nextExerciseReps: String,
    onSkipRest: () -> Unit
) {
    var timeLeft by remember { mutableStateOf(20) }

    // Timer logic
    LaunchedEffect(Unit) {
        while (timeLeft > 0) {
            delay(1000L)
            timeLeft--
        }
        onSkipRest() // Auto-navigate when timer hits 0
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF009688)) // Keeping the main brand teal
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Circular Timer Area
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(260.dp)
                    .drawBehind {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.3f),
                            style = Stroke(
                                width = 12.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(50f, 30f), 0f)
                            )
                        )
                    }
            ) {
                Text(
                    text = "TAKE A BREATH",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Large Countdown Number
            Text(
                text = timeLeft.toString(),
                color = Color.White,
                fontSize = 100.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(64.dp))

            // Info Section
            Text(
                text = "Get ready for next",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = "Next up: $nextExerciseName ($nextExerciseReps)",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 18.sp
            )

            Spacer(modifier = Modifier.height(80.dp))

            // Skip Button
            Button(
                onClick = onSkipRest,
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(64.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White.copy(alpha = 0.2f),
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Skip Rest",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
