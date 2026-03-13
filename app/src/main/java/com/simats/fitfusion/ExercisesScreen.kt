package com.simats.fitfusion

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Lottie imports
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition

@Composable
fun ExercisesScreen(onBack: () -> Unit, onExerciseClick: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9FBFC))
            .statusBarsPadding()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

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
                text = "Beginner Exercises",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1D2A38)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val goal = AppState.fitnessGoal.value
            
            ExerciseCard(
                title = "Jumping squats",
                reps = when(goal) {
                    "Weight Loss" -> "20 reps"
                    "Weight Gain" -> "10 reps"
                    else -> "12 reps"
                },
                onClick = { onExerciseClick("Jumping squats") }
            )

            ExerciseCard(
                title = "Punches",
                reps = when(goal) {
                    "Weight Loss" -> "50 reps"
                    "Weight Gain" -> "20 reps"
                    else -> "30 reps"
                },
                onClick = { onExerciseClick("Punches") }
            )

            ExerciseCard(
                title = "Single leg hip rotation",
                reps = when(goal) {
                    "Weight Loss" -> "15 reps/side"
                    "Weight Gain" -> "10 reps/side"
                    else -> "12 reps/side"
                },
                onClick = { onExerciseClick("Single leg hip rotation") }
            )

            ExerciseCard(
                title = "Shoulder stretch",
                reps = when(goal) {
                    "Weight Loss" -> "30 sec"
                    "Weight Gain" -> "15 sec"
                    else -> "20 sec"
                },
                onClick = { onExerciseClick("Shoulder stretch") }
            )

            ExerciseCard(
                title = "Squat Reach",
                reps = when(goal) {
                    "Weight Loss" -> "20 reps"
                    "Weight Gain" -> "12 reps"
                    else -> "15 reps"
                },
                onClick = { onExerciseClick("Squat Reach") }
            )

            ExerciseCard(
                title = "Jumping jack",
                reps = when(goal) {
                    "Weight Loss" -> "60 sec"
                    "Weight Gain" -> "30 sec"
                    else -> "45 sec"
                },
                onClick = { onExerciseClick("Jumping jack") }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ExerciseCard(title: String, reps: String, onClick: () -> Unit = {}) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(32.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(32.dp),
        color = Color.White
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Animation / Placeholder box
            Surface(
                modifier = Modifier.size(80.dp),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFFF8FAFC)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    // ✅ Pick animation based on title (for list)
                    val rawResId = when (title.trim().lowercase()) {
                        "jumping squats" -> R.raw.jumping_squats
                        "squat reach" -> R.raw.squat_reach
                        "punches" -> R.raw.punches
                        "single leg hip rotation" -> R.raw.singleleghip_rotation
                        "shoulder stretch" -> R.raw.shoulder_stretch
                        "jumping jack" -> R.raw.jumping_jack
                        else -> null
                    }

                    if (rawResId != null) {
                        val composition by rememberLottieComposition(
                            LottieCompositionSpec.RawRes(rawResId)
                        )
                        val progress by animateLottieCompositionAsState(
                            composition = composition,
                            iterations = LottieConstants.IterateForever,
                            isPlaying = true
                        )

                        LottieAnimation(
                            composition = composition,
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp)
                        )
                    } else {
                        Text(
                            text = "Exercise\nAnimation\nPlaceholder",
                            fontSize = 8.sp,
                            color = Color(0xFFCBD5E1),
                            modifier = Modifier.padding(4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1D2A38)
                )
                Text(
                    text = reps,
                    fontSize = 14.sp,
                    color = Color(0xFF64748B)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    color = Color(0xFFE0F2F1),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "POSE CHECK AVAILABLE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF009688),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = Color(0xFFCBD5E1)
            )
        }
    }
}