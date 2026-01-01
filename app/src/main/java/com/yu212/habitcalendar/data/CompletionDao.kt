package com.yu212.habitcalendar.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CompletionDao {
    @Query(
        "SELECT * FROM completions " +
            "WHERE calendarId = :calendarId " +
            "AND date BETWEEN :startDate AND :endDate"
    )
    fun getInRange(
        calendarId: Long,
        startDate: String,
        endDate: String
    ): Flow<List<CompletionEntity>>

    @Query(
        "SELECT * FROM completions " +
            "WHERE calendarId = :calendarId " +
            "AND date BETWEEN :startDate AND :endDate"
    )
    suspend fun getInRangeOnce(
        calendarId: Long,
        startDate: String,
        endDate: String
    ): List<CompletionEntity>

    @Query(
        "SELECT * FROM completions " +
            "WHERE calendarId = :calendarId AND date = :date"
    )
    suspend fun getByDate(calendarId: Long, date: String): CompletionEntity?

    @Insert
    suspend fun insert(completion: CompletionEntity)

    @Query("DELETE FROM completions WHERE calendarId = :calendarId AND date = :date")
    suspend fun delete(calendarId: Long, date: String)

    @Query("DELETE FROM completions WHERE calendarId = :calendarId")
    suspend fun deleteByCalendar(calendarId: Long)
}
