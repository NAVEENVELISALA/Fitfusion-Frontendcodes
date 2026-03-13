package com.simats.fitfusion

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.simats.fitfusion.ui.theme.FitFusionTheme

class LevelActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FitFusionTheme {
                LevelScreen(onBack = { finish() })
            }
        }
    }
}

@Composable
fun LevelScreen(onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var selectedLevel by remember { mutableStateOf("Beginner") }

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

                // Title
                Text(
                    text = "Choose Your Level",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1D2A38),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            LevelItem(
                title = "Beginner",
                subtitle = "I'm new to fitness or getting back into it after a break.",
                iconRes = R.drawable.ic_lightning,
                isSelected = selectedLevel == "Beginner",
                isRecommended = true,
                onClick = { selectedLevel = "Beginner" }
            )
            Spacer(modifier = Modifier.height(20.dp))
            LevelItem(
                title = "Intermediate",
                subtitle = "I workout regularly and want to take it to the next level.",
                iconRes = R.drawable.ic_flame,
                isSelected = selectedLevel == "Intermediate",
                onClick = { selectedLevel = "Intermediate" }
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    AppState.fitnessLevel.value = selectedLevel
                    val intent = Intent(context, MainActivity::class.java)
                    context.startActivity(intent)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .shadow(8.dp, RoundedCornerShape(18.dp)),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00BFA5)),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(
                    text = "Continue",
                    fontSize = 18.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun LevelItem(
    title: String,
    subtitle: String,
    iconRes: Int,
    isSelected: Boolean,
    isRecommended: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .shadow(if (isSelected) 4.dp else 1.dp, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = if (isSelected) BorderStroke(2.dp, Color(0xFF00BFA5)) else null
    ) {
        Box(modifier = Modifier.padding(24.dp)) {
            if (isRecommended) {
                Surface(
                    modifier = Modifier.align(Alignment.TopEnd),
                    color = Color(0xFFE0F7F4),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "RECOMMENDED",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00BFA5)
                    )
                }
            }

            Column {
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
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1D2A38)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = subtitle,
                    fontSize = 14.sp,
                    color = Color(0xFF64748B),
                    lineHeight = 20.sp
                )
            }
        }
    }
}
