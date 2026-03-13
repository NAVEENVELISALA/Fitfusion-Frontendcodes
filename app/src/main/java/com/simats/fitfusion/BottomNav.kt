package com.simats.fitfusion

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CustomBottomNavigation(
    selectedTab: String,
    onTabSelected: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp)
            .shadow(32.dp, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)),
        color = Color.White,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Home has custom styling in the new design (green circle background, white icon)
            BottomNavHomeItem(
                isSelected = selectedTab == "Home",
                onClick = { onTabSelected("Home") }
            )
            BottomNavItem(
                iconRes = R.drawable.ic_dumbbell, 
                label = "WORKOUT",
                isSelected = selectedTab == "Workout",
                onClick = { onTabSelected("Workout") }
            )

            BottomNavItem(
                iconRes = R.drawable.ic_history,
                label = "HISTORY",
                isSelected = selectedTab == "History",
                onClick = { onTabSelected("History") }
            )
            BottomNavItem(
                iconRes = R.drawable.ic_profile, // Or ic_user_profile
                label = "PROFILE",
                isSelected = selectedTab == "Settings", // Routing Profile to Settings tab logically
                onClick = { onTabSelected("Settings") }
            )
        }
    }
}

@Composable
fun BottomNavHomeItem(
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (isSelected) Color(0xFF0D9488) else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_pulse_line),
                contentDescription = "Home",
                tint = if (isSelected) Color.White else Color(0xFFCBD5E1),
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "HOME",
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (isSelected) Color(0xFF0D9488) else Color(0xFF94A3B8)
        )
    }
}

@Composable
fun BottomNavItem(
    iconRes: Int,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = label,
            tint = if (isSelected) Color(0xFF0D9488) else Color(0xFFCBD5E1),
            modifier = Modifier.size(26.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold, // Match home label weight
            color = if (isSelected) Color(0xFF0D9488) else Color(0xFF94A3B8)
        )
    }
}