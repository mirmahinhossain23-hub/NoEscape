package com.example.domain.model

data class FocusSession(
    val id: String,
    val startTime: Long,
    val endTime: Long,
    val durationMinutes: Int,
    val completed: Boolean,
    val type: String, // "pomodoro", "study", "custom"
    val notes: String
)
