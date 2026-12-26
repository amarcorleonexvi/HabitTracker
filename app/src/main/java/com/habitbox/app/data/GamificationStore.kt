package com.habitbox.app.data

import android.content.Context
import java.time.LocalDate
import kotlin.random.Random

data class RewardResult(
    val baseXp: Int,
    val bonusXp: Int,
    val message: String
)

/**
 * Balanced, healthy habit motivation system:
 * - XP & Level progression (no toxic leaderboard)
 * - Occasional surprise bonus XP on check-in (Variable Reward, earned only)
 * - Streak Freeze tokens (healthy Loss Aversion protection)
 * - Supportive status messages with natural stopping point
 */
class GamificationStore(context: Context) {
    private val prefs = context.getSharedPreferences("habit_gamification_prefs", Context.MODE_PRIVATE)

    fun getTotalXp(): Int = prefs.getInt("total_xp", 0)

    fun getLevel(): Int = (getTotalXp() / 100) + 1

    fun getLevelProgress(): Float = (getTotalXp() % 100) / 100f

    fun getFreezeCount(): Int = prefs.getInt("freeze_count", 2)

    fun isFrozenToday(today: LocalDate = LocalDate.now()): Boolean =
        prefs.getString("frozen_date", "") == today.toString()

    fun useFreezeToday(today: LocalDate = LocalDate.now()): Boolean {
        val count = getFreezeCount()
        if (count <= 0 || isFrozenToday(today)) return false
        prefs.edit()
            .putInt("freeze_count", count - 1)
            .putString("frozen_date", today.toString())
            .apply()
        return true
    }

    fun awardCheckIn(): RewardResult {
        val base = 10
        val roll = Random.nextInt(100)
        val bonus = when {
            roll < 15 -> 15
            roll < 35 -> 5
            else -> 0
        }
        val newTotal = getTotalXp() + base + bonus
        prefs.edit().putInt("total_xp", newTotal).apply()

        val msg = when {
            bonus >= 15 -> "Bonus Kejutan +15 XP! Konsistensimu luar biasa."
            bonus > 0 -> "Bonus +$bonus XP! Teruskan langkah kecilmu."
            else -> "+10 XP! Satu langkah lebih dekat ke targetmu."
        }
        return RewardResult(base, bonus, msg)
    }
}
