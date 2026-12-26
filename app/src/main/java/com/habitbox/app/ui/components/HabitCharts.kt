package com.habitbox.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitbox.app.data.HabitWithLogs
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * GitHub-style contribution heatmap grid matching Image 1 & 2.
 * Columns = weeks (oldest on left, current week on right), 7 rows = Mon..Sun.
 */
@Composable
fun HabitHeatmapGrid(
    habit: HabitWithLogs,
    modifier: Modifier = Modifier,
    weeks: Int = 20,
    cellSpacing: Dp = 3.dp,
    filledColor: Color = Color.White,
    emptyColor: Color = Color.White.copy(alpha = 0.25f),
    onDayClick: ((LocalDate) -> Unit)? = null
) {
    val today = LocalDate.now()
    val startOfCurrentWeek = today.minusDays(((today.dayOfWeek.value - 1).toLong()))
    val firstDay = startOfCurrentWeek.minusWeeks((weeks - 1).toLong())

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val totalSpacing = cellSpacing * (weeks - 1)
        val cellSize = ((maxWidth - totalSpacing) / weeks).coerceIn(6.dp, 18.dp)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(cellSpacing, Alignment.CenterHorizontally)
        ) {
            for (week in 0 until weeks) {
                Column(verticalArrangement = Arrangement.spacedBy(cellSpacing)) {
                    for (dayOfWeek in 0 until 7) {
                        val date = firstDay.plusWeeks(week.toLong()).plusDays(dayOfWeek.toLong())
                        val isFuture = date.isAfter(today)
                        val completed = !isFuture && habit.isCompletedOn(date.toEpochDay())

                        val bg = when {
                            isFuture -> Color.White.copy(alpha = 0.08f)
                            completed -> filledColor
                            else -> emptyColor
                        }

                        Box(
                            modifier = Modifier
                                .size(cellSize)
                                .clip(RoundedCornerShape(2.5.dp))
                                .background(bg)
                                .then(
                                    if (onDayClick != null && !isFuture) {
                                        Modifier.clickable { onDayClick(date) }
                                    } else {
                                        Modifier
                                    }
                                )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Vertical bar chart for numeric target habits (e.g. Reading 0/20 pages in Image 2).
 */
@Composable
fun HabitBarChart(
    habit: HabitWithLogs,
    modifier: Modifier = Modifier,
    daysCount: Int = 14
) {
    val today = LocalDate.now()
    val target = habit.habit.targetValue.coerceAtLeast(1)
    val days = (daysCount - 1 downTo 0).map { today.minusDays(it.toLong()) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            days.forEach { date ->
                val value = habit.valueForDay(date.toEpochDay())
                val ratio = (value.toFloat() / target.toFloat()).coerceIn(0f, 1f)

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    if (ratio > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height((60.dp * ratio).coerceAtLeast(4.dp))
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.White)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            days.forEach { date ->
                Text(
                    text = date.dayOfMonth.toString(),
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * Smooth line chart with circular nodes (e.g. Drink Water 0 glasses in Image 2).
 */
@Composable
fun HabitLineChart(
    habit: HabitWithLogs,
    modifier: Modifier = Modifier,
    daysCount: Int = 14
) {
    val today = LocalDate.now()
    val target = habit.habit.targetValue.coerceAtLeast(1)
    val days = (daysCount - 1 downTo 0).map { today.minusDays(it.toLong()) }
    val values = days.map { habit.valueForDay(it.toEpochDay()) }
    val maxVal = maxOf(target, values.maxOrNull() ?: target).coerceAtLeast(1)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        ) {
            val stepX = if (values.size > 1) size.width / (values.size - 1) else size.width
            val topPad = 8.dp.toPx()
            val bottomPad = 8.dp.toPx()
            val usableHeight = (size.height - topPad - bottomPad).coerceAtLeast(1f)

            val points = values.mapIndexed { index, v ->
                val x = index * stepX
                val ratio = (v.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                val y = size.height - bottomPad - (ratio * usableHeight)
                Offset(x, y)
            }

            if (points.size >= 2) {
                val linePath = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        lineTo(points[i].x, points[i].y)
                    }
                }
                drawPath(
                    path = linePath,
                    color = Color.White,
                    style = Stroke(
                        width = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }

            points.forEach { pt ->
                drawCircle(
                    color = Color.White,
                    radius = 3.2.dp.toPx(),
                    center = pt
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val labelIndices = listOf(0, days.size / 3, (days.size * 2) / 3, days.lastIndex)
            labelIndices.distinct().forEach { idx ->
                Text(
                    text = days[idx].dayOfMonth.toString(),
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

/**
 * Stacked bar "Streak" chart matching Image 1.
 * Shows each day's completed habits as stacked colored segments.
 */
@Composable
fun StackedStreakChartCard(
    habits: List<HabitWithLogs>,
    modifier: Modifier = Modifier,
    daysCount: Int = 7
) {
    val today = LocalDate.now()
    val days = (daysCount - 1 downTo 0).map { today.minusDays(it.toLong()) }
    val dateFormatter = DateTimeFormatter.ofPattern("MMM d")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF1A1A24))
            .padding(16.dp)
    ) {
        Text(
            text = "Streak",
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            days.forEach { date ->
                val completedHabits = habits.filter { it.isCompletedOn(date.toEpochDay()) }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(78.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.08f)),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    if (habits.isNotEmpty() && completedHabits.isNotEmpty()) {
                        val segmentHeight = (78.dp / habits.size.coerceAtLeast(1))
                        completedHabits.forEach { h ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(segmentHeight)
                                    .padding(vertical = 0.5.dp)
                                    .background(h.color)
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = days.first().format(dateFormatter),
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 11.sp
            )
            Text(
                text = days[days.size / 2].format(dateFormatter),
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 11.sp
            )
            Text(
                text = days.last().format(dateFormatter),
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 11.sp
            )
        }
    }
}
