package com.example.domain.model

data class BlockedApp(
    val packageName: String,
    val appName: String,
    val isBlocked: Boolean,
    val category: String
)
