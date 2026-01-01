package com.yu212.habitcalendar.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class HabitRepository(
    private val calendarDao: CalendarDao,
    private val completionDao: CompletionDao,
    private val settingsRepository: SettingsRepository
) {
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun calendars(): Flow<List<CalendarEntity>> = calendarDao.getAll()

    fun selectedCalendarId(): Flow<Long?> = settingsRepository.selectedCalendarId

    suspend fun ensureDefaultCalendarIfEmpty() {
        val calendars = calendarDao.getAll().firstOrNull().orEmpty()
        if (calendars.isEmpty()) {
            val id = calendarDao.insert(
                CalendarEntity(name = "Habit", createdAt = System.currentTimeMillis())
            )
            settingsRepository.setSelectedCalendarId(id)
        } else {
            val selected = settingsRepository.selectedCalendarId.firstOrNull()
            if (selected == null || calendars.none { it.id == selected }) {
                settingsRepository.setSelectedCalendarId(calendars.first().id)
            }
        }
    }

    suspend fun addCalendar(name: String): Long {
        val id = calendarDao.insert(
            CalendarEntity(name = name, createdAt = System.currentTimeMillis())
        )
        settingsRepository.setSelectedCalendarId(id)
        return id
    }

    suspend fun deleteCalendar(calendarId: Long) {
        completionDao.deleteByCalendar(calendarId)
        calendarDao.delete(calendarId)
        val calendars = calendarDao.getAll().firstOrNull().orEmpty()
        val selected = settingsRepository.selectedCalendarId.firstOrNull()
        if (selected == calendarId) {
            val nextId = calendars.firstOrNull()?.id
            if (nextId != null) {
                settingsRepository.setSelectedCalendarId(nextId)
            } else {
                settingsRepository.clearSelectedCalendarId()
            }
        }
    }

    suspend fun setSelectedCalendarId(calendarId: Long) {
        settingsRepository.setSelectedCalendarId(calendarId)
    }

    fun completionsInRange(
        calendarId: Long,
        start: LocalDate,
        end: LocalDate
    ): Flow<List<CompletionEntity>> {
        return completionDao.getInRange(
            calendarId,
            start.format(dateFormatter),
            end.format(dateFormatter)
        )
    }

    suspend fun completionsInRangeOnce(
        calendarId: Long,
        start: LocalDate,
        end: LocalDate
    ): List<CompletionEntity> {
        return completionDao.getInRangeOnce(
            calendarId,
            start.format(dateFormatter),
            end.format(dateFormatter)
        )
    }

    suspend fun toggleCompletion(calendarId: Long, date: LocalDate) {
        withContext(Dispatchers.IO) {
            val dateString = date.format(dateFormatter)
            val existing = completionDao.getByDate(calendarId, dateString)
            if (existing == null) {
                completionDao.insert(CompletionEntity(calendarId = calendarId, date = dateString))
            } else {
                completionDao.delete(calendarId, dateString)
            }
        }
    }
}
