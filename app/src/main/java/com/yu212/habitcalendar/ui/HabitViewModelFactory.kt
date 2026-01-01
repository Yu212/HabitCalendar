package com.yu212.habitcalendar.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.yu212.habitcalendar.data.AppDatabase
import com.yu212.habitcalendar.data.HabitRepository
import com.yu212.habitcalendar.data.SettingsRepository

class HabitViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HabitViewModel::class.java)) {
            val database = AppDatabase.getInstance(context)
            val repository = HabitRepository(
                database.calendarDao(),
                database.completionDao(),
                SettingsRepository(context)
            )
            return HabitViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
