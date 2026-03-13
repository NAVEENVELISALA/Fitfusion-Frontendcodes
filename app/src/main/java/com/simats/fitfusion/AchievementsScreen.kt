package com.simats.fitfusion

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.fitfusion.AppState
import com.simats.fitfusion.R

@Composable
fun AchievementsScreen(onBack: () -> Unit) {
    val scrollState = rememberScrollState()

    // Real-Time Evaluation
    val completedFirstWorkout = AppState.totalWorkouts.intValue > 0
    val reached10kSteps = AppState.stepsToday.intValue >= 10000
    val reached7DayStreak = AppState.highestStreak.intValue >= 7
    val waterMaster = AppState.waterMl.intValue >= 2500
    val consistencyChampion = AppState.highestStreak.intValue >= 14

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                modifier = Modifier
                    .size(48.dp)
                    .clickable { onBack() },
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF1F5F9))
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Back",
                    tint = Color(0xFF1E293B),
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Achievements",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF1E293B)
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = "YOUR MILESTONES",
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF94A3B8),
            letterSpacing = 1.5.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Dynamic Cards List
        MilestoneCard(
            title = "FIRST WORKOUT",
            unlockedSubtitle = "Completed your first\nworkout session.",
            lockedSubtitle = "Complete your first\nworkout session to unlock.",
            isStrictlyUnlocked = completedFirstWorkout, 
            iconDrawable = R.drawable.ic_dumbbell,
            iconBgColor = Color(0xFFECFDF5),
            iconColor = Color(0xFF10B981)
        )

        Spacer(modifier = Modifier.height(16.dp))

        MilestoneCard(
            title = "10,000 STEPS DAY",
            unlockedSubtitle = "Reached 10k steps in one day.",
            lockedSubtitle = "Reach 10k steps in one day to unlock.",
            isStrictlyUnlocked = reached10kSteps,
            icon = Icons.AutoMirrored.Outlined.DirectionsWalk,
            iconBgColor = Color(0xFFFFF7ED),
            iconColor = Color(0xFFF97316)
        )

        Spacer(modifier = Modifier.height(16.dp))

        MilestoneCard(
            title = "7-DAY WORKOUT STREAK",
            unlockedSubtitle = "Worked out seven\ndays consecutively.",
            lockedSubtitle = "Work out seven\ndays consecutively to unlock.",
            isStrictlyUnlocked = reached7DayStreak,
            icon = Icons.Outlined.FlashOn,
            iconBgColor = Color(0xFFEFF6FF),
            iconColor = Color(0xFF3B82F6)
        )

        Spacer(modifier = Modifier.height(16.dp))

        MilestoneCard(
            title = "WATER MASTER",
            unlockedSubtitle = "Reached water goal\nmultiple times.",
            lockedSubtitle = "Reach water goal\nmultiple times to unlock.",
            isStrictlyUnlocked = waterMaster,
            icon = Icons.Outlined.LocalDrink,
            iconBgColor = Color(0xFFEEF2FF),
            iconColor = Color(0xFF4F46E5)
        )

        Spacer(modifier = Modifier.height(16.dp))

        MilestoneCard(
            title = "CONSISTENCY CHAMPION",
            unlockedSubtitle = "Maintained activity\nover several weeks.",
            lockedSubtitle = "Maintain activity\nover several weeks to unlock.",
            isStrictlyUnlocked = consistencyChampion,
            icon = Icons.Outlined.FavoriteBorder,
            iconBgColor = Color(0xFFFDF2F8),
            iconColor = Color(0xFFE11D48)
        )

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun MilestoneCard(
    title: String,
    unlockedSubtitle: String,
    lockedSubtitle: String,
    isStrictlyUnlocked: Boolean,
    icon: ImageVector? = null,
    iconDrawable: Int? = null,
    iconBgColor: Color = Color.Transparent,
    iconColor: Color = Color.Black
) {
    Surface(
        modifier = Modifier.fillMaxWidth().height(112.dp),
        shape = RoundedCornerShape(20.dp),
        color = if (isStrictlyUnlocked) Color.White else Color(0xFFF8FAFC),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (isStrictlyUnlocked) Color(0xFFF1F5F9) else Color(0xFFF8FAFC)),
        shadowElevation = if (isStrictlyUnlocked) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon Block
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isStrictlyUnlocked) iconBgColor else Color(0xFFF1F5F9),
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isStrictlyUnlocked) {
                        if (iconDrawable != null) {
                            Icon(
                                painter = androidx.compose.ui.res.painterResource(id = iconDrawable),
                                contentDescription = null,
                                tint = iconColor,
                                modifier = Modifier.size(24.dp)
                            )
                        } else if (icon != null) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = iconColor,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    } else {
                        // Greyscale placeholder icon for locked states
                        if (iconDrawable != null) {
                            Icon(
                                painter = androidx.compose.ui.res.painterResource(id = iconDrawable),
                                contentDescription = null,
                                tint = Color(0xFFCBD5E1),
                                modifier = Modifier.size(24.dp)
                            )
                        } else if (icon != null) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = Color(0xFFCBD5E1),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Text Segment
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = if (isStrictlyUnlocked) Color(0xFF1E293B) else Color(0xFF94A3B8), // Dimmer grey when locked
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isStrictlyUnlocked) unlockedSubtitle else lockedSubtitle,
                    fontSize = 12.sp,
                    color = if (isStrictlyUnlocked) Color(0xFF64748B) else Color(0xFF94A3B8), // Dimmer grey when locked
                    lineHeight = 18.sp
                )
            }
            
            // Padlock Icon (Shown only if Locked)
            if (!isStrictlyUnlocked) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = "Locked",
                    tint = Color(0xFFCBD5E1),
                    modifier = Modifier.size(20.dp).padding(start = 8.dp)
                )
            }
        }
    }
}
