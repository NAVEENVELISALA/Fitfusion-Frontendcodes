package com.simats.fitfusion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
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

import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition

@Composable
fun ExerciseDetailScreen(
    exerciseName: String,
    onBack: () -> Unit,
    onStartExercise: () -> Unit,
    onCheckForm: () -> Unit,
    onAnalyzeVideo: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(top = 16.dp),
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
                text = exerciseName,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1D2A38)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .padding(horizontal = 24.dp),
            shape = RoundedCornerShape(32.dp),
            color = Color(0xFFF1F5F9)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                val rawResId = when (exerciseName.trim().lowercase()) {
                    "jumping squats" -> R.raw.jumping_squats
                    "squat reach" -> R.raw.squat_reach
                    "punches" -> R.raw.punches
                    "single leg hip rotation" -> R.raw.singleleghip_rotation
                    "shoulder stretch" -> R.raw.shoulder_stretch
                    "jumping jack" -> R.raw.jumping_jack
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
                            .padding(16.dp)
                    )
                } else {
                    Text(
                        text = "EXERCISE ANIMATION PLACEHOLDER",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFCBD5E1),
                        letterSpacing = 1.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            Text(
                text = "MUSCLES WORKED",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF94A3B8),
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (exerciseName.equals("split jump", ignoreCase = true)) {
                    MuscleChip("Quads")
                    MuscleChip("Glutes")
                    MuscleChip("Power")
                } else if (exerciseName.equals("burpee and jump", ignoreCase = true)) {
                    MuscleChip("Full Body")
                    MuscleChip("Cardio")
                } else if (exerciseName.equals("military push ups", ignoreCase = true)) {
                    MuscleChip("Chest")
                    MuscleChip("Triceps")
                    MuscleChip("Shoulders")
                } else if (exerciseName.equals("reverse crunches", ignoreCase = true)) {
                    MuscleChip("Lower Abs")
                    MuscleChip("Core")
                } else if (exerciseName.equals("wide arm push ups", ignoreCase = true)) {
                    MuscleChip("Outer Chest")
                    MuscleChip("Shoulders")
                } else if (exerciseName.equals("squat kicks", ignoreCase = true)) {
                    MuscleChip("Quads")
                    MuscleChip("Glutes")
                    MuscleChip("Core")
                } else if (exerciseName.equals("inch worms", ignoreCase = true)) {
                    MuscleChip("Hamstrings")
                    MuscleChip("Shoulders")
                    MuscleChip("Core")
                } else if (exerciseName.equals("staggered push ups", ignoreCase = true)) {
                    MuscleChip("Chest")
                    MuscleChip("Shoulders")
                    MuscleChip("Core")
                } else if (exerciseName.equals("Squat Reach", ignoreCase = true)) {
                    MuscleChip("Quads")
                    MuscleChip("Glutes")
                    MuscleChip("Shoulders")
                } else if (exerciseName.equals("Punches", ignoreCase = true)) {
                    MuscleChip("Shoulders")
                    MuscleChip("Core")
                    MuscleChip("Cardio")
                } else {
                    MuscleChip("Quads")
                    MuscleChip("Glutes")
                    MuscleChip("Power")
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "WHY IT’S GOOD",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF94A3B8),
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = when {
                    exerciseName.equals("split jump", ignoreCase = true) -> "Develops explosive power and improves balance."
                    exerciseName.equals("burpee and jump", ignoreCase = true) -> "The ultimate full-body conditioning exercise."
                    exerciseName.equals("military push ups", ignoreCase = true) -> "Increases triceps involvement and upper body strength."
                    exerciseName.equals("reverse crunches", ignoreCase = true) -> "Specifically targets the lower abdominal muscles."
                    exerciseName.equals("wide arm push ups", ignoreCase = true) -> "Focuses on the outer chest and front shoulders."
                    exerciseName.equals("squat kicks", ignoreCase = true) -> "Builds leg strength and improves balance."
                    exerciseName.equals("inch worms", ignoreCase = true) -> "Combines strength, stability, and flexibility."
                    exerciseName.equals("staggered push ups", ignoreCase = true) -> "Challenges core stability and chest muscles unevenly."
                    exerciseName.equals("Punches", ignoreCase = true) -> "Improves coordination and provides a great cardio burn."
                    else -> "Builds explosive power and increases heart rate."
                },
                fontSize = 16.sp,
                color = Color(0xFF475569),
                lineHeight = 24.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "HOW TO PERFORM",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF94A3B8),
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(16.dp))

            when {
                exerciseName.equals("split jump", ignoreCase = true) -> {
                    PerformStep(1, "Start in a lunge position.")
                    PerformStep(2, "Jump explosively into the air.")
                    PerformStep(3, "Switch your legs mid-air.")
                    PerformStep(4, "Land softly back in a lunge and repeat.")
                }
                exerciseName.equals("burpee and jump", ignoreCase = true) -> {
                    PerformStep(1, "Drop into a squat and place hands on floor.")
                    PerformStep(2, "Jump feet back into a plank.")
                    PerformStep(3, "Perform a push-up.")
                    PerformStep(4, "Jump feet back to hands and explosively jump up.")
                }
                exerciseName.equals("military push ups", ignoreCase = true) -> {
                    PerformStep(1, "Start in a high plank position.")
                    PerformStep(2, "Keep elbows tucked close to your ribs.")
                    PerformStep(3, "Lower your chest toward the floor.")
                    PerformStep(4, "Push back up with control.")
                }
                exerciseName.equals("reverse crunches", ignoreCase = true) -> {
                    PerformStep(1, "Lie on your back with arms at your sides.")
                    PerformStep(2, "Lift your legs and bend knees at 90 degrees.")
                    PerformStep(3, "Contract abs to lift hips off the floor.")
                    PerformStep(4, "Lower back down slowly.")
                }
                exerciseName.equals("wide arm push ups", ignoreCase = true) -> {
                    PerformStep(1, "Place hands wider than shoulder-width apart.")
                    PerformStep(2, "Lower your chest until it nearly touches the floor.")
                    PerformStep(3, "Keep your body in a straight line.")
                    PerformStep(4, "Push back to the start.")
                }
                exerciseName.equals("squat kicks", ignoreCase = true) -> {
                    PerformStep(1, "Perform a standard squat.")
                    PerformStep(2, "As you stand up, kick one leg forward.")
                    PerformStep(3, "Lower that leg and immediately go into another squat.")
                    PerformStep(4, "Alternate legs for each rep.")
                }
                exerciseName.equals("inch worms", ignoreCase = true) -> {
                    PerformStep(1, "Stand tall then reach down to touch the floor.")
                    PerformStep(2, "Walk your hands out into a plank position.")
                    PerformStep(3, "Hold for a second, then walk hands back to feet.")
                    PerformStep(4, "Stand back up and repeat.")
                }
                exerciseName.equals("staggered push ups", ignoreCase = true) -> {
                    PerformStep(1, "Start in a push-up position.")
                    PerformStep(2, "Place one hand slightly higher than the other.")
                    PerformStep(3, "Perform a push-up.")
                    PerformStep(4, "Switch hand positions and repeat.")
                }
                exerciseName.equals("Punches", ignoreCase = true) -> {
                    PerformStep(1, "Stand in an athletic stance.")
                    PerformStep(2, "Extend arms forward in a controlled punching motion.")
                    PerformStep(3, "Keep your core tight and rotate your torso slightly.")
                    PerformStep(4, "Breathe out with every punch.")
                }
                else -> {
                    PerformStep(1, "Perform a standard squat.")
                    PerformStep(2, "Explosively jump into the air at the bottom.")
                    PerformStep(3, "Land softly on the balls of your feet.")
                    PerformStep(4, "Immediately sink into the next squat.")
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Info Card (Conditional)
            if (AppState.fitnessLevel.value != "Beginner") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFFF8FAFC)
                ) {
                    Row(
                        modifier = Modifier.padding(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Info",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = "FORM CHECK IS AVAILABLE\nIN BEGINNER MODE.",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B),
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        if (AppState.fitnessLevel.value == "Beginner") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val isShoulderStretch = exerciseName.trim().lowercase() == "shoulder stretch"
                
                if (!isShoulderStretch) {
                    OutlinedButton(
                        onClick = onCheckForm,
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp),
                        shape = RoundedCornerShape(20.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF009688)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF009688))
                    ) {
                        Text(
                            text = "Check Form",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                val isFirstTwo = exerciseName.trim().lowercase() in listOf("jumping squats", "squat reach", "punches", "single leg hip rotation", "jumping jack")
                if (isFirstTwo) {
                    Button(
                        onClick = onAnalyzeVideo,
                        modifier = Modifier
                            .weight(1.5f)
                            .height(64.dp)
                            .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = Color(0xFF009688)),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF009688))
                    ) {
                        Text(
                            text = "Analyze Video",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                } else {
                    Button(
                        onClick = onStartExercise,
                        modifier = Modifier
                            .run { if (isShoulderStretch) fillMaxWidth() else weight(1.5f) }
                            .height(64.dp)
                            .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = Color(0xFF009688)),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF009688))
                    ) {
                        Text(
                            text = "Start Exercise",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        } else {
            val isFirstTwo = exerciseName.trim().lowercase() in listOf("jumping squats", "squat reach", "punches", "single leg hip rotation", "jumping jack")
            if (isFirstTwo) {
                Button(
                    onClick = onAnalyzeVideo,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .height(64.dp)
                        .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = Color(0xFF009688)),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF009688))
                ) {
                    Text(
                        text = "Analyze Video",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            } else {
                Button(
                    onClick = onStartExercise,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .height(64.dp)
                        .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = Color(0xFF009688)),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF009688))
                ) {
                    Text(
                        text = "Start Exercise",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun MuscleChip(text: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFF8FAFC),
        modifier = Modifier.height(40.dp)
    ) {
        Box(modifier = Modifier.padding(horizontal = 20.dp), contentAlignment = Alignment.Center) {
            Text(text = text, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1D2A38))
        }
    }
}

@Composable
fun PerformStep(number: Int, text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 20.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            modifier = Modifier.size(24.dp),
            shape = CircleShape,
            color = Color(0xFFF0FDFA)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(text = number.toString(), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2DD4BF))
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = text,
            fontSize = 16.sp,
            color = Color(0xFF475569),
            lineHeight = 24.sp
        )
    }
}
