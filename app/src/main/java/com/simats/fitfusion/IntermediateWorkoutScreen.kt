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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition

@Composable
fun IntermediateWorkoutScreen(onBack: () -> Unit, onExerciseClick: (String) -> Unit) {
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
                text = "Intermediate Workout",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1D2A38)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            // Info Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                shape = RoundedCornerShape(24.dp),
                color = Color.White
            ) {
                Text(
                    text = "Intermediate workouts focus on intensity and flow. Form check is available in Beginner mode.",
                    modifier = Modifier.padding(24.dp),
                    fontSize = 14.sp,
                    color = Color(0xFF64748B),
                    lineHeight = 22.sp
                )
            }

            // Exercise List
            IntermediateExerciseItem("split jump", "15 reps", onClick = { onExerciseClick("split jump") })
            IntermediateExerciseItem("burpee and jump", "10 reps", onClick = { onExerciseClick("burpee and jump") })
            IntermediateExerciseItem("military push ups", "12 reps", onClick = { onExerciseClick("military push ups") })
            IntermediateExerciseItem("reverse crunches", "20 reps", onClick = { onExerciseClick("reverse crunches") })
            IntermediateExerciseItem("wide arm push ups", "12 reps", onClick = { onExerciseClick("wide arm push ups") })
            IntermediateExerciseItem("squat kicks", "16 reps", onClick = { onExerciseClick("squat kicks") })
            IntermediateExerciseItem("inch worms", "10 reps", onClick = { onExerciseClick("inch worms") })
            IntermediateExerciseItem("staggered push ups", "12 reps", onClick = { onExerciseClick("staggered push ups") })

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun IntermediateExerciseItem(title: String, quantity: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .shadow(2.dp, RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = Color.White
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Animation/Thumbnail
            Surface(
                modifier = Modifier.size(64.dp),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFF8FAFC)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    val rawResId = when (title.trim().lowercase()) {
                        "split jump" -> R.raw.splitjump_exercise
                        "burpee and jump" -> R.raw.burpee_jumpexercise
                        "military push ups" -> R.raw.military_pushups
                        "reverse crunches" -> R.raw.reverse_crunches
                        "wide arm push ups" -> R.raw.wide_arm_push_up
                        "squat kicks" -> R.raw.squat_kicks
                        "inch worms" -> R.raw.inchworm
                        "staggered push ups" -> R.raw.staggered_push_ups
                        else -> null
                    }
                    
                    if (rawResId != null) {
                        val composition by rememberLottieComposition(
                            LottieCompositionSpec.RawRes(rawResId)
                        )
                        LottieAnimation(
                            composition = composition,
                            iterations = LottieConstants.IterateForever,
                            modifier = Modifier.fillMaxSize().padding(4.dp)
                        )
                    } else {
                        Text(
                            text = "Exercise Animation Placeholder",
                            fontSize = 8.sp,
                            color = Color(0xFFCBD5E1),
                            textAlign = TextAlign.Center,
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
                    text = quantity,
                    fontSize = 14.sp,
                    color = Color(0xFF64748B)
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Surface(
                    color = Color(0xFFF1F5F9),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "FLOW MODE – NO POSE CHECK",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF94A3B8)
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
