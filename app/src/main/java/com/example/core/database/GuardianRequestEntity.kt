package com.example.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "guardian_requests")
data class GuardianRequestEntity(
    @PrimaryKey val id: String,
    val timestamp: Long,
    val reason: String,
    val requestedApp: String,
    val durationMinutes: Int,
    val token: String, // Cryptographically generated token
    val status: String, // "PENDING", "APPROVED", "REJECTED", "EXPIRED"
    val deviceId: String,
    val userId: String,
    val syncedWithCloud: Boolean = false
)
