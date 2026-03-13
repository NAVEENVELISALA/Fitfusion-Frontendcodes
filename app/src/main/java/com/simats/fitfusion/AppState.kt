package com.simats.fitfusion

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf

object AppState {

    // Logged in user
    var userId: Int = -1

    // User Profile
    val userName = mutableStateOf("User")
    val gender = mutableStateOf("Male")

    // Physical Info
    val heightCm = mutableIntStateOf(170)
    val weightKg = mutableIntStateOf(65)
    val fitnessLevel = mutableStateOf("Beginner")
    val fitnessGoal = mutableStateOf("Weight Loss")

    // Today's Activity
    val stepsToday = mutableIntStateOf(0)
    val caloriesKcal = mutableIntStateOf(0)
    val waterMl = mutableIntStateOf(0)

    // Achievements
    val totalWorkouts = mutableIntStateOf(0)
    val highestStreak = mutableIntStateOf(0)

    // Step counter base
    var stepBase: Float? = null
}