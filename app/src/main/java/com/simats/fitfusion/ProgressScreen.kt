package com.simats.fitfusion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun ProgressScreen(
    onBack: () -> Unit,
    stepsData: List<Float>,
    caloriesData: List<Float>,
    waterTotal: Float
) {

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9FBFC))
            .statusBarsPadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp)
    ) {

        Spacer(modifier = Modifier.height(24.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                modifier = Modifier
                    .size(48.dp)
                    .clickable { onBack() }
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = null,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = "Progress",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        WeeklyStepsChart(stepsData)

        Spacer(modifier = Modifier.height(24.dp))

        CaloriesBurnedChart(caloriesData)

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            ProgressStatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.LocalDrink,
                iconColor = Color(0xFF3B82F6),
                title = "${waterTotal} L",
                subtitle = "WATER TOTAL"
            )

            ProgressStatCard(
                modifier = Modifier.weight(1f),
                icon = R.drawable.ic_dumbbell,
                iconColor = Color(0xFF10B981),
                title = "85%",
                subtitle = "COMPLETION",
                isDrawable = true
            )
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun ProgressStatCard(
    modifier: Modifier = Modifier,
    icon: Any,
    iconColor: Color,
    title: String,
    subtitle: String,
    isDrawable: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = Color.White
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(iconColor.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (isDrawable && icon is Int) {
                    Icon(
                        painter = painterResource(id = icon),
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(24.dp)
                    )
                } else if (icon is ImageVector) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF1D2A38)
            )

            Text(
                text = subtitle,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF94A3B8)
            )
        }
    }
}

