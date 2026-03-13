package com.simats.fitfusion

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RulerSlider(
    range: IntRange,
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val itemWidth = with(density) { 20.dp.toPx() }

    // Initial scroll position
    LaunchedEffect(Unit) {
        scrollState.scrollTo(((value - range.first) * itemWidth).toInt())
    }

    // Capture changes from scroll
    LaunchedEffect(scrollState.value) {
        val newValue = range.first + (scrollState.value / itemWidth).toInt()
        if (newValue in range && newValue != value) {
            onValueChange(newValue.coerceIn(range))
        }
    }

    BoxWithConstraints(modifier = modifier) {
        val centerOffset = maxWidth / 2

        Row(
            modifier = Modifier
                .fillMaxHeight()
                .horizontalScroll(scrollState),
            verticalAlignment = Alignment.Bottom
        ) {
            // Padding to center the ruler
            Spacer(modifier = Modifier.width(centerOffset))

            range.forEach { i ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(20.dp)
                ) {
                    val isMajor = i % 10 == 0
                    val isSemiMajor = i % 5 == 0 && !isMajor

                    Box(
                        modifier = Modifier
                            .width(if (isMajor) 3.dp else 1.5.dp)
                            .height(if (isMajor) 60.dp else if (isSemiMajor) 40.dp else 30.dp)
                            .background(
                                color = if (isMajor) Color(0xFFCBD5E1) else Color(0xFFE2E8F0),
                                shape = RoundedCornerShape(1.dp)
                            )
                    )

                    if (isMajor) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = i.toString(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(centerOffset))
        }

        // Indicator
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(80.dp)
                .background(Color(0xFF009688), RoundedCornerShape(2.dp))
                .align(Alignment.TopCenter)
        )
    }
}