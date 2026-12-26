package com.habitbox.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitbox.app.data.HabitChartType
import com.habitbox.app.ui.HabitViewModel
import com.habitbox.app.ui.components.HabitBarChart
import com.habitbox.app.ui.components.HabitEditorDialog
import com.habitbox.app.ui.components.HabitHeatmapGrid
import com.habitbox.app.ui.components.HabitLineChart
import com.habitbox.app.ui.components.LogHabitValueDialog
import com.habitbox.app.ui.theme.DarkBackground
import java.time.LocalDate

private enum class DetailRange { WEEK, MONTH }

@Composable
fun HabitDetailScreen(
    habitId: Long,
    viewModel: HabitViewModel,
    onBack: () -> Unit
) {
    val habitState by viewModel.observeHabit(habitId).collectAsState(initial = null)
    val habit = habitState ?: return

    var range by remember { mutableStateOf(DetailRange.MONTH) }
    var showAdjustDialog by remember { mutableStateOf(false) }
    var selectedDateForLog by remember { mutableStateOf<LocalDate?>(null) }

    val cardColor = habit.color
    val darkerCardColor = cardColor.copy(alpha = 0.72f)

    Scaffold(
        containerColor = DarkBackground,
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkBackground)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Button(
                    onClick = { showAdjustDialog = true },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color.Black
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Adjust",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Top Colored Header (Image 2 left phone)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(darkerCardColor)
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = habit.icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = habit.habit.title,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (habit.habit.subtitle.isNotBlank()) {
                        Text(
                            text = habit.habit.subtitle,
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // Heatmap / Chart Container (tap cells to toggle past days!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(darkerCardColor)
                    .padding(14.dp)
            ) {
                when (habit.chartTypeEnum) {
                    HabitChartType.HEATMAP -> HabitHeatmapGrid(
                        habit = habit,
                        weeks = if (range == DetailRange.WEEK) 8 else 18,
                        onDayClick = { date ->
                            viewModel.toggleBooleanHabit(habit, date)
                        }
                    )
                    HabitChartType.BAR_TARGET -> HabitBarChart(
                        habit = habit,
                        daysCount = if (range == DetailRange.WEEK) 7 else 14
                    )
                    HabitChartType.LINE_TARGET -> HabitLineChart(
                        habit = habit,
                        daysCount = if (range == DetailRange.WEEK) 7 else 14
                    )
                }
            }

            // Week | Month Segmented Toggle (Image 2 left phone)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1A1A22))
                    .padding(4.dp)
            ) {
                listOf(DetailRange.WEEK to "Week", DetailRange.MONTH to "Month").forEach { (r, label) ->
                    val selected = range == r
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (selected) darkerCardColor else Color.Transparent)
                            .clickable { range = r }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }

            // 4 Stat Cards matching Image 2 left phone
            val streak = habit.currentStreak()
            val sinceStarted = habit.timeSinceStartedDays()
            val completions = habit.totalCompletions()
            val missed = habit.missedDays()

            DetailStatCard(
                label = "Current Streak",
                value = "$streak ${if (streak == 1) "day" else "days"}",
                icon = Icons.Rounded.LocalFireDepartment,
                containerColor = darkerCardColor,
                accentColor = cardColor
            )
            DetailStatCard(
                label = "Time Since Started",
                value = "$sinceStarted ${if (sinceStarted == 1) "day" else "days"}",
                icon = Icons.Rounded.Schedule,
                containerColor = darkerCardColor,
                accentColor = cardColor
            )
            DetailStatCard(
                label = "Completions",
                value = "$completions ${if (completions == 1) "time" else "times"}",
                icon = Icons.Rounded.CheckCircle,
                containerColor = darkerCardColor,
                accentColor = cardColor
            )
            DetailStatCard(
                label = "Missed Days",
                value = "$missed ${if (missed == 1) "day" else "days"}",
                icon = Icons.Rounded.CalendarMonth,
                containerColor = darkerCardColor,
                accentColor = cardColor
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showAdjustDialog) {
        HabitEditorDialog(
            existingHabit = habit.habit,
            onDismiss = { showAdjustDialog = false },
            onSave = { title, subtitle, icon, color, chartType, targetValue, unit ->
                viewModel.updateHabit(
                    habit.habit.copy(
                        title = title.trim(),
                        subtitle = subtitle.trim(),
                        iconKey = icon.key,
                        colorHex = color.hex,
                        chartType = chartType.name,
                        targetValue = if (chartType == HabitChartType.HEATMAP) 1 else targetValue,
                        unit = if (chartType == HabitChartType.HEATMAP) "" else unit.trim()
                    )
                )
                showAdjustDialog = false
            },
            onDelete = {
                viewModel.deleteHabit(habit.habit)
                showAdjustDialog = false
                onBack()
            }
        )
    }

    selectedDateForLog?.let { date ->
        LogHabitValueDialog(
            habit = habit,
            initialValue = habit.valueForDay(date.toEpochDay()),
            onDismiss = { selectedDateForLog = null },
            onSave = { newValue ->
                viewModel.setHabitValue(habit.habit.id, date, newValue)
                selectedDateForLog = null
            }
        )
    }
}

@Composable
private fun DetailStatCard(
    label: String,
    value: String,
    icon: ImageVector,
    containerColor: Color,
    accentColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(containerColor)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = value,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
