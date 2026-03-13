package com.simats.fitfusion

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.*

data class WorkoutExercise(
    val name: String,
    val totalReps: Int,
    val animationRes: Int? = null
)

@Composable
fun ActiveWorkoutScreen(
    exerciseName: String, 
    onBack: () -> Unit,
    onBackToExerciseList: () -> Unit = {},
    onGoToNextExerciseDetail: (String) -> Unit = {},
    onFinishWorkout: () -> Unit
) {
    val beginnerExercises = listOf(
        WorkoutExercise("Jumping squats", 12, R.raw.jumping_squats),
        WorkoutExercise("Punches", 30, R.raw.punches),
        WorkoutExercise("Single leg hip rotation", 12, R.raw.singleleghip_rotation),
        WorkoutExercise("Shoulder stretch", 20, R.raw.shoulder_stretch),
        WorkoutExercise("Squat Reach", 15, R.raw.squat_reach),
        WorkoutExercise("Jumping jack", 45, R.raw.jumping_jack)
    )

    val intermediateExercises = listOf(
        WorkoutExercise("split jump", 15, R.raw.splitjump_exercise),
        WorkoutExercise("burpee and jump", 10, R.raw.burpee_jumpexercise),
        WorkoutExercise("military push ups", 12, R.raw.military_pushups),
        WorkoutExercise("reverse crunches", 20, R.raw.reverse_crunches),
        WorkoutExercise("wide arm push ups", 12, R.raw.wide_arm_push_up),
        WorkoutExercise("squat kicks", 16, R.raw.squat_kicks),
        WorkoutExercise("inch worms", 10, R.raw.inchworm),
        WorkoutExercise("staggered push ups", 12, R.raw.staggered_push_ups)
    )

    val exercises = remember {
        if (AppState.fitnessLevel.value == "Intermediate") intermediateExercises else beginnerExercises
    }

    var currentIndex by remember { 
        mutableIntStateOf(exercises.indexOfFirst { it.name.equals(exerciseName, ignoreCase = true) }.coerceAtLeast(0)) 
    } 
    var isPaused by remember { mutableStateOf(false) }
    
    val currentExercise = exercises.getOrNull(currentIndex) ?: exercises[0]
    var currentRep by remember(currentIndex) { mutableIntStateOf(0) }
    var showRestScreen by remember { mutableStateOf(false) }
    var isCompleted by remember { mutableStateOf(false) }
    var showRateScreen by remember { mutableStateOf(false) }
    
    // Counter logic
    LaunchedEffect(isPaused, currentRep, currentIndex, showRestScreen, isCompleted, showRateScreen) {
        if (!isPaused && !showRestScreen && !isCompleted && !showRateScreen && currentRep < currentExercise.totalReps) {
            kotlinx.coroutines.delay(2000L) // Slower: 2 seconds per rep
            currentRep++
        } else if (currentRep >= currentExercise.totalReps && !showRestScreen && !isCompleted && !showRateScreen) {
            // Delay slightly to show the last rep completed
            kotlinx.coroutines.delay(500L)
            if (currentIndex < exercises.size - 1) {
                if (currentExercise.name.equals("Shoulder stretch", ignoreCase = true)) {
                    val nextExercise = exercises[currentIndex + 1].name
                    onGoToNextExerciseDetail(nextExercise)
                } else {
                    showRestScreen = true
                }
            } else {
                showRateScreen = true
            }
        }
    }
    
    val totalExercises = exercises.size
    val progress = (currentIndex + 1).toFloat() / totalExercises
    val percentCompleted = ((currentIndex + 1).toFloat() / totalExercises * 100).toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
    ) {
        // Header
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
                text = "Workout",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1D2A38)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Progress Section
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "EXERCISE ${currentIndex + 1} OF $totalExercises",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF94A3B8)
                )
                Text(
                    text = "$percentCompleted% Completed",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF009688)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = Color(0xFF009688),
                trackColor = Color(0xFFF1F5F9),
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Animation Box
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .padding(horizontal = 24.dp),
            shape = RoundedCornerShape(48.dp),
            color = Color(0xFFF1F5F9)
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (currentExercise.animationRes != null) {
                    val composition by rememberLottieComposition(
                        LottieCompositionSpec.RawRes(currentExercise.animationRes)
                    )
                    LottieAnimation(
                        composition = composition,
                        iterations = LottieConstants.IterateForever,
                        isPlaying = !isPaused,
                        modifier = Modifier.fillMaxSize().padding(24.dp)
                    )
                } else {
                    Text(
                        text = "EXERCISE ANIMATION PLACEHOLDER",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFCBD5E1),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Exercise Info
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = currentExercise.name,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF1D2A38)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$currentRep",
                    fontSize = 72.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF009688)
                )
                Text(
                    text = " / ${currentExercise.totalReps}",
                    fontSize = 72.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF1D2A38)
                )
            }
            Text(
                text = "REPETITIONS",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF94A3B8),
                letterSpacing = 1.sp
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Controls
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            shape = RoundedCornerShape(topStart = 48.dp, topEnd = 48.dp),
            color = Color(0xFFF8FAFC)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Previous Button
                IconButton(
                    onClick = {
                        if (currentExercise.name.equals("Shoulder stretch", ignoreCase = true)) {
                            onBackToExerciseList()
                        } else if (currentIndex > 0) {
                            currentIndex--
                        }
                    },
                    modifier = Modifier.size(64.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Previous",
                        tint = Color(0xFFCBD5E1),
                        modifier = Modifier.size(40.dp)
                    )
                }

                // Play/Pause Button
                Surface(
                    modifier = Modifier
                        .size(88.dp)
                        .shadow(12.dp, CircleShape, spotColor = Color(0xFF009688))
                        .clickable { isPaused = !isPaused },
                    shape = CircleShape,
                    color = Color(0xFF009688)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                            contentDescription = if (isPaused) "Play" else "Pause",
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                // Next Button
                IconButton(
                    onClick = {
                        if (currentExercise.name.equals("Shoulder stretch", ignoreCase = true)) {
                            if (currentIndex < totalExercises - 1) {
                                val nextEx = exercises[currentIndex + 1].name
                                onGoToNextExerciseDetail(nextEx)
                            } else {
                                showRateScreen = true
                            }
                        } else if (currentIndex < totalExercises - 1) {
                            currentIndex++
                        }
                    },
                    modifier = Modifier.size(64.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Next",
                        tint = Color(0xFFCBD5E1),
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
        }
    }

    if (showRestScreen) {
        val nextIndex = currentIndex + 1
        val nextExercise = exercises.getOrNull(nextIndex)
        if (nextExercise != null) {
            RestScreen(
                nextExerciseName = nextExercise.name,
                nextExerciseReps = "${nextExercise.totalReps} reps",
                onSkipRest = {
                    showRestScreen = false
                    currentIndex++
                }
            )
        }
    }

    if (showRateScreen) {
        RateWorkoutScreen(
            onSubmit = {
                showRateScreen = false
                isCompleted = true
            }
        )
    }

    if (isCompleted) {
        WorkoutCompletionScreen(
            doneCount = exercises.size.toString(),
            calories = if (AppState.fitnessLevel.value == "Intermediate") "320" else "85",
            onReturnHome = onFinishWorkout
        )
    }
}
