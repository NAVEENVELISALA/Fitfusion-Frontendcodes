package com.simats.fitfusion

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FitnessPreferencesScreen(onBack: () -> Unit) {
    var selectedGoal by remember { mutableStateOf(AppState.fitnessGoal.value) }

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
                text = "Fitness Preferences",
                fontSize = 24.sp,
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
            Text(text = "CURRENT GOAL", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8), letterSpacing = 1.sp)
            Spacer(modifier = Modifier.height(16.dp))

            PreferenceCard(
                title = "Weight Loss",
                iconRes = R.drawable.ic_weight_loss,
                isSelected = selectedGoal == "Weight Loss",
                onClick = { selectedGoal = "Weight Loss" }
            )
            Spacer(modifier = Modifier.height(16.dp))
            PreferenceCard(
                title = "Keep Fit",
                iconRes = R.drawable.ic_keep_fit,
                isSelected = selectedGoal == "Keep Fit",
                onClick = { selectedGoal = "Keep Fit" }
            )
            Spacer(modifier = Modifier.height(16.dp))
            PreferenceCard(
                title = "Weight Gain",
                iconRes = R.drawable.ic_weight_gain,
                isSelected = selectedGoal == "Weight Gain",
                onClick = { selectedGoal = "Weight Gain" }
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Save Button
            val context = androidx.compose.ui.platform.LocalContext.current
            Button(
                onClick = {
                    AppState.fitnessGoal.value = selectedGoal
                    PrefManager.saveGoal(context, selectedGoal)
                    onBack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = Color(0xFF00BFA5)),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00BFA5))
            ) {
                Text(text = "Save Preferences", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun PreferenceCard(title: String, iconRes: Int, isSelected: Boolean, onClick: () -> Unit) {
    val borderColor = if (isSelected) Color(0xFF2DD4BF) else Color.Transparent
    val backgroundColor = Color.White

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(88.dp)
            .shadow(4.dp, RoundedCornerShape(24.dp))
            .border(2.dp, borderColor, RoundedCornerShape(24.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        color = backgroundColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFF8FAFC)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = null,
                        tint = if (isSelected) Color(0xFF0D9488) else Color(0xFF94A3B8),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color(0xFF0D9488) else Color(0xFF1D2A38),
                modifier = Modifier.weight(1f)
            )
            if (isSelected) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_check_circle),
                    contentDescription = "Selected",
                    tint = Color(0xFF0D9488),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
