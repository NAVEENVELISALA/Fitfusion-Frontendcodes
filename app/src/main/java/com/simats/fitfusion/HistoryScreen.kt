package com.simats.fitfusion

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Calendar
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.simats.fitfusion.network.ApiClient
import com.simats.fitfusion.network.WeeklyActivityResponse
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class HistoryItem(
    val title: String,
    val date: String,
    val steps: String,
    val water: String,
    val calories: String,
    val isToday: Boolean = false
)

@Composable
fun HistoryScreen(onBack: () -> Unit, onHistoryItemClick: (HistoryItem) -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    
    var backendHistory by remember { mutableStateOf<List<HistoryItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    val todayDateString = remember {
        SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date())
    }

    LaunchedEffect(Unit) {
        try {
            val response = ApiClient.apiService.getWeeklyProgress(SessionManager.userId)
            if (response.isSuccessful && response.body() != null) {
                val data = response.body()!!
                val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                val displayFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.US)
                val today = LocalDate.now()
                val yesterday = today.minusDays(1)

                val items = data.map { record ->
                    val date = LocalDate.parse(record.date, formatter)
                    val title = when {
                        date.isEqual(today) -> "Today"
                        date.isEqual(yesterday) -> "Yesterday"
                        else -> date.dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }
                    }
                    
                    val waterText = if (record.waterMl >= 1000) 
                        String.format(Locale.US, "%.1fL", record.waterMl / 1000f) 
                    else "${record.waterMl}ml"

                    HistoryItem(
                        title = title,
                        date = date.format(displayFormatter),
                        steps = NumberFormat.getNumberInstance(Locale.US).format(record.steps),
                        water = waterText,
                        calories = record.calories.toString(),
                        isToday = date.isEqual(today)
                    )
                }.sortedByDescending { LocalDate.parse(it.date, DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.US)) }
                
                backendHistory = items
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isLoading = false
        }
    }

    // Live data for Today
    val stepsToday = AppState.stepsToday.intValue
    val waterTodayMl = AppState.waterMl.intValue
    val caloriesToday = AppState.caloriesKcal.intValue
    
    val stepsText = NumberFormat.getNumberInstance(Locale.US).format(stepsToday)
    val waterText = if (waterTodayMl >= 1000) String.format(Locale.US, "%.1fL", waterTodayMl / 1000f) else "${waterTodayMl}ml"
    
    val historyList = if (backendHistory.none { it.isToday }) {
        // If today is not in backend yet, prepend it manually
        val todayItem = HistoryItem("Today", todayDateString, stepsText, waterText, caloriesToday.toString(), true)
        listOf(todayItem) + backendHistory
    } else {
        backendHistory.map { 
            if (it.isToday) it.copy(steps = stepsText, water = waterText, calories = caloriesToday.toString())
            else it
        }
    }.filter { 
        it.title.contains(searchQuery, ignoreCase = true) || it.date.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9FBFC))
            .statusBarsPadding()
            .padding(horizontal = 24.dp)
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
                text = "History",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1D2A38)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, RoundedCornerShape(16.dp)),
            placeholder = { Text("Search by day or date...", color = Color(0xFF94A3B8)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF94A3B8)) },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF009688))
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                historyList.forEach { item ->
                    HistoryCard(
                        title = item.title,
                        date = item.date,
                        steps = item.steps,
                        water = item.water,
                        calories = item.calories,
                        onClick = { onHistoryItemClick(item) }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun HistoryCard(
    title: String,
    date: String,
    steps: String,
    water: String,
    calories: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(24.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        color = Color.White
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1D2A38)
                    )
                    Text(
                        text = date,
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8),
                        fontWeight = FontWeight.Medium
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFE0F2F1) // Light Teal
                ) {
                    Text(
                        text = if (title == "Today") "IN PROGRESS" else "WORKOUT DONE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF009688),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Steps
                HistoryMetricItem(
                    iconRes = R.drawable.ic_steps,
                    value = steps,
                    iconColor = Color(0xFFFB923C)
                )

                // Water
                HistoryMetricItem(
                    iconRes = R.drawable.ic_water,
                    value = water,
                    iconColor = Color(0xFF60A5FA)
                )

                // Calories
                HistoryMetricItem(
                    iconRes = R.drawable.ic_calories,
                    value = calories,
                    iconColor = Color(0xFFF87171)
                )
            }
        }
    }
}

@Composable
fun HistoryMetricItem(
    iconRes: Int,
    value: String,
    iconColor: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF64748B)
        )
    }
}
