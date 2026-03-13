package com.simats.fitfusion

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@Composable
fun HistoryDetailScreen(historyItem: HistoryItem?, onBack: () -> Unit) {
    
    val dateText = historyItem?.date ?: "Unknown Date"
    val stepsText = historyItem?.steps ?: "0"
    val waterText = historyItem?.water ?: "0"
    val caloriesText = historyItem?.calories ?: "0"

    // Parse step count
    val stepsInt = try {
        stepsText.replace(",", "").toInt()
    } catch (e: Exception) {
        0
    }

    // Parse water 
    val waterFloat = try {
        if (waterText.contains("L")) {
            waterText.replace("L", "").trim().toFloat() * 1000
        } else {
            waterText.replace("ml", "").trim().toFloat()
        }
    } catch (e: Exception) {
        0f
    }

    val reached10kSteps = stepsInt >= 10000
    val waterMaster = waterFloat >= 2500f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9FBFC))
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .clickable { onBack() }
                    .shadow(2.dp, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                color = Color.White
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
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = dateText,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1D2A38)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Metrics Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Steps Card
            DetailMetricCard(
                value = stepsText,
                unit = "STEPS",
                iconRes = R.drawable.ic_steps,
                iconColor = Color(0xFFFB923C),
                backgroundColor = Color(0xFFFFF7ED), // Light Orange
                modifier = Modifier.weight(1f)
            )

            // Water Card
            DetailMetricCard(
                value = waterText,
                unit = "WATER",
                iconRes = R.drawable.ic_water,
                iconColor = Color(0xFF3B82F6),
                backgroundColor = Color(0xFFEFF6FF), // Light Blue
                modifier = Modifier.weight(1f)
            )

            // Calories Card
            DetailMetricCard(
                value = caloriesText,
                unit = "KCAL",
                iconRes = R.drawable.ic_calories,
                iconColor = Color(0xFFFF1744),
                backgroundColor = Color(0xFFFFF1F2), // Light Pink
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Badges Section Header
        if (reached10kSteps || waterMaster) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Badges Earned",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1D2A38)
                )
                Text(
                    text = "View All",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF009688),
                    modifier = Modifier.clickable { 
                        // It can trigger a global nav if needed, but visually it connects.
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (reached10kSteps) {
                BadgeItemCard(
                    title = "10,000 Steps Day",
                    description = "Reached 10k steps in one day.",
                    icon = Icons.AutoMirrored.Outlined.DirectionsWalk,
                    iconColor = Color(0xFFF97316),
                    iconBgColor = Color(0xFFFFF7ED)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
            if (waterMaster) {
                BadgeItemCard(
                    title = "Water Master",
                    description = "Reached daily water goal.",
                    icon = Icons.Outlined.LocalDrink,
                    iconColor = Color(0xFF4F46E5),
                    iconBgColor = Color(0xFFEEF2FF)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        } else {
             Text(
                 text = "Keep going to earn badges for this day!",
                 fontSize = 15.sp,
                 fontWeight = FontWeight.Medium,
                 color = Color(0xFF94A3B8),
                 modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 16.dp)
             )
        }
    }
}

@Composable
fun BadgeItemCard(
    title: String,
    description: String,
    icon: ImageVector,
    iconColor: Color,
    iconBgColor: Color
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFFF8FAFC)
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(64.dp),
                shape = CircleShape,
                color = iconBgColor,
                border = androidx.compose.foundation.BorderStroke(2.dp, iconColor.copy(alpha=0.5f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = "Badge",
                        tint = iconColor,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1D2A38)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    fontSize = 14.sp,
                    color = Color(0xFF64748B)
                )
            }
        }
    }
}

@Composable
fun DetailMetricCard(
    value: String,
    unit: String,
    iconRes: Int,
    iconColor: Color,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = backgroundColor
    ) {
        Column(
            modifier = Modifier.padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = unit,
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = iconColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = unit,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = iconColor.copy(alpha = 0.6f),
                letterSpacing = 1.sp
            )
        }
    }
}