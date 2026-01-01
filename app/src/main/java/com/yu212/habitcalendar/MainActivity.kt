package com.yu212.habitcalendar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yu212.habitcalendar.ui.HabitApp
import com.yu212.habitcalendar.ui.HabitViewModel
import com.yu212.habitcalendar.ui.HabitViewModelFactory
import com.yu212.habitcalendar.ui.theme.HabitCalendarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HabitCalendarTheme {
                val viewModel: HabitViewModel = viewModel(factory = HabitViewModelFactory(this))
                LaunchedEffect(Unit) {
                    viewModel.ensureDefaultCalendar()
                }
                HabitApp(viewModel = viewModel)
            }
        }
    }
}
