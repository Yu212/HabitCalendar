package com.yu212.habitcalendar.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CalendarDao {
    @Query("SELECT * FROM calendars ORDER BY createdAt ASC")
    fun getAll(): Flow<List<CalendarEntity>>

    @Insert
    suspend fun insert(calendar: CalendarEntity): Long

    @Query("DELETE FROM calendars WHERE id = :calendarId")
    suspend fun delete(calendarId: Long)
}
