package com.yu212.habitcalendar.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yu212.habitcalendar.data.CalendarEntity
import com.yu212.habitcalendar.data.CompletionEntity
import com.yu212.habitcalendar.data.HabitRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.Year
import java.time.YearMonth

class HabitViewModel(private val repository: HabitRepository) : ViewModel() {
    private val visibleMonthState = kotlinx.coroutines.flow.MutableStateFlow(YearMonth.now())

    val visibleMonth: StateFlow<YearMonth> = visibleMonthState

    val calendars: StateFlow<List<CalendarEntity>> = repository
        .calendars()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val selectedCalendarId: StateFlow<Long?> = repository
        .selectedCalendarId()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val selectedCalendar: StateFlow<CalendarEntity?> = combine(
        calendars,
        selectedCalendarId
    ) { items, selectedId ->
        items.firstOrNull { it.id == selectedId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val gridCompletions: StateFlow<Set<LocalDate>> = combine(
        selectedCalendarId.filterNotNull(),
        visibleMonth
    ) { calendarId, month ->
        val grid = generateMonthGrid(month)
        repository.completionsInRange(
            calendarId,
            grid.first().date,
            grid.last().date
        )
    }.flatMapLatestToSet(viewModelScope)

    val monthCompletionCount: StateFlow<Int> = combine(
        selectedCalendarId.filterNotNull(),
        visibleMonth
    ) { calendarId, month ->
        repository.completionsInRange(
            calendarId,
            month.atDay(1),
            month.atEndOfMonth()
        )
    }.flatMapLatestToCount(viewModelScope)

    val yearCompletionCount: StateFlow<Int> = combine(
        selectedCalendarId.filterNotNull(),
        visibleMonth
    ) { calendarId, month ->
        val year = month.year
        repository.completionsInRange(
            calendarId,
            LocalDate.of(year, 1, 1),
            LocalDate.of(year, 12, 31)
        )
    }.flatMapLatestToCount(viewModelScope)

    fun ensureDefaultCalendar() {
        viewModelScope.launch { repository.ensureDefaultCalendarIfEmpty() }
    }

    fun selectCalendar(id: Long) {
        viewModelScope.launch { repository.setSelectedCalendarId(id) }
    }

    fun addCalendar(name: String) {
        viewModelScope.launch { repository.addCalendar(name.trim()) }
    }

    fun deleteCalendar(id: Long) {
        viewModelScope.launch { repository.deleteCalendar(id) }
    }

    fun toggleCompletion(date: LocalDate) {
        val calendarId = selectedCalendarId.value ?: return
        viewModelScope.launch { repository.toggleCompletion(calendarId, date) }
    }

    fun completionsInRangeFlow(
        calendarId: Long,
        start: LocalDate,
        end: LocalDate
    ): kotlinx.coroutines.flow.Flow<List<CompletionEntity>> {
        return repository.completionsInRange(calendarId, start, end)
    }

    fun moveMonth(delta: Long) {
        visibleMonthState.value = visibleMonthState.value.plusMonths(delta)
    }

    fun setVisibleMonth(month: YearMonth) {
        visibleMonthState.value = month
    }

    fun yearDayCount(): Int {
        val year = visibleMonthState.value.year
        return if (Year.isLeap(year.toLong())) 366 else 365
    }
}

private fun kotlinx.coroutines.flow.Flow<kotlinx.coroutines.flow.Flow<List<com.yu212.habitcalendar.data.CompletionEntity>>>.flatMapLatestToSet(
    scope: CoroutineScope
): StateFlow<Set<LocalDate>> {
    return flatMapLatest { flow ->
        flow.map { list -> list.map { LocalDate.parse(it.date) }.toSet() }
    }.stateIn(scope, SharingStarted.WhileSubscribed(5_000), emptySet())
}

private fun kotlinx.coroutines.flow.Flow<kotlinx.coroutines.flow.Flow<List<com.yu212.habitcalendar.data.CompletionEntity>>>.flatMapLatestToCount(
    scope: CoroutineScope
): StateFlow<Int> {
    return flatMapLatest { flow ->
        flow.map { list -> list.size }
    }.stateIn(scope, SharingStarted.WhileSubscribed(5_000), 0)
}
