package com.simats.fitfusion

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.fitfusion.network.ApiClient
import com.simats.fitfusion.ui.theme.FitFusionTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GoalActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FitFusionTheme {
                GoalScreen(onBack = { finish() })
            }
        }
    }
}

@Composable
fun GoalScreen(onBack: () -> Unit) {
    var selectedGoal by remember { mutableStateOf("Weight Loss") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                // Back Button Card
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .align(Alignment.CenterStart)
                        .clickable { onBack() },
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                    shadowElevation = 2.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_back),
                            contentDescription = "Back",
                            tint = Color(0xFF1D2A38),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Centered Title
                Text(
                    text = "Choose Your Goal",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1D2A38),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            GoalItem(
                title = "Weight Loss",
                subtitle = "Burn fat & get lean",
                iconRes = R.drawable.ic_weight_loss,
                isSelected = selectedGoal == "Weight Loss",
                onClick = { selectedGoal = "Weight Loss" }
            )
            Spacer(modifier = Modifier.height(20.dp))
            GoalItem(
                title = "Keep Fit",
                subtitle = "Stay healthy & active",
                iconRes = R.drawable.ic_keep_fit,
                isSelected = selectedGoal == "Keep Fit",
                onClick = { selectedGoal = "Keep Fit" }
            )
            Spacer(modifier = Modifier.height(20.dp))
            GoalItem(
                title = "Weight Gain",
                subtitle = "Build muscle & strength",
                iconRes = R.drawable.ic_weight_gain,
                isSelected = selectedGoal == "Weight Gain",
                onClick = { selectedGoal = "Weight Gain" }
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    isLoading = true
                    scope.launch(Dispatchers.IO) {
                        try {
                            // First, try to update on backend
                            val response = ApiClient.apiService.updateProfile(
                                SessionManager.userId,
                                mapOf(
                                    "gender" to AppState.gender.value,
                                    "height" to AppState.heightCm.intValue.toString(),
                                    "weight" to AppState.weightKg.intValue.toString(),
                                    "goal" to selectedGoal
                                )
                            )
                            
                            withContext(Dispatchers.Main) {
                                isLoading = false
                                // Save locally regardless of backend update for navigation purposes
                                AppState.fitnessGoal.value = selectedGoal
                                PrefManager.saveGoal(context, selectedGoal)
                                PrefManager.saveGender(context, AppState.gender.value)
                                PrefManager.saveHeight(context, AppState.heightCm.intValue)
                                PrefManager.saveWeight(context, AppState.weightKg.intValue)

                                val intent = Intent(context, MainActivity::class.java).apply {
                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                }
                                context.startActivity(intent)
                                (context as? Activity)?.finish()
                                
                                if (!response.isSuccessful) {
                                    Toast.makeText(context, "Note: Backend sync pending", Toast.LENGTH_SHORT).show()
                                }
                            }
                        } catch (e: Exception) {
                            withContext(Dispatchers.Main) {
                                isLoading = false
                                // Save locally and proceed to Home even if network fails
                                AppState.fitnessGoal.value = selectedGoal
                                PrefManager.saveGoal(context, selectedGoal)
                                PrefManager.saveGender(context, AppState.gender.value)
                                PrefManager.saveHeight(context, AppState.heightCm.intValue)
                                PrefManager.saveWeight(context, AppState.weightKg.intValue)

                                val intent = Intent(context, MainActivity::class.java).apply {
                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                }
                                context.startActivity(intent)
                                (context as? Activity)?.finish()
                                
                                Toast.makeText(context, "Network error: saved locally", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .shadow(8.dp, RoundedCornerShape(18.dp)),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00BFA5)),
                shape = RoundedCornerShape(18.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text(
                        text = "Continue",
                        fontSize = 18.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun GoalItem(title: String, subtitle: String, iconRes: Int, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .shadow(if (isSelected) 4.dp else 1.dp, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = if (isSelected) BorderStroke(2.dp, Color(0xFF00BFA5)) else null
    ) {
        Row(
            modifier = Modifier
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = RoundedCornerShape(16.dp),
                color = if (isSelected) Color(0xFFD1F7F1) else Color(0xFFF8FAFC)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = title,
                        tint = if (isSelected) Color(0xFF00BFA5) else Color(0xFF64748B),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(20.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1D2A38)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 14.sp,
                    color = Color(0xFF64748B)
                )
            }
        }
    }
}
