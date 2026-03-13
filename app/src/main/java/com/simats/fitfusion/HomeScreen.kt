package com.simats.fitfusion

import androidx.compose.runtime.LaunchedEffect
import com.simats.fitfusion.network.ApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.LocalMall
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.fitfusion.R
import com.simats.fitfusion.AppState
import com.simats.fitfusion.SessionManager

@Composable
fun HomeScreen(
    onWaterClick: () -> Unit,
    onWorkoutClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAiClick: () -> Unit,
    onBmiClick: () -> Unit,
    onNutritionClick: () -> Unit,
    onProgressClick: () -> Unit,
    onAchievementsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Hello, ${AppState.userName.value}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold, // Enhanced weight
                        color = Color(0xFF111827) // Darker contrast
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = Color(0xFFF0FDF4),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_pulse_line),
                                contentDescription = "Pulse",
                                tint = Color(0xFF0D9488),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Stay consistent with your fitness\njourney today.",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF64748B),
                    lineHeight = 22.sp
                )
            }
            Surface(
                modifier = Modifier
                    .size(52.dp)
                    .clickable { onSettingsClick() },
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF009688)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "U",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = "DAILY ACTIVITY",
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF94A3B8),
            letterSpacing = 1.5.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Steps Card (Full Width) - Made colors brighter and added shadow
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFFFFF3E0), // Brighter Orange base
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    modifier = Modifier.size(56.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFCC80))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_steps),
                            contentDescription = "Steps",
                            tint = Color(0xFFFF9800), // More vibrant
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Steps Today",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "${AppState.stepsToday.intValue}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE65100)
                            )
                            Text(
                                text = " / 10k",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFFFB74D),
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = (AppState.stepsToday.intValue / 10000f).coerceIn(0f, 1f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(16.dp) // Even thicker!
                            .clip(RoundedCornerShape(8.dp)),
                        color = Color(0xFFFF9800),
                        trackColor = Color(0xFFFFE0B2).copy(alpha = 0.5f),
                        strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Water and Calories Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Water Card
            Surface(
                onClick = { onWaterClick() },
                modifier = Modifier
                    .weight(1f)
                    .height(160.dp),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFFE1F5FE),
                shadowElevation = 4.dp
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Box(
                        modifier = Modifier.size(56.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            progress = (AppState.waterMl.intValue / 3000f).coerceIn(0f, 1f),
                            modifier = Modifier.fillMaxSize(),
                            color = Color(0xFF2196F3),
                            strokeWidth = 4.dp,
                            trackColor = Color(0xFFB3E5FC).copy(alpha = 0.3f),
                            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                        )
                        Icon(
                            painter = painterResource(id = R.drawable.ic_water),
                            contentDescription = "Water",
                            tint = Color(0xFF2196F3),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "WATER",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF64B5F6),
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${String.format("%.1f", AppState.waterMl.intValue / 1000f)}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0D47A1)
                        )
                        Text(
                            text = " / 3.0L",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF42A5F5),
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                }
            }

            // Calories Card
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(160.dp),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFFFFEBEE),
                shadowElevation = 4.dp
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Box(
                        modifier = Modifier.size(56.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            progress = (AppState.caloriesKcal.intValue / 500f).coerceIn(0f, 1f),
                            modifier = Modifier.fillMaxSize(),
                            color = Color(0xFFE91E63),
                            strokeWidth = 4.dp,
                            trackColor = Color(0xFFFFCDD2).copy(alpha = 0.3f),
                            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                        )
                        Icon(
                            painter = painterResource(id = R.drawable.ic_calories),
                            contentDescription = "Calories",
                            tint = Color(0xFFE91E63),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "CALORIES",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFF06292),
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${AppState.caloriesKcal.intValue}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF880E4F)
                        )
                        Text(
                            text = " / 500",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFEC407A),
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Workout Banner
        Surface(
            modifier = Modifier
                .fillMaxWidth(), // Removed fixed height so it scales perfectly bounds
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF00796B), // Brighter background base
            shadowElevation = 6.dp
        ) {
            Box {
                // Large Dumbbell Background correctly scaled
                Icon(
                    painter = painterResource(id = R.drawable.ic_dumbbell),
                    contentDescription = "Background",
                    tint = Color.White.copy(alpha = 0.15f),
                    modifier = Modifier
                        .matchParentSize() // Matched parent size natively
                        .offset(x = 60.dp, y = 20.dp)
                        .scale(1.8f) // Make it fill the background nicely
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth() // Dynamic height wrap
                        .padding(top = 28.dp, bottom = 28.dp, start = 24.dp, end = 24.dp), // Excellent padding
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = "ACTIVE SESSION",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            letterSpacing = 1.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Start Today's\nWorkout",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        lineHeight = 32.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Begin your daily exercise routine.",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.95f)
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    // The exact start workout button from the image
                    Button(
                        onClick = { onWorkoutClick() },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        modifier = Modifier
                            .wrapContentWidth()
                            .height(44.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        Text(
                            text = "Start Workout",
                            color = Color(0xFF0D9488),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Start",
                            tint = Color(0xFF0D9488),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = "EXPLORE OPTIONS",
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF94A3B8),
            letterSpacing = 1.5.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Explore Options Horizontal Scroll
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ExploreOptionCard(
                onClick = { onBmiClick() },
                icon = Icons.Outlined.Calculate,
                iconColor = Color(0xFFF59E0B),
                iconBgColor = Color(0xFFFFF7ED),
                title = "BMI\nCalculator",
                subtitle = "Calculate your\nbody mass index."
            )
            ExploreOptionCard(
                onClick = { onNutritionClick() },
                icon = Icons.Outlined.LocalMall,
                iconColor = Color(0xFF10B981),
                iconBgColor = Color(0xFFECFDF5),
                title = "Nutrition\nGuide",
                subtitle = "Explore\nnutritional"
            )
            ExploreOptionCard(
                onClick = { onProgressClick() },
                icon = Icons.Outlined.ShowChart,
                iconColor = Color(0xFF3B82F6),
                iconBgColor = Color(0xFFEFF6FF),
                title = "Progress\nAnalytics",
                subtitle = "view activity\ncharts"
            )
            ExploreOptionCard(
                onClick = { onAchievementsClick() },
                icon = Icons.Outlined.EmojiEvents,
                iconColor = Color(0xFF8B5CF6),
                iconBgColor = Color(0xFFF5F3FF),
                title = "Achievements\n",
                subtitle = "view your\nmilestones"
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Health Tip Card (Simple layout)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFFFFFBEB),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFDE68A))
        ) {
            Row(
                modifier = Modifier.padding(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    modifier = Modifier.size(56.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFDE68A))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.FavoriteBorder,
                            contentDescription = "Health Tip",
                            tint = Color(0xFFF43F5E),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(20.dp))
                Column {
                    Text(
                        text = "HEALTH TIP",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold, // Enhanced weight
                        color = Color(0xFFE65100),
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "\"Drinking enough water helps improve metabolism and energy levels.\"",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1E293B),
                        lineHeight = 22.sp,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                }
            }
        }
    }
}

@Composable
fun ExploreOptionCard(
    icon: ImageVector,
    iconColor: Color,
    iconBgColor: Color,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .width(160.dp) // Wider so text fits
            .height(220.dp), // Increased height so subtext is fully visible
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        shadowElevation = 4.dp // Add shadow to stand out from background
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = iconBgColor,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Black, // Super bold
                color = Color(0xFF0F172A),
                lineHeight = 22.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = subtitle,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold, // Thicker for visibility
                color = Color(0xFF475569), // Darker gray contrast
                lineHeight = 18.sp
            )
        }
    }
}
