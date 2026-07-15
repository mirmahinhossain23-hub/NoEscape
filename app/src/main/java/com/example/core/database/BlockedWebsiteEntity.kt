package com.example.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blocked_websites")
data class BlockedWebsiteEntity(
    @PrimaryKey val domain: String,
    val isAdult: Boolean,
    val isCustomBlocked: Boolean,
    val dateAdded: Long
)
