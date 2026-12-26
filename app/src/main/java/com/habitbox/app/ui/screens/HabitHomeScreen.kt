package com.habitbox.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitbox.app.data.HabitChartType
import com.habitbox.app.data.HabitWithLogs
import com.habitbox.app.ui.HabitViewModel
import com.habitbox.app.ui.HomeViewMode
import com.habitbox.app.ui.components.HabitBarChart
import com.habitbox.app.ui.components.HabitEditorDialog
import com.habitbox.app.ui.components.HabitHeatmapGrid
import com.habitbox.app.ui.components.HabitLineChart
import com.habitbox.app.ui.components.LogHabitValueDialog
import com.habitbox.app.ui.components.StackedStreakChartCard
import com.habitbox.app.ui.theme.AccentPink
import com.habitbox.app.ui.theme.DarkBackground
import java.time.LocalDate

@Composable
fun HabitHomeScreen(
    viewModel: HabitViewModel,
    onOpenDetail: (Long) -> Unit
) {
    val habits by viewModel.habits.collectAsState()
    val viewMode by viewModel.viewMode.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var habitToLog by remember { mutableStateOf<HabitWithLogs?>(null) }

    Scaffold(
        containerColor = DarkBackground,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                shape = CircleShape,
                containerColor = Color.White,
                contentColor = Color.Black,
                modifier = Modifier.size(56.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Habit", modifier = Modifier.size(28.dp))
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Top Bar matching Image 2 ("HabitBox") + View Mode Switcher (Image 1 vs Image 2)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                            append("Habit")
                        }
                        withStyle(SpanStyle(color = AccentPink, fontWeight = FontWeight.Bold)) {
                            append("Box")
                        }
                    },
                    fontSize = 24.sp
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { viewModel.toggleViewMode() }) {
                        Icon(
                            imageVector = if (viewMode == HomeViewMode.CARDS) {
                                Icons.Rounded.Dashboard
                            } else {
                                Icons.Rounded.ViewAgenda
                            },
                            contentDescription = "Switch View",
                            tint = Color.White
                        )
                    }
                }
            }

            if (viewMode == HomeViewMode.CARDS) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 90.dp)
                ) {
                    items(habits, key = { it.habit.id }) { item ->
                        HabitFullCard(
                            habit = item,
                            onCardClick = { onOpenDetail(item.habit.id) },
                            onActionClick = {
                                if (item.chartTypeEnum == HabitChartType.HEATMAP) {
                                    viewModel.toggleBooleanHabit(item)
                                } else {
                                    habitToLog = item
                                }
                            }
                        )
                    }
                }
            } else {
                // Dashboard / Widget-style view inspired by Image 1
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 90.dp)
                ) {
                    item {
                        CompletedTodayCard(habits = habits)
                    }
                    item {
                        val chunked = habits.chunked(2)
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            chunked.forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rowItems.forEach { item ->
                                        CompactQuickHabitCard(
                                            habit = item,
                                            modifier = Modifier.weight(1f),
                                            onCardClick = { onOpenDetail(item.habit.id) },
                                            onQuickLog = {
                                                if (item.chartTypeEnum == HabitChartType.HEATMAP) {
                                                    viewModel.toggleBooleanHabit(item)
                                                } else {
                                                    habitToLog = item
                                                }
                                            }
                                        )
                                    }
                                    if (rowItems.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                    item {
                        StackedStreakChartCard(habits = habits)
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        HabitEditorDialog(
            onDismiss = { showAddDialog = false },
            onSave = { title, subtitle, icon, color, chartType, targetValue, unit ->
                viewModel.addHabit(title, subtitle, icon, color, chartType, targetValue, unit)
                showAddDialog = false
            }
        )
    }

    habitToLog?.let { targetHabit ->
        LogHabitValueDialog(
            habit = targetHabit,
            initialValue = targetHabit.todayValue(),
            onDismiss = { habitToLog = null },
            onSave = { newValue ->
                viewModel.setHabitValue(targetHabit.habit.id, LocalDate.now(), newValue)
                habitToLog = null
            }
        )
    }
}

@Composable
private fun HabitFullCard(
    habit: HabitWithLogs,
    onCardClick: () -> Unit,
    onActionClick: () -> Unit
) {
    val completedToday = habit.isCompletedToday()
    val todayVal = habit.todayValue()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(habit.color)
            .clickable { onCardClick() }
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Icon Badge
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.24f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = habit.icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = habit.habit.title,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            if (habit.chartTypeEnum != HabitChartType.HEATMAP) {
                val progressText = if (habit.chartTypeEnum == HabitChartType.BAR_TARGET) {
                    "$todayVal/${habit.habit.targetValue} ${habit.habit.unit}".trim()
                } else {
                    "$todayVal ${habit.habit.unit}".trim()
                }
                Text(
                    text = progressText,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(end = 10.dp)
                )
            }

            // Right Action Circle
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(
                        if (completedToday) Color.White else Color.Transparent
                    )
                    .border(
                        width = 1.8.dp,
                        color = Color.White,
                        shape = CircleShape
                    )
                    .clickable { onActionClick() },
                contentAlignment = Alignment.Center
            ) {
                when {
                    habit.chartTypeEnum != HabitChartType.HEATMAP -> {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Log value",
                            tint = if (completedToday) habit.color else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    completedToday -> {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Completed",
                            tint = habit.color,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (habit.chartTypeEnum) {
            HabitChartType.HEATMAP -> HabitHeatmapGrid(habit = habit, weeks = 20)
            HabitChartType.BAR_TARGET -> HabitBarChart(habit = habit, daysCount = 14)
            HabitChartType.LINE_TARGET -> HabitLineChart(habit = habit, daysCount = 14)
        }
    }
}

/**
 * Compact 2-column quick card inspired by Image 1.
 */
@Composable
private fun CompactQuickHabitCard(
    habit: HabitWithLogs,
    modifier: Modifier = Modifier,
    onCardClick: () -> Unit,
    onQuickLog: () -> Unit
) {
    val streak = habit.currentStreak()
    val completedToday = habit.isCompletedToday()

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(habit.color)
            .clickable { onCardClick() }
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = habit.icon,
                    contentDescription = null,
                    tint = habit.color,
                    modifier = Modifier.size(20.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (completedToday) Color.White else Color.White.copy(alpha = 0.28f))
                    .clickable { onQuickLog() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (completedToday) Icons.Rounded.Check else Icons.Rounded.Add,
                    contentDescription = "Quick log",
                    tint = if (completedToday) habit.color else Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = streak.toString(),
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(3.dp))
            Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = habit.habit.title,
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * "Completed today" summary card matching Image 1.
 */
@Composable
private fun CompletedTodayCard(habits: List<HabitWithLogs>) {
    val completed = habits.filter { it.isCompletedToday() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF1A1A24))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Completed today",
                color = Color(0xFF4CAF50),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = completed.size.toString(),
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (completed.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                completed.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50))
                            .background(item.color)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = item.color,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = item.habit.title,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = item.currentStreak().toString(),
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        } else {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tap + on any habit below to log today's progress.",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 13.sp
            )
        }
    }
}
