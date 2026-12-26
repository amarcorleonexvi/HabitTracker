package com.habitbox.app.data

import android.content.Context
import com.habitbox.app.widget.CompletedTodayWidget
import com.habitbox.app.widget.QuickHabitWidget
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class HabitRepository(
    private val context: Context,
    private val dao: HabitDao
) {
    fun observeHabits(): Flow<List<HabitWithLogs>> = dao.observeHabitsWithLogs()

    fun observeHabit(habitId: Long): Flow<HabitWithLogs?> = dao.observeHabitWithLogs(habitId)

    suspend fun toggleBooleanHabit(habit: HabitWithLogs, date: LocalDate = LocalDate.now()) {
        val epochDay = date.toEpochDay()
        val existing = dao.getLog(habit.habit.id, epochDay)
        if (existing != null && existing.value >= habit.habit.targetValue.coerceAtLeast(1)) {
            dao.deleteLog(habit.habit.id, epochDay)
        } else {
            dao.upsertLog(
                HabitLogEntity(
                    id = existing?.id ?: 0,
                    habitId = habit.habit.id,
                    dateEpochDay = epochDay,
                    value = habit.habit.targetValue.coerceAtLeast(1)
                )
            )
        }
        refreshWidgets()
    }

    suspend fun setHabitValue(habitId: Long, date: LocalDate, value: Int) {
        val epochDay = date.toEpochDay()
        if (value <= 0) {
            dao.deleteLog(habitId, epochDay)
        } else {
            val existing = dao.getLog(habitId, epochDay)
            dao.upsertLog(
                HabitLogEntity(
                    id = existing?.id ?: 0,
                    habitId = habitId,
                    dateEpochDay = epochDay,
                    value = value
                )
            )
        }
        refreshWidgets()
    }

    suspend fun addHabit(
        title: String,
        subtitle: String,
        icon: HabitIcon,
        color: HabitColor,
        chartType: HabitChartType,
        targetValue: Int,
        unit: String
    ) {
        val count = dao.countHabits()
        dao.insertHabit(
            HabitEntity(
                title = title.trim(),
                subtitle = subtitle.trim(),
                iconKey = icon.key,
                colorHex = color.hex,
                chartType = chartType.name,
                targetValue = if (chartType == HabitChartType.HEATMAP) 1 else targetValue.coerceAtLeast(1),
                unit = if (chartType == HabitChartType.HEATMAP) "" else unit.trim(),
                createdEpochDay = LocalDate.now().toEpochDay(),
                sortOrder = count
            )
        )
        refreshWidgets()
    }

    suspend fun updateHabit(habit: HabitEntity) {
        dao.updateHabit(habit)
        refreshWidgets()
    }

    suspend fun deleteHabit(habit: HabitEntity) {
        dao.deleteHabit(habit)
        refreshWidgets()
    }

    private suspend fun refreshWidgets() {
        runCatching { QuickHabitWidget().updateAll(context) }
        runCatching { CompletedTodayWidget().updateAll(context) }
    }
}
