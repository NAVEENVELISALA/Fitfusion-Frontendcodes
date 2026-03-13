package com.simats.fitfusion

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.simats.fitfusion.network.ActivityRepository
import com.simats.fitfusion.network.ApiClient
import com.simats.fitfusion.ui.theme.FitFusionTheme
import kotlinx.coroutines.*
import java.time.LocalDate

class MainActivity : ComponentActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var stepSensor: Sensor? = null
    private val REQ_ACTIVITY = 101

    private var sensorStarted = false
    private var lastSyncTime = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACTIVITY_RECOGNITION),
                REQ_ACTIVITY
            )
        }

        // IMPORTANT: Load backend data first
        loadTodayActivity()

        setContent {
            FitFusionTheme {
                MainScreen()
            }
        }
    }

    // -----------------------------
    // Load today's activity
    // -----------------------------
    private fun loadTodayActivity() {
        println("USER ID = " + SessionManager.userId)

        CoroutineScope(Dispatchers.IO).launch {

            try {

                val response =
                    ApiClient.apiService.getTodayActivity(SessionManager.userId)

                withContext(Dispatchers.Main) {

                    if (response.isSuccessful && response.body() != null) {

                        val data = response.body()!!

                        AppState.stepsToday.intValue = data.steps
                        AppState.waterMl.intValue = data.waterMl
                        AppState.caloriesKcal.intValue = data.calories
                    }

                    startSensor()
                }

            } catch (e: Exception) {
                e.printStackTrace()

                withContext(Dispatchers.Main) {
                    startSensor()
                }
            }
        }
    }

    // -----------------------------
    // Start sensor AFTER backend loads
    // -----------------------------
    private fun startSensor() {

        if (sensorStarted) return

        sensorStarted = true

        if (stepSensor != null) {
            sensorManager.registerListener(
                this,
                stepSensor,
                SensorManager.SENSOR_DELAY_UI
            )
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
        sensorStarted = false
    }

    override fun onSensorChanged(event: SensorEvent?) {

        if (event?.sensor?.type == Sensor.TYPE_STEP_COUNTER) {

            val totalSteps = event.values[0]

            // Preserve backend value
            if (AppState.stepBase == null) {
                AppState.stepBase = totalSteps - AppState.stepsToday.intValue
            }

            val steps = (totalSteps - (AppState.stepBase ?: totalSteps))
                .toInt()
                .coerceAtLeast(0)

            AppState.stepsToday.intValue = steps
            AppState.caloriesKcal.intValue = (steps * 0.04).toInt()

            val now = System.currentTimeMillis()

            if (now - lastSyncTime > 30000) {

                lastSyncTime = now

                CoroutineScope(Dispatchers.IO).launch {
                    ActivityRepository.saveActivity()
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}

@Composable
fun MainScreen() {

    var selectedTab by remember { mutableStateOf("Home") }
    var selectedExercise by remember { mutableStateOf("") }
    var selectedHistoryItem by remember { mutableStateOf<HistoryItem?>(null) }
    val context = LocalContext.current

    // Weekly activity data
    val weeklySteps = remember { mutableStateListOf(0f, 0f, 0f, 0f, 0f, 0f, 0f) }
    val weeklyCalories = remember { mutableStateListOf(0f, 0f, 0f, 0f, 0f, 0f, 0f) }
    val weeklyWater = remember { mutableStateListOf(0f, 0f, 0f, 0f, 0f, 0f, 0f) }

    LaunchedEffect(selectedTab) {
        if (selectedTab == "Progress") {
            try {
                val response = ApiClient.apiService.getWeeklyProgress(SessionManager.userId)
                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!
                    val today = LocalDate.now()
                    val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
                    val sunday = monday.plusDays(6)

                    val newSteps = FloatArray(7) { 0f }
                    val newCals = FloatArray(7) { 0f }
                    val newWater = FloatArray(7) { 0f }

                    data.forEach { record ->
                        try {
                            val d = LocalDate.parse(record.date)
                            if (!d.isBefore(monday) && !d.isAfter(sunday)) {
                                val idx = d.dayOfWeek.value - 1
                                if (idx in 0..6) {
                                    newSteps[idx] = record.steps.toFloat()
                                    newCals[idx] = record.calories.toFloat()
                                    newWater[idx] = record.waterMl / 1000f
                                }
                            }
                        } catch (e: Exception) {}
                    }

                    for (i in 0..6) {
                        weeklySteps[i] = newSteps[i]
                        weeklyCalories[i] = newCals[i]
                        weeklyWater[i] = newWater[i]
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    val todayIdx = LocalDate.now().dayOfWeek.value - 1

    val displaySteps = weeklySteps.toMutableList().apply {
        if (size > todayIdx && todayIdx >= 0) this[todayIdx] = AppState.stepsToday.intValue.toFloat()
    }
    val displayCalories = weeklyCalories.toMutableList().apply {
        if (size > todayIdx && todayIdx >= 0) this[todayIdx] = AppState.caloriesKcal.intValue.toFloat()
    }
    val displayWaterTotal = weeklyWater.mapIndexed { i, v ->
        if (i == todayIdx) AppState.waterMl.intValue / 1000f else v
    }.sum()

    Scaffold(
        bottomBar = {
            CustomBottomNavigation(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        },
        containerColor = Color(0xFFF9FBFC)
    ) { innerPadding ->

        Box(
            modifier = Modifier.padding(
                bottom = innerPadding.calculateBottomPadding()
            )
        ) {

            when (selectedTab) {

                "Home" -> HomeScreen(
                    onWaterClick = { selectedTab = "Water" },
                    onWorkoutClick = { selectedTab = "TodayWorkout" }, // Fixed routing for 'Start Workout'
                    onSettingsClick = { selectedTab = "Settings" },
                    onAiClick = { selectedTab = "FAQ" },
                    onBmiClick = { selectedTab = "BMI" },
                    onNutritionClick = { selectedTab = "Nutrition" },
                    onProgressClick = { selectedTab = "Progress" },
                    onAchievementsClick = { selectedTab = "Achievements" }
                )

                "Water" -> WaterScreen(
                    onBack = { selectedTab = "Home" }
                )

                "BMI" -> BmiCalculatorScreen(
                    onBack = { selectedTab = "Home" }
                )

                "Nutrition" -> NutritionScreen(
                    onBack = { selectedTab = "Home" }
                )

                "Progress" -> ProgressScreen(
                    onBack = { selectedTab = "Home" },
                    stepsData = displaySteps,
                    caloriesData = displayCalories,
                    waterTotal = displayWaterTotal
                )

                "Achievements" -> AchievementsScreen(
                    onBack = { selectedTab = "Home" }
                )

                "TodayWorkout" -> WorkoutScreen(
                    onBack = { selectedTab = "Home" },
                    onViewExercisesClick = { selectedTab = "Workout" }
                )

                "Workout" -> ExercisesScreen(
                    onBack = { selectedTab = "Home" },
                    onExerciseClick = { exercise ->
                        selectedExercise = exercise
                        selectedTab = "ExerciseDetail"
                    }
                )

                "ExerciseDetail" -> ExerciseDetailScreen(
                    exerciseName = selectedExercise,
                    onBack = { selectedTab = "Workout" },
                    onStartExercise = { 
                        selectedTab = "ActiveWorkout" 
                    },
                    onCheckForm = {
                        selectedTab = "PostureCorrection"
                    },
                    onAnalyzeVideo = {
                        selectedTab = "PostureCorrection" // PostureCorrectionFlow handles upload
                    }
                )

                "ActiveWorkout" -> ActiveWorkoutScreen(
                    exerciseName = selectedExercise,
                    onBack = { selectedTab = "ExerciseDetail" },
                    onBackToExerciseList = { selectedTab = "Workout" },
                    onGoToNextExerciseDetail = { nextExercise ->
                        selectedExercise = nextExercise
                        selectedTab = "ExerciseDetail"
                    },
                    onFinishWorkout = { selectedTab = "Home" }
                )

                "PostureCorrection" -> PostureCorrectionFlow(
                    exerciseName = selectedExercise,
                    onBack = { selectedTab = "ExerciseDetail" }
                )

                "History" -> HistoryScreen(
                    onBack = { selectedTab = "Home" },
                    onHistoryItemClick = { item -> 
                        selectedHistoryItem = item
                        selectedTab = "HistoryDetail" 
                    }
                )

                "HistoryDetail" -> HistoryDetailScreen(
                    historyItem = selectedHistoryItem,
                    onBack = { selectedTab = "History" }
                )

                "Settings" -> SettingsScreen(
                    onBack = { selectedTab = "Home" },
                    onEditProfileClick = { selectedTab = "EditProfile" },
                    onFitnessPreferencesClick = { selectedTab = "FitnessPreferences" },
                    onAboutAppClick = { selectedTab = "AboutApp" },
                    onFaqClick = { selectedTab = "FAQ" },
                    onLogout = {
                        SessionManager.clear()
                        PrefManager.clear(context)
                        
                        // Reset AppState
                        AppState.userName.value = ""
                        AppState.stepsToday.intValue = 0
                        AppState.waterMl.intValue = 0
                        AppState.caloriesKcal.intValue = 0
                        AppState.stepBase = null

                        context.startActivity(Intent(context, LoginActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        })
                        (context as? Activity)?.finish()
                    }
                )

                "EditProfile" -> EditProfileScreen(
                    onBack = { selectedTab = "Settings" }
                )

                "FitnessPreferences" -> FitnessPreferencesScreen(
                    onBack = { selectedTab = "Settings" }
                )

                "FAQ" -> FitFusionAssistantScreen(
                    onBack = { selectedTab = "Settings" }
                )

                "AboutApp" -> AboutAppScreen(
                    onBack = { selectedTab = "Settings" }
                )

                else -> HomeScreen(
                    onWaterClick = { selectedTab = "Water" },
                    onWorkoutClick = { selectedTab = "TodayWorkout" }, // Fixed routing for 'Start Workout'
                    onSettingsClick = { selectedTab = "Settings" },
                    onAiClick = { selectedTab = "AI" },
                    onBmiClick = { selectedTab = "BMI" },
                    onNutritionClick = { selectedTab = "Nutrition" },
                    onProgressClick = { selectedTab = "Progress" },
                    onAchievementsClick = { selectedTab = "Achievements" }
                )
            }
        }
    }
}
