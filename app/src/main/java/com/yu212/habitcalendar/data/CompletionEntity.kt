package com.yu212.habitcalendar.data

import androidx.room.Entity

@Entity(
    tableName = "completions",
    primaryKeys = ["calendarId", "date"]
)
data class CompletionEntity(
    val calendarId: Long,
    val date: String
)