@Composable
fun WeeklyStepsChart(steps: List<Float>) {

    // Ensure we always have a minimum scale
    val maxStep = ((steps.maxOrNull() ?: 9000f).coerceAtLeast(1000f)) * 1.2f
    val days = listOf("M","T","W","T","F","S","S")
    val animationProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        animationProgress.animateTo(
            1f,
            animationSpec = tween(800, easing = FastOutSlowInEasing)
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White
    ) {
        Column(modifier = Modifier.padding(24.dp)) {

            Text(
                text = "WEEKLY STEPS",
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF94A3B8),
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(30.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                val barWidth = 14.dp.toPx()
                val segmentWidth = size.width / steps.size
                
                // Allow padding at top for numbers and bottom for days
                val bottomPadding = 32.dp.toPx()
                val topPadding = 24.dp.toPx()
                val canvasHeight = size.height - bottomPadding - topPadding

                steps.forEachIndexed { index, step ->
                    val x = index * segmentWidth + segmentWidth / 2

                    // Background bar (indicates max value container)
                    drawRoundRect(
                        color = Color(0xFFF1F5F9), // Light slate gray
                        topLeft = Offset(x - barWidth / 2, topPadding),
                        size = Size(barWidth, canvasHeight),
                        cornerRadius = CornerRadius(12f, 12f)
                    )

                    val barHeight = (step / maxStep) * canvasHeight * animationProgress.value
                    val y = topPadding + canvasHeight - barHeight

                    // Foreground value bar
                    drawRoundRect(
                        color = Color(0xFF10B981), // Emerald green
                        topLeft = Offset(x - barWidth / 2, y),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(12f, 12f)
                    )

                    // Value label text
                    if (step > 0) {
                        drawContext.canvas.nativeCanvas.drawText(
                            step.toInt().toString(),
                            x,
                            y - 12.dp.toPx(),
                            android.graphics.Paint().apply {
                                color = android.graphics.Color.parseColor("#1D2A38")
                                textAlign = android.graphics.Paint.Align.CENTER
                                textSize = 30f
                                isAntiAlias = true
                                typeface = android.graphics.Typeface.DEFAULT_BOLD
                            }
                        )
                    }

                    // X-axis Day label text
                    drawContext.canvas.nativeCanvas.drawText(
                        days[index],
                        x,
                        size.height - 4.dp.toPx(),
                        android.graphics.Paint().apply {
                            color = android.graphics.Color.parseColor("#94A3B8")
                            textAlign = android.graphics.Paint.Align.CENTER
                            textSize = 34f
                            isAntiAlias = true
                            typeface = android.graphics.Typeface.DEFAULT_BOLD
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CaloriesBurnedChart(calories: List<Float>) {

    // Ensure we always have a minimum scale
    val maxCal = ((calories.maxOrNull() ?: 800f).coerceAtLeast(100f)) * 1.2f
    val days = listOf("M","T","W","T","F","S","S")
    val animationProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        animationProgress.animateTo(
            1f,
            animationSpec = tween(1000, easing = FastOutSlowInEasing)
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White
    ) {
        Column(modifier = Modifier.padding(24.dp)) {

            Text(
                text = "CALORIES BURNED",
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF94A3B8),
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(30.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                val bottomPadding = 32.dp.toPx()
                val topPadding = 24.dp.toPx()
                val canvasHeight = size.height - bottomPadding - topPadding

                val paddingX = 16.dp.toPx()
                val availableWidth = size.width - (paddingX * 2)
                val segmentWidth = if (calories.size > 1) availableWidth / (calories.size - 1) else availableWidth

                // Calculate the true position of data points
                val points = calories.mapIndexed { index, cal ->
                    val x = paddingX + (index * segmentWidth)
                    val y = topPadding + canvasHeight - ((cal / maxCal) * canvasHeight * animationProgress.value)
                    Offset(x, y)
                }

                if (points.isNotEmpty()) {
                    // Create path for smooth Bezier curve line
                    val strokePath = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 0 until points.size - 1) {
                            val p1 = points[i]
                            val p2 = points[i + 1]
                            val cx = (p1.x + p2.x) / 2
                            cubicTo(cx, p1.y, cx, p2.y, p2.x, p2.y)
                        }
                    }

                    // Create path for area gradient fill
                    val fillPath = Path().apply {
                        addPath(strokePath)
                        lineTo(points.last().x, size.height - bottomPadding)
                        lineTo(points.first().x, size.height - bottomPadding)
                        close()
                    }

                    // Draw area gradient
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFF43F5E).copy(alpha = 0.25f),
                                Color(0xFFF43F5E).copy(alpha = 0.0f)
                            ),
                            startY = topPadding,
                            endY = size.height - bottomPadding
                        )
                    )

                    // Draw stroke line
                    drawPath(
                        path = strokePath,
                        color = Color(0xFFF43F5E), // Rose red
                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = 4.dp.toPx(),
                            cap = androidx.compose.ui.graphics.StrokeCap.Round,
                            join = androidx.compose.ui.graphics.StrokeJoin.Round
                        )
                    )

                    val textPaint = android.graphics.Paint().apply {
                        color = android.graphics.Color.parseColor("#1D2A38")
                        textAlign = android.graphics.Paint.Align.CENTER
                        textSize = 28f
                        isAntiAlias = true
                        typeface = android.graphics.Typeface.DEFAULT_BOLD
                    }

                    val dayPaint = android.graphics.Paint().apply {
                        color = android.graphics.Color.parseColor("#94A3B8")
                        textAlign = android.graphics.Paint.Align.CENTER
                        textSize = 34f
                        isAntiAlias = true
                        typeface = android.graphics.Typeface.DEFAULT_BOLD
                    }

                    points.forEachIndexed { index, point ->
                        // Draw point circle
                        drawCircle(
                            color = Color.White,
                            radius = 6.dp.toPx(),
                            center = point
                        )
                        drawCircle(
                            color = Color(0xFFF43F5E),
                            radius = 6.dp.toPx(),
                            center = point,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                        )

                        // Draw value above point
                        if (calories[index] > 0) {
                            drawContext.canvas.nativeCanvas.drawText(
                                calories[index].toInt().toString(),
                                point.x,
                                point.y - 14.dp.toPx(),
                                textPaint
                            )
                        }

                        // Draw X-axis day
                        drawContext.canvas.nativeCanvas.drawText(
                            days[index],
                            point.x,
                            size.height - 4.dp.toPx(),
                            dayPaint
                        )
                    }
                }
            }
        }
    }
}
