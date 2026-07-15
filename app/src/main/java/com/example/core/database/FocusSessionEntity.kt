package com.example.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey val id: String,
    val startTime: Long,
    val endTime: Long,
    val durationMinutes: Int,
    val completed: Boolean,
    val type: String, // "pomodoro", "study", "custom"
    val notes: String,
    val syncedWithCloud: Boolean = false
)
