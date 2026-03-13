package com.simats.fitfusion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun WorkoutCompletionScreen(
    doneCount: String,
    calories: String,
    onReturnHome: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(0.2f))

        // Trophy Icon
        Surface(
            modifier = Modifier.size(120.dp),
            shape = CircleShape,
            color = Color(0xFFF0FDFA) // Very light teal
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = "Trophy",
                    modifier = Modifier.size(60.dp),
                    tint = Color(0xFF009688)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Congratulations!",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1D2A38)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "You've crushed today's goals.",
            fontSize = 18.sp,
            color = Color(0xFF64748B)
        )

        Spacer(modifier = Modifier.weight(0.15f))

        // Summary Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SummaryCard(
                modifier = Modifier.weight(1f),
                iconId = R.drawable.ic_dumbbell,
                value = doneCount,
                label = "DONE",
                iconColor = Color(0xFF0D9488),
                bgColor = Color(0xFFF0FDFA)
            )
            SummaryCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Schedule,
                value = "12m",
                label = "TIME",
                iconColor = Color(0xFFEA580C),
                bgColor = Color(0xFFFFF7ED)
            )
            SummaryCard(
                modifier = Modifier.weight(1f),
                iconId = R.drawable.ic_flame,
                value = calories,
                label = "KCAL",
                iconColor = Color(0xFFDC2626),
                bgColor = Color(0xFFFEF2F2)
            )
        }

        Spacer(modifier = Modifier.weight(0.3f))

        // Action Button
        Button(
            onClick = onReturnHome,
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
                text = "Save & Return Home",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun SummaryCard(
    modifier: Modifier = Modifier,
    iconId: Int? = null,
    icon: ImageVector? = null,
    value: String,
    label: String,
    iconColor: Color,
    bgColor: Color
) {
    Surface(
        modifier = modifier.height(110.dp),
        shape = RoundedCornerShape(24.dp),
        color = bgColor
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (iconId != null) {
                Icon(
                    painter = painterResource(id = iconId),
                    contentDescription = label,
                    modifier = Modifier.size(24.dp),
                    tint = iconColor
                )
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    modifier = Modifier.size(24.dp),
                    tint = iconColor
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = iconColor
            )
            
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = iconColor.copy(alpha = 0.6f)
            )
        }
    }
}
