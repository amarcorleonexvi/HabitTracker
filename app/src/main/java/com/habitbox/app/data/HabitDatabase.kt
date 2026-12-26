package com.habitbox.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.random.Random

@Database(
    entities = [HabitEntity::class, HabitLogEntity::class],
    version = 1,
    exportSchema = false
)
abstract class HabitDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao

    companion object {
        @Volatile
        private var INSTANCE: HabitDatabase? = null

        fun getInstance(context: Context): HabitDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HabitDatabase::class.java,
                    "habitbox.db"
                )
                    .addCallback(SeedCallback(context.applicationContext))
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }

    private class SeedCallback(private val context: Context) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            CoroutineScope(Dispatchers.IO).launch {
                val dao = getInstance(context).habitDao()
                if (dao.countHabits() == 0) {
                    seedSampleHabits(dao)
                }
            }
        }

        private suspend fun seedSampleHabits(dao: HabitDao) {
            val today = LocalDate.now()
            val random = Random(42)

            val exerciseId = dao.insertHabit(
                HabitEntity(
                    title = "Morning Exercise",
                    subtitle = "30 mins cardio or strength",
                    iconKey = HabitIcon.EXERCISE.key,
                    colorHex = HabitColor.ORANGE.hex,
                    chartType = HabitChartType.HEATMAP.name,
                    targetValue = 1,
                    unit = "",
                    createdEpochDay = today.minusDays(120).toEpochDay(),
                    sortOrder = 0
                )
            )

            val meditationId = dao.insertHabit(
                HabitEntity(
                    title = "Meditation",
                    subtitle = "Daily mindfulness",
                    iconKey = HabitIcon.MEDITATION.key,
                    colorHex = HabitColor.PURPLE.hex,
                    chartType = HabitChartType.HEATMAP.name,
                    targetValue = 1,
                    unit = "",
                    createdEpochDay = today.minusDays(140).toEpochDay(),
                    sortOrder = 1
                )
            )

            val readingId = dao.insertHabit(
                HabitEntity(
                    title = "Reading",
                    subtitle = "Read before bed",
                    iconKey = HabitIcon.READING.key,
                    colorHex = HabitColor.GREEN.hex,
                    chartType = HabitChartType.BAR_TARGET.name,
                    targetValue = 20,
                    unit = "pages",
                    createdEpochDay = today.minusDays(45).toEpochDay(),
                    sortOrder = 2
                )
            )

            val waterId = dao.insertHabit(
                HabitEntity(
                    title = "Drink Water",
                    subtitle = "Stay hydrated",
                    iconKey = HabitIcon.WATER.key,
                    colorHex = HabitColor.BLUE.hex,
                    chartType = HabitChartType.LINE_TARGET.name,
                    targetValue = 8,
                    unit = "glasses",
                    createdEpochDay = today.minusDays(45).toEpochDay(),
                    sortOrder = 3
                )
            )

            val guitarId = dao.insertHabit(
                HabitEntity(
                    title = "Guitar Practice",
                    subtitle = "Chords & scales",
                    iconKey = HabitIcon.MUSIC.key,
                    colorHex = HabitColor.YELLOW.hex,
                    chartType = HabitChartType.HEATMAP.name,
                    targetValue = 1,
                    unit = "",
                    createdEpochDay = today.minusDays(100).toEpochDay(),
                    sortOrder = 4
                )
            )

            for (daysAgo in 1..112) {
                val day = today.minusDays(daysAgo.toLong()).toEpochDay()
                if (random.nextFloat() < 0.72f) {
                    dao.upsertLog(HabitLogEntity(habitId = exerciseId, dateEpochDay = day, value = 1))
                }
                if (random.nextFloat() < 0.65f) {
                    dao.upsertLog(HabitLogEntity(habitId = meditationId, dateEpochDay = day, value = 1))
                }
                if (random.nextFloat() < 0.55f) {
                    dao.upsertLog(HabitLogEntity(habitId = guitarId, dateEpochDay = day, value = 1))
                }
            }

            // Guarantee a recent streak for visual appeal
            for (d in 0..3) {
                dao.upsertLog(
                    HabitLogEntity(
                        habitId = exerciseId,
                        dateEpochDay = today.minusDays(d.toLong()).toEpochDay(),
                        value = 1
                    )
                )
            }
            for (d in 1..2) {
                dao.upsertLog(
                    HabitLogEntity(
                        habitId = meditationId,
                        dateEpochDay = today.minusDays(d.toLong()).toEpochDay(),
                        value = 1
                    )
                )
            }

            // Bar & Line sample values for the past 14 days
            val readingSamples = listOf(18, 12, 20, 8, 15, 20, 4, 16, 20, 14, 10, 20, 15, 0)
            readingSamples.forEachIndexed { idx, value ->
                val day = today.minusDays((readingSamples.size - 1 - idx).toLong()).toEpochDay()
                if (value > 0) {
                    dao.upsertLog(HabitLogEntity(habitId = readingId, dateEpochDay = day, value = value))
                }
            }

            val waterSamples = listOf(6, 5, 6, 3, 6, 6, 5, 7, 4, 3, 3, 4, 8, 0)
            waterSamples.forEachIndexed { idx, value ->
                val day = today.minusDays((waterSamples.size - 1 - idx).toLong()).toEpochDay()
                if (value > 0) {
                    dao.upsertLog(HabitLogEntity(habitId = waterId, dateEpochDay = day, value = value))
                }
            }
        }
    }
}
