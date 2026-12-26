package com.habitbox.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitbox.app.data.GamificationStore
import com.habitbox.app.data.HabitNotesStore
import com.habitbox.app.data.HabitWithLogs
import com.habitbox.app.ui.HabitViewModel
import com.habitbox.app.ui.components.DeleteConfirmDialog
import com.habitbox.app.ui.components.SimpleHabitDialog
import com.habitbox.app.ui.theme.DestructiveRed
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
import com.habitbox.app.ui.theme.PastelPink
import com.habitbox.app.ui.theme.SlateText
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private fun dayInitialId(dow: DayOfWeek): String = when (dow) {
    DayOfWeek.MONDAY -> "S"
    DayOfWeek.TUESDAY -> "S"
    DayOfWeek.WEDNESDAY -> "R"
    DayOfWeek.THURSDAY -> "K"
    DayOfWeek.FRIDAY -> "J"
    DayOfWeek.SATURDAY -> "S"
    DayOfWeek.SUNDAY -> "M"
}

@Composable
fun HabitHomeScreen(
    viewModel: HabitViewModel,
    onOpenDetail: (Long) -> Unit
) {
    val context = LocalContext.current
    val gamification = remember { GamificationStore(context) }
    val notesStore = remember { HabitNotesStore(context) }

    val allItems by viewModel.habits.collectAsState()
    val dailyHabits = remember(allItems) { allItems.filter { it.habit.unit != "weekly_task" } }
    val weeklyTasks = remember(allItems) { allItems.filter { it.habit.unit == "weekly_task" } }

    var xpVersion by remember { mutableIntStateOf(0) }
    var rewardToast by remember { mutableStateOf<String?>(null) }

    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    val totalWeeks = if (currentMonth.lengthOfMonth() > 28) 5 else 4
    val today = LocalDate.now()
    val defaultWeek = ((today.dayOfMonth - 1) / 7).coerceIn(0, totalWeeks - 1)
    var selectedWeekIndex by remember { mutableIntStateOf(defaultWeek) }
    if (selectedWeekIndex >= totalWeeks) selectedWeekIndex = totalWeeks - 1

    var showAddDialog by remember { mutableStateOf(false) }
    var addWeeklyDefault by remember { mutableStateOf(false) }
    var itemToEdit by remember { mutableStateOf<HabitWithLogs?>(null) }
    var itemToDelete by remember { mutableStateOf<HabitWithLogs?>(null) }

    val weekColors = listOf(PastelBlue, PastelGreen, PastelPink, PastelAmber, PastelLavender)
    val activeWeekColor = weekColors[selectedWeekIndex.coerceIn(0, 4)]

    val weekStartDay = (selectedWeekIndex * 7) + 1
    val weekDays = (0 until 7).mapNotNull { offset ->
        val dayNum = weekStartDay + offset
        if (dayNum <= currentMonth.lengthOfMonth()) currentMonth.atDay(dayNum) else null
    }

    val remainingToday = dailyHabits.count { !it.isCompletedToday(today) }
    val allDoneToday = dailyHabits.isNotEmpty() && remainingToday == 0

    Scaffold(
        containerColor = LightBackground
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 36.dp)
        ) {
            // BLOCK 1: Healthy Attention & Natural Stopping Point Banner
            item {
                val level = remember(xpVersion) { gamification.getLevel() }
                val totalXp = remember(xpVersion) { gamification.getTotalXp() }
                val levelProg = remember(xpVersion) { gamification.getLevelProgress() }
                val freezeCount = remember(xpVersion) { gamification.getFreezeCount() }
                val frozenToday = remember(xpVersion) { gamification.isFrozenToday(today) }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (allDoneToday) PastelGreenSoft else LightSurface)
                        .border(
                            width = 1.dp,
                            color = if (allDoneToday) PastelGreen.copy(alpha = 0.4f) else LightBorder,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .padding(16.dp)
                        .animateContentSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (allDoneToday) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = PastelGreen,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Column {
                                Text(
                                    text = when {
                                        allDoneToday -> "Target hari ini selesai! Istirahatlah dengan tenang."
                                        frozenToday -> "Mode Istirahat aktif hari ini. Streak Anda aman."
                                        else -> "Tinggal $remainingToday kebiasaan lagi hari ini."
                                    },
                                    color = SlateText,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Level $level  •  $totalXp XP",
                                    color = MutedText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (frozenToday) PastelBlue else PastelBlueSoft)
                                .clickable(enabled = !frozenToday && freezeCount > 0) {
                                    if (gamification.useFreezeToday(today)) {
                                        rewardToast = "Streak Freeze aktif hari ini. Istirahat tanpa rasa bersalah."
                                        xpVersion++
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.AcUnit,
                                contentDescription = "Freeze",
                                tint = if (frozenToday) Color.White else PastelBlue,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (frozenToday) "Aktif" else "Freeze ($freezeCount)",
                                color = if (frozenToday) Color.White else PastelBlue,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { levelProg },
                        color = PastelLavender,
                        trackColor = Color(0xFFE6EAF4),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )

                    rewardToast?.let { msg ->
                        Text(
                            text = msg,
                            color = PastelGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // BLOCK 2: Header Calendar Navigation + Daily Progress Chart + Overall Donut
            item {
                HeaderSummaryCard(
                    currentMonth = currentMonth,
                    dailyHabits = dailyHabits,
                    onPrevMonth = { currentMonth = currentMonth.minusMonths(1) },
                    onNextMonth = { currentMonth = currentMonth.plusMonths(1) }
                )
            }

            // BLOCK 3: Daily Habits Matrix (Spacious 1-week viewport with W1-W4/W5 tabs)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(LightSurface)
                        .border(1.dp, LightBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "DAILY HABITS",
                                color = SlateText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Ketuk nama kebiasaan untuk Detail & Catatan",
                                color = MutedText,
                                fontSize = 11.sp
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(PastelBlue)
                                .clickable {
                                    addWeeklyDefault = false
                                    showAddDialog = true
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Tambah", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Week Tabs (W1..W4/W5)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        (0 until totalWeeks).forEach { wkIdx ->
                            val selected = selectedWeekIndex == wkIdx
                            val wkColor = weekColors[wkIdx]
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) wkColor else wkColor.copy(alpha = 0.14f))
                                    .clickable { selectedWeekIndex = wkIdx }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "W${wkIdx + 1}",
                                    color = if (selected) Color.White else SlateText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Day Headers
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Kebiasaan",
                            color = MutedText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        weekDays.forEach { date ->
                            val isToday = date == today
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(30.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isToday) PastelBlueSoft else Color.Transparent)
                                    .padding(vertical = 2.dp)
                            ) {
                                Text(
                                    dayInitialId(date.dayOfWeek),
                                    color = if (isToday) PastelBlue else MutedText,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    date.dayOfMonth.toString(),
                                    color = if (isToday) PastelBlue else SlateText,
                                    fontSize = 10.sp,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (dailyHabits.isEmpty()) {
                        Text(
                            text = "Belum ada kebiasaan harian. Klik + Tambah untuk memulai.",
                            color = MutedText,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(vertical = 20.dp)
                        )
                    } else {
                        val daysInMonth = currentMonth.lengthOfMonth()
                        dailyHabits.forEachIndexed { idx, item ->
                            val todayNote = notesStore.getWeekdayNote(item.habit.id, today.dayOfWeek)
                            val streak = item.currentStreak(today)
                            val monthDone = (1..daysInMonth).count { d ->
                                item.isCompletedOn(currentMonth.atDay(d).toEpochDay())
                            }

                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { onOpenDetail(item.habit.id) }
                                            .padding(end = 6.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = item.habit.title,
                                                color = SlateText,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            if (streak > 0) {
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Icon(
                                                    Icons.Rounded.LocalFireDepartment,
                                                    contentDescription = null,
                                                    tint = PastelAmber,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Text(
                                                    "$streak",
                                                    color = PastelAmber,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        if (todayNote.isNotBlank()) {
                                            Text(
                                                text = todayNote,
                                                color = PastelBlue,
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            LinearProgressIndicator(
                                                progress = { monthDone.toFloat() / daysInMonth.toFloat() },
                                                color = activeWeekColor,
                                                trackColor = Color(0xFFE9EDF6),
                                                modifier = Modifier
                                                    .width(64.dp)
                                                    .height(4.dp)
                                                    .clip(RoundedCornerShape(2.dp))
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "$monthDone/$daysInMonth",
                                                color = MutedText,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            IconButton(onClick = { itemToEdit = item }, modifier = Modifier.size(20.dp)) {
                                                Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = MutedText, modifier = Modifier.size(12.dp))
                                            }
                                            IconButton(onClick = { itemToDelete = item }, modifier = Modifier.size(20.dp)) {
                                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus", tint = DestructiveRed, modifier = Modifier.size(12.dp))
                                            }
                                        }
                                    }

                                    weekDays.forEach { date ->
                                        val done = item.isCompletedOn(date.toEpochDay())
                                        val cellScale by animateFloatAsState(
                                            targetValue = if (done) 1f else 0.94f,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                stiffness = Spring.StiffnessMedium
                                            ),
                                            label = "cellScale"
                                        )
                                        val cellBg by animateColorAsState(
                                            targetValue = if (done) activeWeekColor else LightSurfaceSubtle,
                                            animationSpec = tween(220, easing = FastOutSlowInEasing),
                                            label = "cellBg"
                                        )
                                        Box(
                                            modifier = Modifier.width(30.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .graphicsLayer {
                                                        scaleX = cellScale
                                                        scaleY = cellScale
                                                    }
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(cellBg)
                                                    .border(
                                                        width = 1.dp,
                                                        color = if (done) activeWeekColor else LightBorder,
                                                        shape = RoundedCornerShape(6.dp)
                                                    )
                                                    .clickable {
                                                        val wasDone = done
                                                        viewModel.toggleBooleanHabit(item, date)
                                                        if (!wasDone) {
                                                            val reward = gamification.awardCheckIn()
                                                            rewardToast = reward.message
                                                            xpVersion++
                                                        }
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (done) {
                                                    Icon(
                                                        Icons.Rounded.Check,
                                                        contentDescription = "Done",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                if (idx < dailyHabits.lastIndex) {
                                    HorizontalDivider(color = Color(0xFFF0F3F9), thickness = 1.dp)
                                }
                            }
                        }
                    }
                }
            }

            // BLOCK 4: Weekly Progress Donut Rings
            item {
                WeeklyProgressRingsCard(
                    currentMonth = currentMonth,
                    dailyHabits = dailyHabits,
                    weekColors = weekColors,
                    totalWeeks = totalWeeks
                )
            }

            // BLOCK 5: Simple Weekly Tasks Section
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(LightSurface)
                        .border(1.dp, LightBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val doneTasks = weeklyTasks.count { it.isCompletedToday() }
                        Column {
                            Text(
                                text = "TUGAS MINGGUAN",
                                color = SlateText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Selesai $doneTasks dari ${weeklyTasks.size} tugas",
                                color = MutedText,
                                fontSize = 12.sp
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(PastelGreen)
                                .clickable {
                                    addWeeklyDefault = true
                                    showAddDialog = true
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Tugas", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (weeklyTasks.isEmpty()) {
                        Text(
                            text = "Belum ada tugas mingguan. Klik + Tugas untuk menambahkan.",
                            color = MutedText,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            weeklyTasks.forEach { task ->
                                val isDone = task.isCompletedToday()
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(LightSurfaceSubtle)
                                        .border(1.dp, Color(0xFFEAEFF7), RoundedCornerShape(12.dp))
                                        .clickable {
                                            val wasDone = isDone
                                            viewModel.toggleBooleanHabit(task)
                                            if (!wasDone) {
                                                val reward = gamification.awardCheckIn()
                                                rewardToast = reward.message
                                                xpVersion++
                                            }
                                        }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isDone) PastelGreen else Color.White)
                                            .border(1.dp, if (isDone) PastelGreen else LightBorder, RoundedCornerShape(6.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isDone) {
                                            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = task.habit.title,
                                        color = if (isDone) MutedText else SlateText,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { itemToEdit = task }, modifier = Modifier.size(26.dp)) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = MutedText, modifier = Modifier.size(15.dp))
                                    }
                                    IconButton(onClick = { itemToDelete = task }, modifier = Modifier.size(26.dp)) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus", tint = DestructiveRed, modifier = Modifier.size(15.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        SimpleHabitDialog(
            isWeeklyTaskDefault = addWeeklyDefault,
            onDismiss = { showAddDialog = false },
            onSave = { title, subtitle, icon, color, chartType, targetValue, unit ->
                viewModel.addHabit(title, subtitle, icon, color, chartType, targetValue, unit)
                showAddDialog = false
            }
        )
    }

    itemToEdit?.let { target ->
        SimpleHabitDialog(
            existingHabit = target.habit,
            onDismiss = { itemToEdit = null },
            onSave = { title, subtitle, icon, color, chartType, targetValue, unit ->
                viewModel.updateHabit(
                    target.habit.copy(
                        title = title,
                        subtitle = subtitle,
                        iconKey = icon.key,
                        colorHex = color.hex,
                        chartType = chartType.name,
                        targetValue = targetValue,
                        unit = unit
                    )
                )
                itemToEdit = null
            }
        )
    }

    itemToDelete?.let { target ->
        DeleteConfirmDialog(
            title = target.habit.title,
            onDismiss = { itemToDelete = null },
            onConfirm = {
                viewModel.deleteHabit(target.habit)
                itemToDelete = null
            }
        )
    }
}

@Composable
private fun HeaderSummaryCard(
    currentMonth: YearMonth,
    dailyHabits: List<HabitWithLogs>,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    val daysInMonth = currentMonth.lengthOfMonth()
    val totalPossible = (dailyHabits.size * daysInMonth).coerceAtLeast(1)
    var totalDone = 0
    val dailyRatios = (1..daysInMonth).map { day ->
        val d = currentMonth.atDay(day).toEpochDay()
        val c = dailyHabits.count { it.isCompletedOn(d) }
        totalDone += c
        if (dailyHabits.isEmpty()) 0f else c.toFloat() / dailyHabits.size.toFloat()
    }
    val overallPct = if (dailyHabits.isEmpty()) 0 else ((totalDone.toFloat() / totalPossible.toFloat()) * 100).toInt()
    val monthLabel = currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(LightSurface)
            .border(1.dp, LightBorder, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "HABITBOX",
                    color = SlateText,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onPrevMonth, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Prev", tint = SlateText)
                    }
                    Text(
                        text = "$monthLabel ($daysInMonth hari)",
                        color = MutedText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    IconButton(onClick = onNextMonth, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next", tint = SlateText)
                    }
                }
            }

            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(60.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = Color(0xFFE9ECF5),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = PastelLavender,
                        startAngle = -90f,
                        sweepAngle = 360f * (overallPct / 100f),
                        useCenter = false,
                        style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "$overallPct%",
                    color = SlateText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text("DAILY PROGRESS", color = MutedText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
        ) {
            if (dailyRatios.size >= 2) {
                val stepX = size.width / (dailyRatios.size - 1)
                val path = Path()
                val fillPath = Path()
                dailyRatios.forEachIndexed { idx, r ->
                    val x = idx * stepX
                    val y = size.height - (r.coerceIn(0f, 1f) * (size.height - 4.dp.toPx())) - 2.dp.toPx()
                    if (idx == 0) {
                        path.moveTo(x, y)
                        fillPath.moveTo(x, size.height)
                        fillPath.lineTo(x, y)
                    } else {
                        path.lineTo(x, y)
                        fillPath.lineTo(x, y)
                    }
                }
                fillPath.lineTo(size.width, size.height)
                fillPath.close()
                drawPath(fillPath, color = PastelLavender.copy(alpha = 0.22f))
                drawPath(path, color = PastelLavender, style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round))
            }
        }
    }
}

@Composable
private fun WeeklyProgressRingsCard(
    currentMonth: YearMonth,
    dailyHabits: List<HabitWithLogs>,
    weekColors: List<Color>,
    totalWeeks: Int
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(LightSurface)
            .border(1.dp, LightBorder, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Text(
            text = "WEEKLY PROGRESS",
            color = SlateText,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            (0 until totalWeeks).forEach { wkIdx ->
                val startDay = wkIdx * 7 + 1
                val days = (0 until 7).mapNotNull { off ->
                    val d = startDay + off
                    if (d <= currentMonth.lengthOfMonth()) currentMonth.atDay(d).toEpochDay() else null
                }
                val possible = (days.size * dailyHabits.size).coerceAtLeast(1)
                val done = days.sumOf { d -> dailyHabits.count { it.isCompletedOn(d) } }
                val pct = if (dailyHabits.isEmpty()) 0 else ((done.toFloat() / possible.toFloat()) * 100).toInt()
                val ringColor = weekColors[wkIdx]

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(50.dp)) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(
                                color = Color(0xFFE9ECF5),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 5.5.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = ringColor,
                                startAngle = -90f,
                                sweepAngle = 360f * (pct / 100f),
                                useCenter = false,
                                style = Stroke(width = 5.5.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Text("$pct%", color = SlateText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "W${wkIdx + 1}",
                        color = MutedText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
