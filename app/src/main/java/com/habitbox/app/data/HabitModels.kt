package com.habitbox.app.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import java.time.LocalDate

enum class HabitChartType {
    HEATMAP,
    BAR_TARGET,
    LINE_TARGET
}

enum class HabitColor(val hex: Long, val label: String) {
    ORANGE(0xFFFF5722, "Orange"),
    PURPLE(0xFF9C27B0, "Purple"),
    GREEN(0xFF4CAF50, "Green"),
    BLUE(0xFF039BE5, "Blue"),
    YELLOW(0xFFFBC02D, "Yellow"),
    RED(0xFFE53935, "Red"),
    TEAL(0xFF00ACC1, "Teal"),
    INDIGO(0xFF5E35B1, "Indigo");

    val color: Color get() = Color(hex)

    companion object {
        fun fromHex(hex: Long): HabitColor =
            entries.firstOrNull { it.hex == hex } ?: ORANGE
    }
}

enum class HabitIcon(val key: String, val icon: ImageVector, val label: String) {
    EXERCISE("exercise", Icons.Rounded.DirectionsRun, "Exercise"),
    MEDITATION("meditation", Icons.Rounded.SelfImprovement, "Meditation"),
    READING("reading", Icons.Rounded.AutoStories, "Reading"),
    WATER("water", Icons.Rounded.WaterDrop, "Water"),
    MUSIC("music", Icons.Rounded.MusicNote, "Music"),
    GYM("gym", Icons.Rounded.FitnessCenter, "Gym"),
    STUDY("study", Icons.Rounded.School, "Study"),
    SLEEP("sleep", Icons.Rounded.Bedtime, "Sleep"),
    CALL("call", Icons.Rounded.Call, "Call"),
    CLEAN("clean", Icons.Rounded.CleaningServices, "Declutter");

    companion object {
        fun fromKey(key: String): HabitIcon =
            entries.firstOrNull { it.key == key } ?: EXERCISE
    }
}

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subtitle: String = "",
    val iconKey: String = HabitIcon.EXERCISE.key,
    val colorHex: Long = HabitColor.ORANGE.hex,
    val chartType: String = HabitChartType.HEATMAP.name,
    val targetValue: Int = 1,
    val unit: String = "",
    val createdEpochDay: Long = LocalDate.now().toEpochDay(),
    val sortOrder: Int = 0
)

@Entity(
    tableName = "habit_logs",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["habitId", "dateEpochDay"], unique = true)
    ]
)
data class HabitLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val dateEpochDay: Long,
    val value: Int
)

data class HabitWithLogs(
    @Embedded val habit: HabitEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "habitId"
    )
    val logs: List<HabitLogEntity>
) {
    val chartTypeEnum: HabitChartType
        get() = runCatching { HabitChartType.valueOf(habit.chartType) }
            .getOrDefault(HabitChartType.HEATMAP)

    val color: Color
        get() = Color(habit.colorHex)

    val icon: ImageVector
        get() = HabitIcon.fromKey(habit.iconKey).icon

    fun valueForDay(epochDay: Long): Int =
        logs.firstOrNull { it.dateEpochDay == epochDay }?.value ?: 0

    fun isCompletedOn(epochDay: Long): Boolean =
        valueForDay(epochDay) >= habit.targetValue.coerceAtLeast(1)

    fun todayValue(today: LocalDate = LocalDate.now()): Int =
        valueForDay(today.toEpochDay())

    fun isCompletedToday(today: LocalDate = LocalDate.now()): Boolean =
        isCompletedOn(today.toEpochDay())

    fun currentStreak(today: LocalDate = LocalDate.now()): Int {
        val todayEpoch = today.toEpochDay()
        var cursor = if (isCompletedOn(todayEpoch)) todayEpoch else todayEpoch - 1
        var streak = 0
        while (isCompletedOn(cursor)) {
            streak++
            cursor--
        }
        return streak
    }

    fun timeSinceStartedDays(today: LocalDate = LocalDate.now()): Int =
        (today.toEpochDay() - habit.createdEpochDay).toInt().coerceAtLeast(1)

    fun totalCompletions(): Int =
        logs.count { it.value >= habit.targetValue.coerceAtLeast(1) }

    fun missedDays(today: LocalDate = LocalDate.now()): Int {
        val totalDays = timeSinceStartedDays(today)
        return (totalDays - totalCompletions()).coerceAtLeast(0)
    }
}
