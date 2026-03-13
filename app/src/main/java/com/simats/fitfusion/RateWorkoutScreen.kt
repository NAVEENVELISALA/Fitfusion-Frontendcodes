package com.simats.fitfusion

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RateWorkoutScreen(onSubmit: () -> Unit) {
    var rating by remember { mutableIntStateOf(4) }
    var difficulty by remember { mutableStateOf("Good") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Box(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Rate Workout",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1D2A38),
                modifier = Modifier.align(Alignment.CenterStart)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Question
        Text(
            text = "How was it?",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1D2A38)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Star Rating
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(5) { index ->
                val isSelected = index < rating
                Icon(
                    imageVector = if (isSelected) Icons.Default.Star else Icons.Outlined.StarOutline,
                    contentDescription = null,
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { rating = index + 1 },
                    tint = if (isSelected) Color(0xFFFFB800) else Color(0xFFE2E8F0)
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Difficulty Selector
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DifficultyChip(
                text = "Too Easy",
                isSelected = difficulty == "Too Easy",
                onClick = { difficulty = "Too Easy" },
                modifier = Modifier.weight(1f)
            )
            DifficultyChip(
                text = "Good",
                isSelected = difficulty == "Good",
                onClick = { difficulty = "Good" },
                modifier = Modifier.weight(1f)
            )
            DifficultyChip(
                text = "Hard",
                isSelected = difficulty == "Hard",
                onClick = { difficulty = "Hard" },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.weight(1.5f))

        // Submit Button
        Button(
            onClick = onSubmit,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .shadow(12.dp, RoundedCornerShape(20.dp), spotColor = Color(0xFF009688).copy(alpha = 0.5f)),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF009688)
            )
        ) {
            Text(
                text = "Submit",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun DifficultyChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(56.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) Color(0xFF009688) else Color(0xFFF1F5F9),
        contentColor = if (isSelected) Color.White else Color(0xFF64748B)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
