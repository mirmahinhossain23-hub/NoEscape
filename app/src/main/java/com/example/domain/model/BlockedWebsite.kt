package com.example.domain.model

data class BlockedWebsite(
    val domain: String,
    val isAdult: Boolean,
    val isCustomBlocked: Boolean,
    val dateAdded: Long
)
