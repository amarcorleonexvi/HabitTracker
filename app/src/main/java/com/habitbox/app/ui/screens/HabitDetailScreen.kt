package com.habitbox.app.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitbox.app.data.HabitNotesStore
import com.habitbox.app.ui.HabitViewModel
import com.habitbox.app.ui.components.DeleteConfirmDialog
import com.habitbox.app.ui.components.SimpleHabitDialog
import com.habitbox.app.ui.theme.LightBackground
import com.habitbox.app.ui.theme.LightBorder
import com.habitbox.app.ui.theme.LightSurface
import com.habitbox.app.ui.theme.MutedText
import com.habitbox.app.ui.theme.PastelBlue
import com.habitbox.app.ui.theme.PastelGreen
import com.habitbox.app.ui.theme.PastelLavender
import com.habitbox.app.ui.theme.SlateText
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private fun dayLabelId(dow: DayOfWeek): String = when (dow) {
    DayOfWeek.MONDAY -> "Sen"
    DayOfWeek.TUESDAY -> "Sel"
    DayOfWeek.WEDNESDAY -> "Rab"
    DayOfWeek.THURSDAY -> "Kam"
    DayOfWeek.FRIDAY -> "Jum"
    DayOfWeek.SATURDAY -> "Sab"
    DayOfWeek.SUNDAY -> "Min"
}

private fun dayFullNameId(dow: DayOfWeek): String = when (dow) {
    DayOfWeek.MONDAY -> "Senin"
    DayOfWeek.TUESDAY -> "Selasa"
    DayOfWeek.WEDNESDAY -> "Rabu"
    DayOfWeek.THURSDAY -> "Kamis"
    DayOfWeek.FRIDAY -> "Jumat"
    DayOfWeek.SATURDAY -> "Sabtu"
    DayOfWeek.SUNDAY -> "Minggu"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HabitDetailScreen(
    habitId: Long,
    viewModel: HabitViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val notesStore = remember { HabitNotesStore(context) }
    val habitState by viewModel.observeHabit(habitId).collectAsState(initial = null)
    val habit = habitState ?: return

    val today = LocalDate.now()
    var selectedDow by remember { mutableStateOf(today.dayOfWeek) }
    var permanentNote by remember(habitId) { mutableStateOf(notesStore.getPermanentNote(habitId)) }
    var weekdayNote by remember(habitId, selectedDow) { mutableStateOf(notesStore.getWeekdayNote(habitId, selectedDow)) }
    var dateNote by remember(habitId) { mutableStateOf(notesStore.getDateNote(habitId, today)) }
    var savedBanner by remember { mutableStateOf(false) }

    var showEdit by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }

    Scaffold(containerColor = LightBackground) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = SlateText)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(habit.habit.title, color = SlateText, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Streak: ${habit.currentStreak()} hari • Total: ${habit.totalCompletions()} kali",
                        color = MutedText,
                        fontSize = 12.sp
                    )
                }
            }

            // 1. Catatan Permanen (Ada setiap hari, hanya dihapus oleh user)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(LightSurface)
                    .border(1.dp, LightBorder, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Catatan Permanen", color = SlateText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    if (permanentNote.isNotBlank()) {
                        TextButton(onClick = {
                            permanentNote = ""
                            notesStore.setPermanentNote(habitId, "")
                        }) {
                            Text("Hapus Catatan", color = Color(0xFFE55353), fontSize = 12.sp)
                        }
                    }
                }
                Text(
                    "Selalu muncul setiap hari sampai Anda mengubah atau menghapusnya.",
                    color = MutedText,
                    fontSize = 11.sp
                )
                OutlinedTextField(
                    value = permanentNote,
                    onValueChange = { permanentNote = it; savedBanner = false },
                    placeholder = { Text("cth: Jangan lupa pemanasan 5 menit") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }

            // 2. Jadwal Rutin per Hari (Senin..Minggu - berulang di minggu berikutnya)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(LightSurface)
                    .border(1.dp, LightBorder, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Jadwal Harian Berulang (Senin - Minggu)", color = SlateText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Jadwal hari ${dayFullNameId(selectedDow)} akan tetap muncul otomatis di hari ${dayFullNameId(selectedDow)} minggu depan.",
                    color = MutedText,
                    fontSize = 11.sp
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DayOfWeek.entries.forEach { dow ->
                        val selected = selectedDow == dow
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) PastelBlue else Color(0xFFF0F2F8))
                                .clickable {
                                    selectedDow = dow
                                    weekdayNote = notesStore.getWeekdayNote(habitId, dow)
                                    savedBanner = false
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = dayLabelId(dow),
                                color = if (selected) Color.White else SlateText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = weekdayNote,
                    onValueChange = { weekdayNote = it; savedBanner = false },
                    label = { Text("Catatan Hari ${dayFullNameId(selectedDow)}") },
                    placeholder = { Text("cth: Upper body (Bench press, Pull up)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }

            // 3. Catatan Khusus Tanggal Hari Ini Saja
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(LightSurface)
                    .border(1.dp, LightBorder, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val dateLabel = today.format(DateTimeFormatter.ofPattern("d MMM yyyy"))
                Text("Catatan Khusus Tanggal $dateLabel", color = SlateText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Hanya berlaku untuk tanggal $dateLabel saja.",
                    color = MutedText,
                    fontSize = 11.sp
                )
                OutlinedTextField(
                    value = dateNote,
                    onValueChange = { dateNote = it; savedBanner = false },
                    placeholder = { Text("cth: Hari ini tambah beban 5kg") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }

            Button(
                onClick = {
                    notesStore.setPermanentNote(habitId, permanentNote)
                    notesStore.setWeekdayNote(habitId, selectedDow, weekdayNote)
                    notesStore.setDateNote(habitId, today, dateNote)
                    savedBanner = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = PastelGreen),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Simpan Catatan", color = Color.White, fontWeight = FontWeight.Bold)
            }

            if (savedBanner) {
                Text(
                    text = "Catatan tersimpan!",
                    color = PastelGreen,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { showDelete = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE55353)),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hapus Habit")
                }
                Button(
                    onClick = { showEdit = true },
                    colors = ButtonDefaults.buttonColors(containerColor = PastelLavender),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Edit Nama", color = Color.White)
                }
            }
        }
    }

    if (showEdit) {
        SimpleHabitDialog(
            existingHabit = habit.habit,
            onDismiss = { showEdit = false },
            onSave = { title, subtitle, icon, color, chartType, targetValue, unit ->
                viewModel.updateHabit(
                    habit.habit.copy(
                        title = title,
                        subtitle = subtitle,
                        iconKey = icon.key,
                        colorHex = color.hex,
                        chartType = chartType.name,
                        targetValue = targetValue,
                        unit = unit
                    )
                )
                showEdit = false
            }
        )
    }

    if (showDelete) {
        DeleteConfirmDialog(
            title = habit.habit.title,
            onDismiss = { showDelete = false },
            onConfirm = {
                viewModel.deleteHabit(habit.habit)
                showDelete = false
                onBack()
            }
        )
    }
}
