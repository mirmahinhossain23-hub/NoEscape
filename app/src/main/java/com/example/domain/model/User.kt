package com.example.domain.model

data class User(
    val uid: String,
    val email: String,
    val displayName: String?,
    val isAnonymous: Boolean,
    val dateCreated: Long
)
