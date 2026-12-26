package com.habitbox.app.data

import android.content.Context
import org.json.JSONObject
import java.time.DayOfWeek
import java.time.LocalDate

/**
 * Stores per-habit notes:
 * 1. Permanent note (stays every day until user edits/deletes it)
 * 2. Day-of-week schedule note (e.g. Monday = "Upper", Tuesday = "Lower", repeats every week)
 * 3. Specific date note (only for that exact yyyy-MM-dd date)
 */
class HabitNotesStore(context: Context) {
    private val prefs = context.getSharedPreferences("habit_notes_prefs", Context.MODE_PRIVATE)

    fun getPermanentNote(habitId: Long): String =
        prefs.getString("perm_$habitId", "") ?: ""

    fun setPermanentNote(habitId: Long, note: String) {
        prefs.edit().putString("perm_$habitId", note.trim()).apply()
    }

    fun getWeekdayNote(habitId: Long, dayOfWeek: DayOfWeek): String {
        val raw = prefs.getString("wk_$habitId", "{}") ?: "{}"
        return runCatching { JSONObject(raw).optString(dayOfWeek.name, "") }.getOrDefault("")
    }

    fun setWeekdayNote(habitId: Long, dayOfWeek: DayOfWeek, note: String) {
        val raw = prefs.getString("wk_$habitId", "{}") ?: "{}"
        val obj = runCatching { JSONObject(raw) }.getOrDefault(JSONObject())
        if (note.isBlank()) obj.remove(dayOfWeek.name) else obj.put(dayOfWeek.name, note.trim())
        prefs.edit().putString("wk_$habitId", obj.toString()).apply()
    }

    fun getDateNote(habitId: Long, date: LocalDate): String {
        val raw = prefs.getString("dt_$habitId", "{}") ?: "{}"
        return runCatching { JSONObject(raw).optString(date.toString(), "") }.getOrDefault("")
    }

    fun setDateNote(habitId: Long, date: LocalDate, note: String) {
        val raw = prefs.getString("dt_$habitId", "{}") ?: "{}"
        val obj = runCatching { JSONObject(raw) }.getOrDefault(JSONObject())
        if (note.isBlank()) obj.remove(date.toString()) else obj.put(date.toString(), note.trim())
        prefs.edit().putString("dt_$habitId", obj.toString()).apply()
    }
}
