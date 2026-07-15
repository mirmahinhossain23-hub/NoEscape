package com.example.domain.model

data class GuardianRequest(
    val id: String,
    val timestamp: Long,
    val reason: String,
    val requestedApp: String,
    val durationMinutes: Int,
    val token: String,
    val status: String, // "PENDING", "APPROVED", "REJECTED", "EXPIRED"
    val deviceId: String,
    val userId: String
)
