package com.habitbox.app

import android.app.Application
import com.habitbox.app.data.HabitDatabase
import com.habitbox.app.data.HabitRepository

class HabitBoxApplication : Application() {
    val database: HabitDatabase by lazy { HabitDatabase.getInstance(this) }
    val repository: HabitRepository by lazy { HabitRepository(this, database.habitDao()) }
}
