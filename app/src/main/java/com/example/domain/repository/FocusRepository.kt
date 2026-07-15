package com.example.domain.repository

import com.example.domain.model.FocusSession
import kotlinx.coroutines.flow.Flow

interface FocusRepository {
    fun getAllSessions(): Flow<List<FocusSession>>
    fun getCompletedSessions(): Flow<List<FocusSession>>
    suspend fun getSessionById(id: String): FocusSession?
    suspend fun saveSession(session: FocusSession)
    suspend fun updateSession(session: FocusSession)
    suspend fun deleteSession(session: FocusSession)
}
