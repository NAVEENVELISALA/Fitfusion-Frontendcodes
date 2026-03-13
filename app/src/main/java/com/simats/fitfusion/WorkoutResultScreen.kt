package com.simats.fitfusion

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun WorkoutResultScreen(
    result: AnalysisResult,
    onAnalyzeAnother: () -> Unit,
    onBackToExercise: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .padding(24.dp)
    ) {
        Text(
            text = "Workout Analysis Result",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1D2A38)
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Exercise: ${result.exerciseName}",
            fontSize = 18.sp,
            color = Color(0xFF64748B)
        )

        Spacer(Modifier.height(24.dp))

        // Stats Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(title = "Total Reps", value = result.totalReps.toString(), bg = Color(0xFFF1F5F9), modifier = Modifier.weight(1f))
            StatCard(title = "Correct", value = result.correctReps.toString(), bg = Color(0xFFE8FDF6), modifier = Modifier.weight(1f))
            StatCard(title = "Wrong", value = result.wrongReps.toString(), bg = Color(0xFFFFECEC), modifier = Modifier.weight(1f))
        }

        Spacer(Modifier.height(20.dp))

        // Accuracy card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF009688)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Overall Accuracy", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text("${result.accuracyPercent}%", color = Color.White, fontSize = 56.sp, fontWeight = FontWeight.Black)
            }
        }

        Spacer(Modifier.height(20.dp))

        // Corrections list
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            color = Color.White
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Common Corrections",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1D2A38)
                )
                Spacer(Modifier.height(12.dp))

                result.corrections.forEachIndexed { i, item ->
                    Text(
                        text = "${i + 1}. $item",
                        fontSize = 16.sp,
                        color = Color(0xFF334155)
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = onAnalyzeAnother,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF009688))
        ) {
            Text("Analyze Another Video", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = onBackToExercise,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text("Back to Exercise", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF009688))
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, bg: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.height(120.dp),
        shape = RoundedCornerShape(22.dp),
        color = bg
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontSize = 34.sp, fontWeight = FontWeight.Black, color = Color(0xFF1D2A38))
            Spacer(Modifier.height(6.dp))
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF64748B))
        }
    }
}