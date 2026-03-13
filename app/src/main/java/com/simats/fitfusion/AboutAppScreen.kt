package com.simats.fitfusion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign

@Composable
fun AboutAppScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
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
                    .size(44.dp)
                    .shadow(2.dp, RoundedCornerShape(12.dp))
                    .background(Color.White, RoundedCornerShape(12.dp))
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow_back),
                    contentDescription = "Back",
                    tint = Color(0xFF111827)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "About FitFusion",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111827)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // App Introduction
        Text(
            text = "Welcome to FitFusion, your advanced AI-powered health and fitness companion designed to help you achieve your wellness goals with precision and ease.",
            fontSize = 16.sp,
            color = Color(0xFF475569),
            lineHeight = 24.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Personal Goal Tracking Paragraph
        Text(
            text = "Tracking your daily activity is at the core of FitFusion. Our application provides real-time monitoring of your step counts and estimated calories burned, helping you stay motivated throughout the day. With integrated water tracking, you can easily log your daily intake and ensure you're staying properly hydrated based on your personalized fitness needs.",
            fontSize = 16.sp,
            color = Color(0xFF475569),
            lineHeight = 24.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Body Composition & Nutrition Paragraph
        Text(
            text = "To provide a holistic view of your health, FitFusion includes a built-in BMI calculator that helps you understand your body composition. Complemented by our comprehensive nutrition guide, you'll have access to healthy meal suggestions and dietary insights tailored to support your fitness journey and overall wellbeing.",
            fontSize = 16.sp,
            color = Color(0xFF475569),
            lineHeight = 24.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Progress Visualization Paragraph
        Text(
            text = "Consistency is key to success. Our progress tracking features allow you to visualize your weekly trends for steps, calories, and water consumption. By seeing your achievements over time, you can better understand your habits and make informed decisions to improve your daily routine.",
            fontSize = 16.sp,
            color = Color(0xFF475569),
            lineHeight = 24.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        // AI Features Paragraph
        Text(
            text = "What sets FitFusion apart is our cutting-edge AI technology. For beginners, we offer a dedicated 'Form Check' feature using live camera analysis to provide real-time guidance on posture and technique. Additionally, you can upload videos of your workouts for deep analysis, where our system automatically counts your repetitions and provides detailed corrections to ensure you're exercising safely and effectively.",
            fontSize = 16.sp,
            color = Color(0xFF475569),
            lineHeight = 24.sp
        )

        Spacer(modifier = Modifier.height(40.dp))

        // Version Info
        Text(
            text = "Version 1.0.0",
            fontSize = 14.sp,
            color = Color(0xFF94A3B8),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}
