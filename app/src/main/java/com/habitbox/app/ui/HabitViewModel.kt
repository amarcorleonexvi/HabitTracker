package com.habitbox.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.habitbox.app.data.HabitChartType
import com.habitbox.app.data.HabitColor
import com.habitbox.app.data.HabitEntity
import com.habitbox.app.data.HabitIcon
import com.habitbox.app.data.HabitRepository
import com.habitbox.app.data.HabitWithLogs
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class HomeViewMode {
    CARDS,       // Image 2: Full-width vibrant HabitBox cards
    DASHBOARD    // Image 1: Compact 2-column quick cards + Completed today + Streak charts
}

class HabitViewModel(private val repository: HabitRepository) : ViewModel() {

    val habits: StateFlow<List<HabitWithLogs>> = repository.observeHabits()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _viewMode = MutableStateFlow(HomeViewMode.CARDS)
    val viewMode: StateFlow<HomeViewMode> = _viewMode.asStateFlow()

    fun toggleViewMode() {
        _viewMode.value = if (_viewMode.value == HomeViewMode.CARDS) {
            HomeViewMode.DASHBOARD
        } else {
            HomeViewMode.CARDS
        }
    }

    fun observeHabit(habitId: Long): Flow<HabitWithLogs?> =
        repository.observeHabit(habitId)

    fun toggleBooleanHabit(habit: HabitWithLogs, date: LocalDate = LocalDate.now()) {
        viewModelScope.launch {
            repository.toggleBooleanHabit(habit, date)
        }
    }

    fun setHabitValue(habitId: Long, date: LocalDate, value: Int) {
        viewModelScope.launch {
            repository.setHabitValue(habitId, date, value)
        }
    }

    fun addHabit(
        title: String,
        subtitle: String,
        icon: HabitIcon,
        color: HabitColor,
        chartType: HabitChartType,
        targetValue: Int,
        unit: String
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.addHabit(title, subtitle, icon, color, chartType, targetValue, unit)
        }
    }

    fun updateHabit(habit: HabitEntity) {
        viewModelScope.launch {
            repository.updateHabit(habit)
        }
    }

    fun deleteHabit(habit: HabitEntity) {
        viewModelScope.launch {
            repository.deleteHabit(habit)
        }
    }

    class Factory(private val repository: HabitRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HabitViewModel(repository) as T
        }
    }
}
