package com.habitbox.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitbox.app.data.HabitChartType
import com.habitbox.app.data.HabitColor
import com.habitbox.app.data.HabitEntity
import com.habitbox.app.data.HabitIcon
import com.habitbox.app.ui.theme.LightSurface
import com.habitbox.app.ui.theme.MutedText
import com.habitbox.app.ui.theme.PastelBlue
import com.habitbox.app.ui.theme.PastelGreen
import com.habitbox.app.ui.theme.SlateText

@Composable
fun SimpleHabitDialog(
    existingHabit: HabitEntity? = null,
    isWeeklyTaskDefault: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        subtitle: String,
        icon: HabitIcon,
        color: HabitColor,
        chartType: HabitChartType,
        targetValue: Int,
        unit: String
    ) -> Unit
) {
    var title by remember { mutableStateOf(existingHabit?.title ?: "") }
    var isWeeklyTask by remember {
        mutableStateOf(
            if (existingHabit != null) existingHabit.unit == "weekly_task" else isWeeklyTaskDefault
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LightSurface,
        title = {
            Text(
                text = if (existingHabit == null) {
                    if (isWeeklyTask) "Tambah Tugas Mingguan" else "Tambah Kebiasaan Harian"
                } else {
                    "Edit Item"
                },
                color = SlateText,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (existingHabit == null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !isWeeklyTask,
                            onClick = { isWeeklyTask = false },
                            label = { Text("Kebiasaan Harian") }
                        )
                        FilterChip(
                            selected = isWeeklyTask,
                            onClick = { isWeeklyTask = true },
                            label = { Text("Tugas Mingguan") }
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (isWeeklyTask) "Nama Tugas" else "Nama Kebiasaan") },
                    placeholder = {
                        Text(if (isWeeklyTask) "cth: Rapikan meja kerja" else "cth: Minum 2L air")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        title.trim(),
                        "",
                        if (isWeeklyTask) HabitIcon.CLEAN else HabitIcon.EXERCISE,
                        if (isWeeklyTask) HabitColor.GREEN else HabitColor.BLUE,
                        HabitChartType.HEATMAP,
                        1,
                        if (isWeeklyTask) "weekly_task" else ""
                    )
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isWeeklyTask) PastelGreen else PastelBlue
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Simpan", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = MutedText)
            }
        }
    )
}

@Composable
fun DeleteConfirmDialog(
    title: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LightSurface,
        title = { Text("Hapus?", color = SlateText, fontWeight = FontWeight.Bold) },
        text = { Text("Hapus \"$title\" dari daftar?", color = MutedText, fontSize = 14.sp) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE55353)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Hapus", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = MutedText)
            }
        }
    )
}
