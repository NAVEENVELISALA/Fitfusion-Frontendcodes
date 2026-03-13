package com.simats.fitfusion

data class AnalysisResult(
    val exerciseName: String,
    val totalReps: Int,
    val correctReps: Int,
    val wrongReps: Int,
    val accuracyPercent: Int,
    val corrections: List<String>
)