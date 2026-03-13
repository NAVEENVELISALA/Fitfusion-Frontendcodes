package com.simats.fitfusion

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.fitfusion.R
import kotlin.math.pow
import kotlin.math.roundToInt

@Composable
fun BmiCalculatorScreen(onBack: () -> Unit) {
    var heightCm by remember { mutableStateOf(170f) }
    var weightKg by remember { mutableStateOf(70f) }
    var showResults by remember { mutableStateOf(false) }

    // Calculated BMI state
    val bmiValue = if (heightCm > 0) {
        weightKg / (heightCm / 100).pow(2)
    } else 0f

    val bmiCategory = when {
        bmiValue < 18.5 -> "UNDERWEIGHT"
        bmiValue in 18.5..24.9 -> "NORMAL WEIGHT"
        bmiValue in 25.0..29.9 -> "OVERWEIGHT"
        else -> "OBESE"
    }

    val categoryColor = when (bmiCategory) {
        "UNDERWEIGHT" -> Color(0xFF3B82F6) // Blue
        "NORMAL WEIGHT" -> Color(0xFF10B981) // Teal
        "OVERWEIGHT" -> Color(0xFFF97316) // Orange
        else -> Color(0xFFE11D48) // Red
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Surface(
                onClick = onBack,
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                modifier = Modifier
                    .size(44.dp)
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("←", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                }
            }
            Spacer(modifier = Modifier.width(20.dp))
            Text(
                text = "BMI Calculator",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF0F172A)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Body Mass Index Calculator",
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF0F172A)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "BMI is a measurement of a person's leanness or corpulence based on their height and weight, and is intended to quantify tissue mass.",
                fontSize = 14.sp,
                color = Color(0xFF64748B),
                lineHeight = 22.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Inputs Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFFF8FAFC),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    // Height Section
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "HEIGHT (CM)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF94A3B8),
                            letterSpacing = 1.sp
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = heightCm.roundToInt().toString(),
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "cm",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF64748B),
                                modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Custom Slider using Compose Slider but styled subtly
                    Slider(
                        value = heightCm,
                        onValueChange = { 
                            heightCm = it
                            showResults = false // hide results if dragging starts again
                        },
                        valueRange = 100f..250f,
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFF1E293B),
                            activeTrackColor = Color(0xFFCBD5E1),
                            inactiveTrackColor = Color(0xFFE2E8F0)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // Weight Section
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "WEIGHT (KG)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF94A3B8),
                            letterSpacing = 1.sp
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = weightKg.roundToInt().toString(),
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "kg",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF64748B),
                                modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Slider(
                        value = weightKg,
                        onValueChange = { 
                            weightKg = it
                            showResults = false 
                        },
                        valueRange = 30f..150f,
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFF1E293B),
                            activeTrackColor = Color(0xFFCBD5E1),
                            inactiveTrackColor = Color(0xFFE2E8F0)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Reset Button
                Button(
                    onClick = {
                        heightCm = 170f
                        weightKg = 70f
                        showResults = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F5F9)),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        "RESET",
                        color = Color(0xFF334155),
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.5.sp,
                        fontSize = 14.sp
                    )
                }

                // Calculate Button
                Button(
                    onClick = { showResults = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF009688)), // Teal from image
                    modifier = Modifier
                        .weight(1.5f)
                        .height(56.dp)
                        .shadow(8.dp, RoundedCornerShape(16.dp), spotColor = Color(0xFF009688)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        "CALCULATE BMI",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Only show below when calculate is pressed
            if (showResults) {
                // Calculated BMI Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF0F172A), // Very dark navy
                    shadowElevation = 12.dp
                ) {
                    Box {
                        // Background decorative lines (mocked)
                        Text(
                            "W",
                            fontSize = 200.sp,
                            color = Color.White.copy(alpha = 0.03f),
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.offset(x = (-30).dp, y = (-20).dp)
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "CALCULATED BMI",
                                color = Color(0xFF94A3B8),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.5.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = String.format("%.1f", bmiValue),
                                color = Color.White,
                                fontSize = 72.sp,
                                fontWeight = FontWeight.Black
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White
                            ) {
                                Text(
                                    text = bmiCategory,
                                    color = categoryColor, // Dynamic color
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // BMI Reference Scale Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFFF8FAFC),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "↗", // Simple arrow substitution
                                color = Color(0xFF009688),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "BMI REFERENCE SCALE",
                                color = Color(0xFF0F172A),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Colored segmented bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        ) {
                            Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color(0xFF3B82F6)))
                            Spacer(modifier = Modifier.width(4.dp))
                            Box(modifier = Modifier.weight(1.5f).fillMaxHeight().background(Color(0xFF10B981)))
                            Spacer(modifier = Modifier.width(4.dp))
                            Box(modifier = Modifier.weight(1.5f).fillMaxHeight().background(Color(0xFFF97316)))
                            Spacer(modifier = Modifier.width(4.dp))
                            Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color(0xFFE11D48)))
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Legend
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            LegendRow(Color(0xFF3B82F6), "UNDERWEIGHT", "< 18.5")
                            LegendRow(Color(0xFF10B981), "NORMAL", "18.5 - 24.9")
                            LegendRow(Color(0xFFF97316), "OVERWEIGHT", "25 - 29.9")
                            LegendRow(Color(0xFFE11D48), "OBESE", "> 30")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(60.dp)) // Nav clearance
            }
        }
    }
}

@Composable
private fun LegendRow(color: Color, label: String, range: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(color, CircleShape)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF475569),
                letterSpacing = 1.sp
            )
        }
        Text(
            text = range,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF94A3B8)
        )
    }
}
