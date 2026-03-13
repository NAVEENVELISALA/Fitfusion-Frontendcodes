package com.simats.fitfusion

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.* 
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.fitfusion.ui.theme.FitFusionTheme

class ProfileSetupActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PrefManager.getHeight(this)?.let { AppState.heightCm.intValue = it }
        PrefManager.getWeight(this)?.let { AppState.weightKg.intValue = it }

        setContent {
            FitFusionTheme {
                ProfileSetupScreen()
            }
        }
    }
}

@Composable
fun ProfileSetupScreen() {
    val context = LocalContext.current
    var selectedGender by remember { mutableStateOf("Male") }
    val height = AppState.heightCm.intValue
    val weight = AppState.weightKg.intValue

    val heightLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val newHeight = result.data?.getIntExtra("height", AppState.heightCm.intValue)!!
            AppState.heightCm.intValue = newHeight
            PrefManager.saveHeight(context, newHeight)
        }
    }

    val weightLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val newWeight = result.data?.getIntExtra("weight", AppState.weightKg.intValue)!!
            AppState.weightKg.intValue = newWeight
            PrefManager.saveWeight(context, newWeight)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFF9FBFC)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Set Up Your Profile",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1D2A38),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Gender Section
            Text(
                text = "GENDER",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF94A3B8),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            GenderCard("Male", selectedGender == "Male") { selectedGender = "Male" }
            Spacer(modifier = Modifier.height(12.dp))
            GenderCard("Female", selectedGender == "Female") { selectedGender = "Female" }
            Spacer(modifier = Modifier.height(12.dp))
            GenderCard("Prefer not to say", selectedGender == "Prefer not to say") { selectedGender = "Prefer not to say" }

            Spacer(modifier = Modifier.height(32.dp))

            // Physical Metrics Section
            Text(
                text = "PHYSICAL METRICS",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF94A3B8),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                MetricCard(
                    label = "Height",
                    value = "$height cm",
                    buttonText = "Update",
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            val intent = Intent(context, HeightActivity::class.java)
                            heightLauncher.launch(intent)
                        }
                )
                MetricCard(
                    label = "Weight",
                    value = "$weight kg",
                    buttonText = "Update",
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            val intent = Intent(context, WeightActivity::class.java)
                            weightLauncher.launch(intent)
                        }
                )
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(32.dp))

            // Continue Button
            Button(
                onClick = {
                    // Sync gender to AppState and PrefManager
                    AppState.gender.value = selectedGender
                    PrefManager.saveGender(context, selectedGender)

                    val intent = Intent(context, GoalActivity::class.java)
                    context.startActivity(intent)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF009688)),
                shape = RoundedCornerShape(16.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Text(
                    text = "Continue",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun GenderCard(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) Color(0xFFE0F2F1) else Color.White,
        border = if (isSelected) BorderStroke(1.5.dp, Color(0xFF009688)) else null,
        shadowElevation = if (isSelected) 0.dp else 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color(0xFF009688) else Color(0xFF1D2A38)
            )
            if (isSelected) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_check_circle),
                    contentDescription = "Selected",
                    tint = Color(0xFF009688),
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .padding(2.dp)
                ) {
                   Surface(
                       modifier = Modifier.fillMaxSize(),
                       shape = RoundedCornerShape(12.dp),
                       border = BorderStroke(1.dp, Color(0xFFE5E9F0)),
                       color = Color.Transparent
                   ) {}
                }
            }
        }
    }
}

@Composable
fun MetricCard(label: String, value: String, buttonText: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.height(160.dp),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                fontSize = 14.sp,
                color = Color(0xFF94A3B8)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1D2A38)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                color = Color(0xFFE0F2F1),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = buttonText,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF009688)
                )
            }
        }
    }
}
