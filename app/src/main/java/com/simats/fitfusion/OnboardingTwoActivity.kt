package com.simats.fitfusion

import android.content.Intent
import android.os.Bundle
import android.app.Activity
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.airbnb.lottie.compose.*
import com.simats.fitfusion.ui.theme.FitFusionTheme


class OnboardingTwoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FitFusionTheme {
                OnboardingTwoScreen(
                    onBack = { finish() },
                    onGetStarted = { 
                        val intent = Intent(this, SignupActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }
                        startActivity(intent)
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun OnboardingTwoScreen(onBack: () -> Unit, onGetStarted: () -> Unit) {
    val context = LocalContext.current
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.height(80.dp))

            // Top Illustration (Diet Animation)
            Box(
                modifier = Modifier
                    .size(280.dp) // Adjusted to match the first onboarding screen's animation box
                    .background(
                        color = Color(0xFFF0FAF8), // Light Aqua/Mint
                        shape = RoundedCornerShape(60.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                val composition by rememberLottieComposition(
                    LottieCompositionSpec.RawRes(R.raw.diet)
                )
                LottieAnimation(
                    composition = composition,
                    iterations = LottieConstants.IterateForever,
                    modifier = Modifier.size(220.dp) // Adjusted size for 'diet' animation
                )
            }

            Spacer(modifier = Modifier.height(48.dp)) // Reduced from 64.dp to accommodate larger Box


            // Text Content
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .weight(1f) // Push buttons to bottom
            ) {
                Text(
                    text = "Healthy Habits Made Simple",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF131B2B),
                    textAlign = TextAlign.Center,
                    lineHeight = 38.sp
                )
                
                Spacer(modifier = Modifier.height(20.dp))
                
                Text(
                    text = "Fitness is more than just gym time. We help you track habits and stay guided every step of the way.",
                    fontSize = 18.sp,
                    color = Color(0xFF7A869A),
                    textAlign = TextAlign.Center,
                    lineHeight = 26.sp
                )
            }

            // Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onBack,
                    modifier = Modifier
                        .height(56.dp)
                        .weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE5E9F0) // Soft grey for Back button
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "Back",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF131B2B)
                    )
                }

                Button(
                    onClick = onGetStarted,
                    modifier = Modifier
                        .height(56.dp)
                        .weight(1.5f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF009688) // Turquoise-green from mockup
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "Get Started",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
