package com.yu212.habitcalendar.ui

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

private const val DAYS_IN_WEEK = 7
private const val WEEKS_IN_GRID = 6

fun generateMonthGrid(month: YearMonth): List<CalendarCell> {
    val firstDay = month.atDay(1)
    val offset = sunStartOffset(firstDay.dayOfWeek)
    val gridStart = firstDay.minusDays(offset.toLong())
    return (0 until DAYS_IN_WEEK * WEEKS_IN_GRID).map { index ->
        val date = gridStart.plusDays(index.toLong())
        CalendarCell(date = date, inMonth = date.month == month.month)
    }
}

fun sunStartOffset(dayOfWeek: DayOfWeek): Int {
    return dayOfWeek.value % 7
}

data class CalendarCell(
    val date: LocalDate,
    val inMonth: Boolean
)
