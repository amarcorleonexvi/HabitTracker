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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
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
import com.habitbox.app.ui.theme.DestructiveRed
import com.habitbox.app.ui.theme.DestructiveRedSoft
import com.habitbox.app.ui.theme.LightBackground
import com.habitbox.app.ui.theme.LightBorder
import com.habitbox.app.ui.theme.LightSurface
import com.habitbox.app.ui.theme.LightSurfaceSubtle
import com.habitbox.app.ui.theme.MutedText
import com.habitbox.app.ui.theme.PastelAmber
import com.habitbox.app.ui.theme.PastelBlue
import com.habitbox.app.ui.theme.PastelBlueSoft
import com.habitbox.app.ui.theme.PastelGreen
import com.habitbox.app.ui.theme.PastelGreenSoft
import com.habitbox.app.ui.theme.PastelLavender
import com.habitbox.app.ui.theme.PastelLavenderSoft
import com.habitbox.app.ui.theme.SlateText
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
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
    val currentMonth = YearMonth.from(today)
    val daysInMonth = currentMonth.lengthOfMonth()
    val monthDone = (1..daysInMonth).count { d -> habit.isCompletedOn(currentMonth.atDay(d).toEpochDay()) }
    val monthPct = ((monthDone.toFloat() / daysInMonth.toFloat()) * 100).toInt()

    var selectedDow by remember { mutableStateOf(today.dayOfWeek) }
    var selectedDate by remember { mutableStateOf(today) }

    var permanentNote by remember(habitId) { mutableStateOf(notesStore.getPermanentNote(habitId)) }
    var weekdayNote by remember(habitId, selectedDow) { mutableStateOf(notesStore.getWeekdayNote(habitId, selectedDow)) }
    var dateNote by remember(habitId, selectedDate) { mutableStateOf(notesStore.getDateNote(habitId, selectedDate)) }
    var savedBanner by remember { mutableStateOf(false) }

    var showEdit by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = LightBackground,
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(LightSurface)
                    .border(1.dp, LightBorder)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (savedBanner) {
                    Text(
                        text = "Semua catatan tersimpan.",
                        color = PastelGreen,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Button(
                    onClick = {
                        notesStore.setPermanentNote(habitId, permanentNote)
                        notesStore.setWeekdayNote(habitId, selectedDow, weekdayNote)
                        notesStore.setDateNote(habitId, selectedDate, dateNote)
                        savedBanner = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PastelGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Simpan Semua Catatan", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header with Back Navigation + Streak & Monthly % Badges
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(LightSurface)
                    .border(1.dp, LightBorder, RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali", tint = SlateText)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = habit.habit.title,
                        color = SlateText,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFFFF5E6))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = PastelAmber, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${habit.currentStreak()} hari streak", color = PastelAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(PastelLavenderSoft)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text("$monthPct% bulan ini ($monthDone/$daysInMonth)", color = PastelLavender, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // LAPIS 1: Catatan Permanen
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(LightSurface)
                    .border(1.dp, LightBorder, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("1. Catatan Permanen", color = SlateText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    if (permanentNote.isNotBlank()) {
                        TextButton(
                            onClick = {
                                permanentNote = ""
                                notesStore.setPermanentNote(habitId, "")
                                savedBanner = false
                            }
                        ) {
                            Text("Hapus Catatan Permanen", color = DestructiveRed, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Text(
                    "Muncul setiap hari dan hanya berubah atau terhapus jika Anda menghapusnya.",
                    color = MutedText,
                    fontSize = 12.sp
                )
                OutlinedTextField(
                    value = permanentNote,
                    onValueChange = { permanentNote = it; savedBanner = false },
                    placeholder = { Text("cth: Pemanasan 5 menit sebelum mulai") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }

            // LAPIS 2: Jadwal Harian Berulang (Senin - Minggu)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(LightSurface)
                    .border(1.dp, LightBorder, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("2. Jadwal Harian Berulang (Senin - Minggu)", color = SlateText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Jadwal hari ${dayFullNameId(selectedDow)} otomatis berulang di minggu berikutnya.",
                    color = MutedText,
                    fontSize = 12.sp
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DayOfWeek.entries.forEach { dow ->
                        val selected = selectedDow == dow
                        val hasNote = notesStore.getWeekdayNote(habitId, dow).isNotBlank()
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    when {
                                        selected -> PastelBlue
                                        hasNote -> PastelBlueSoft
                                        else -> LightSurfaceSubtle
                                    }
                                )
                                .border(1.dp, if (selected) PastelBlue else LightBorder, RoundedCornerShape(10.dp))
                                .clickable {
                                    notesStore.setWeekdayNote(habitId, selectedDow, weekdayNote)
                                    selectedDow = dow
                                    weekdayNote = notesStore.getWeekdayNote(habitId, dow)
                                    savedBanner = false
                                }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = dayLabelId(dow) + if (hasNote && !selected) " •" else "",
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
                    label = { Text("Jadwal Hari ${dayFullNameId(selectedDow)}") },
                    placeholder = { Text("cth: Upper body (Bench press, Pull up)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }

            // LAPIS 3: Catatan Khusus Tanggal (Mini Date Picker)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(LightSurface)
                    .border(1.dp, LightBorder, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("3. Catatan Khusus Tanggal", color = SlateText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Hanya berlaku pada tanggal yang dipilih saja, tidak memengaruhi hari lain.",
                    color = MutedText,
                    fontSize = 12.sp
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(LightSurfaceSubtle)
                        .border(1.dp, LightBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = {
                        notesStore.setDateNote(habitId, selectedDate, dateNote)
                        selectedDate = selectedDate.minusDays(1)
                        dateNote = notesStore.getDateNote(habitId, selectedDate)
                        savedBanner = false
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Kemarin", tint = SlateText)
                    }
                    Text(
                        text = selectedDate.format(DateTimeFormatter.ofPattern("EEEE, d MMM yyyy")),
                        color = SlateText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = {
                        notesStore.setDateNote(habitId, selectedDate, dateNote)
                        selectedDate = selectedDate.plusDays(1)
                        dateNote = notesStore.getDateNote(habitId, selectedDate)
                        savedBanner = false
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Besok", tint = SlateText)
                    }
                }

                OutlinedTextField(
                    value = dateNote,
                    onValueChange = { dateNote = it; savedBanner = false },
                    label = { Text("Catatan Tanggal ${selectedDate.format(DateTimeFormatter.ofPattern("d MMM yyyy"))}") },
                    placeholder = { Text("cth: Tambah beban 5kg atau istirahat ekstra") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }

            // Separated Safe & Destructive Habit Management Actions
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = { showDelete = true },
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = DestructiveRedSoft,
                        contentColor = DestructiveRed
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Hapus Kebiasaan", fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = { showEdit = true },
                    colors = ButtonDefaults.buttonColors(containerColor = PastelLavender),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Edit Nama", color = Color.White, fontWeight = FontWeight.SemiBold)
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
