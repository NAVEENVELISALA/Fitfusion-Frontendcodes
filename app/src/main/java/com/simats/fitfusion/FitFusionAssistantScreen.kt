package com.simats.fitfusion

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FitFusionAssistantScreen(
    onBack: () -> Unit
) {
    val faqItems = listOf(
        FaqData(
            "Beginner workouts",
            "Functional movements like squats, lunges, and push-ups are best for those just starting out. They build a solid foundation using your own body weight. We recommend starting with 2 sets of 10-12 reps per exercise to build strength safely. Always prioritize maintaining proper form, take sufficient rests between sets, and gradually increase the difficulty over time to see optimal and consistent results without overexertion."
        ),
        FaqData(
            "Workout frequency",
            "For general fitness, aim for 3 to 5 days of moderate exercise per week. Consistency is more important than extreme intensity. Even a 30-minute brisk walk or a short home workout makes a huge difference over time. Remember to listen to your body and rest when needed. Regular movement not only boosts physical health but significantly enhances mental clarity, reduces daily stress levels, and greatly improves overall sleep quality."
        ),
        FaqData(
            "Daily water intake",
            "A general rule is to drink at least 8 glasses (about 2 liters) of water a day, but individual needs vary based on activity level and climate. Staying hydrated supports metabolism, keeps joints lubricated, and aids in muscle recovery. Drink water before, during, and after workouts. Staying consistently hydrated also promotes clearer skin, helps regulate body temperature effectively, and maintains optimal energy levels throughout your demanding day."
        ),
        FaqData(
            "Staying consistent",
            "Consistency beats intensity. To stay on track, schedule your workouts like important appointments. Find physical activities you genuinely enjoy rather than forcing yourself into regimens you dread. Track your progress to stay motivated, and focus on how exercise makes you feel. Building minor habits, like setting out your workout clothes the night before, can significantly lower the friction and help you stick to your long-term goals."
        ),
        FaqData(
            "Rest day importance",
            "Rest days are crucial for muscle recovery and preventing burnout or injury. When you exercise, you create micro-tears in your muscles; rest allows them to rebuild stronger. Active recovery like stretching or yoga on rest days can maintain mobility without overtaxing your system. Incorporating proper rest periods ensures you return to your next workout feeling fully energized, highly motivated, and physically prepared to perform safely."
        ),
        FaqData(
            "Pre-workout meals",
            "Fuel your body 1 to 3 hours before exercising with a mix of complex carbohydrates and moderate protein. Good options include oatmeal with berries, a banana with peanut butter, or yogurt. Avoid heavy, high-fat meals right before a workout as they can cause discomfort. Proper nutritional timing ensures your muscles have the readily available energy they need to push harder, sustain prolonged effort, and ultimately maximize your workout."
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier
                    .size(44.dp)
                    .shadow(2.dp, RoundedCornerShape(12.dp))
                    .clickable { onBack() },
                shape = RoundedCornerShape(12.dp),
                color = Color.White
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowLeft,
                        contentDescription = "Back",
                        tint = Color(0xFF1D2A38),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(20.dp))

            Text(
                text = "FAQ & Help",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1D2A38)
            )
        }

        // FAQ List
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            faqItems.forEach { item ->
                FaqExpandableItem(item)
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

data class FaqData(val question: String, val answer: String)

@Composable
fun FaqExpandableItem(item: FaqData) {
    var isExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(if (isExpanded) 4.dp else 1.dp, RoundedCornerShape(20.dp))
            .clickable { isExpanded = !isExpanded },
        shape = RoundedCornerShape(20.dp),
        color = Color.White
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = item.question,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isExpanded) Color(0xFF009688) else Color(0xFF1D2A38),
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = if (isExpanded) Color(0xFF009688) else Color(0xFF64748B)
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = Color(0xFFF1F5F9))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = item.answer,
                        fontSize = 15.sp,
                        color = Color(0xFF64748B),
                        lineHeight = 24.sp
                    )
                }
            }
        }
    }
}
