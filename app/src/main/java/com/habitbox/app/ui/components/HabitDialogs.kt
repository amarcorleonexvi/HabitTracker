package com.habitbox.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitbox.app.data.HabitChartType
import com.habitbox.app.data.HabitColor
import com.habitbox.app.data.HabitEntity
import com.habitbox.app.data.HabitIcon
import com.habitbox.app.data.HabitWithLogs
import com.habitbox.app.ui.theme.DarkSurface

@Composable
fun LogHabitValueDialog(
    habit: HabitWithLogs,
    initialValue: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    var value by remember { mutableIntStateOf(initialValue) }
    val unitLabel = habit.habit.unit.ifBlank { "times" }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        title = {
            Text(
                text = habit.habit.title,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "$value / ${habit.habit.targetValue} $unitLabel",
                    color = habit.color,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    IconButton(
                        onClick = { value = (value - 1).coerceAtLeast(0) },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease", tint = Color.White)
                    }
                    IconButton(
                        onClick = { value += 1 },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(habit.color)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = Color.White)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1, 5, habit.habit.targetValue).distinct().forEach { step ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                value = if (step == habit.habit.targetValue) step else value + step
                            },
                            label = {
                                Text(
                                    if (step == habit.habit.targetValue) "Goal ($step)" else "+$step"
                                )
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(value) },
                colors = ButtonDefaults.buttonColors(containerColor = habit.color)
            ) {
                Text("Save", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.White.copy(alpha = 0.7f))
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HabitEditorDialog(
    existingHabit: HabitEntity? = null,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        subtitle: String,
        icon: HabitIcon,
        color: HabitColor,
        chartType: HabitChartType,
        targetValue: Int,
        unit: String
    ) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var title by remember { mutableStateOf(existingHabit?.title ?: "") }
    var subtitle by remember { mutableStateOf(existingHabit?.subtitle ?: "") }
    var selectedIcon by remember {
        mutableStateOf(HabitIcon.fromKey(existingHabit?.iconKey ?: HabitIcon.EXERCISE.key))
    }
    var selectedColor by remember {
        mutableStateOf(HabitColor.fromHex(existingHabit?.colorHex ?: HabitColor.ORANGE.hex))
    }
    var selectedChartType by remember {
        mutableStateOf(
            runCatching {
                HabitChartType.valueOf(existingHabit?.chartType ?: HabitChartType.HEATMAP.name)
            }.getOrDefault(HabitChartType.HEATMAP)
        )
    }
    var targetText by remember {
        mutableStateOf((existingHabit?.targetValue ?: 10).coerceAtLeast(1).toString())
    }
    var unit by remember { mutableStateOf(existingHabit?.unit ?: "pages") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        title = {
            Text(
                text = if (existingHabit == null) "New Habit" else "Adjust Habit",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Habit Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Subtitle (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Visual Style", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HabitChartType.entries.forEach { type ->
                        val label = when (type) {
                            HabitChartType.HEATMAP -> "Heatmap"
                            HabitChartType.BAR_TARGET -> "Bar"
                            HabitChartType.LINE_TARGET -> "Line"
                        }
                        FilterChip(
                            selected = selectedChartType == type,
                            onClick = { selectedChartType = type },
                            label = { Text(label) }
                        )
                    }
                }

                if (selectedChartType != HabitChartType.HEATMAP) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = targetText,
                            onValueChange = { targetText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Daily Goal") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = unit,
                            onValueChange = { unit = it },
                            label = { Text("Unit (pages, glasses)") },
                            singleLine = true,
                            modifier = Modifier.weight(1.3f)
                        )
                    }
                }

                Text("Color", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HabitColor.entries.forEach { c ->
                        val isSelected = selectedColor == c
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(c.color)
                                .border(
                                    width = if (isSelected) 2.5.dp else 0.dp,
                                    color = if (isSelected) Color.White else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = c },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                Text("Icon", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HabitIcon.entries.forEach { ic ->
                        val isSelected = selectedIcon == ic
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) selectedColor.color else Color.White.copy(alpha = 0.1f)
                                )
                                .clickable { selectedIcon = ic },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                ic.icon,
                                contentDescription = ic.label,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Text("Delete", color = Color(0xFFFF5252))
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Button(
                    onClick = {
                        val parsedTarget = targetText.toIntOrNull()?.coerceAtLeast(1) ?: 1
                        onSave(
                            title,
                            subtitle,
                            selectedIcon,
                            selectedColor,
                            selectedChartType,
                            parsedTarget,
                            unit
                        )
                    },
                    enabled = title.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = selectedColor.color)
                ) {
                    Text("Save", color = Color.White)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.White.copy(alpha = 0.7f))
            }
        }
    )
}
