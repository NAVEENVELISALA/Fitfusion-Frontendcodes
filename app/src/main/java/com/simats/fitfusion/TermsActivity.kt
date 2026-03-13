package com.simats.fitfusion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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

class TermsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FitFusionTheme {
                TermsScreen(onBack = { finish() })
            }
        }
    }
}

@Composable
fun TermsScreen(onBack: () -> Unit) {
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

            // Back Button and Title Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.White, CircleShape)
                        .padding(4.dp)
                        .shadow(elevation = 2.dp, shape = CircleShape)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_back),
                        contentDescription = "Back",
                        tint = Color(0xFF1D2A38)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = "Terms & Privacy",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1D2A38)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Scrollable Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                TermsSection(
                    title = "1. Terms of Use",
                    content = "FitFusion is designed for general wellness and fitness purposes. By using this app, you agree to follow the guidelines provided and understand that fitness activities carry inherent risks."
                )

                TermsSection(
                    title = "2. Privacy Policy",
                    content = "We value your privacy. Your physical metrics (height, weight) and workout data are stored locally on your device for personal tracking. On-device camera processing for posture check ensures no camera feed leaves your device."
                )

                TermsSection(
                    title = "3. Health Disclaimer",
                    content = "Always consult with a healthcare professional before starting any new exercise program. The AI assistant provides general guidance only and is not a substitute for medical advice.\n\nLorem ipsum dolor sit amet, consectetur adipiscing elit. Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat."
                )
                
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun TermsSection(title: String, content: String) {
    Column(modifier = Modifier.padding(bottom = 24.dp)) {
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1D2A38),
            modifier = Modifier.padding(bottom = 12.dp)
        )
        Text(
            text = content,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            color = Color(0xFF42526E),
            textAlign = TextAlign.Justify
        )
    }
}
