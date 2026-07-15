package com.example.data.repository

import com.example.core.database.FocusSessionDao
import com.example.core.database.FocusSessionEntity
import com.example.domain.model.FocusSession
import com.example.domain.repository.FocusRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FocusRepositoryImpl(
    private val focusSessionDao: FocusSessionDao
) : FocusRepository {

    override fun getAllSessions(): Flow<List<FocusSession>> {
        return focusSessionDao.getAllSessions().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getCompletedSessions(): Flow<List<FocusSession>> {
        return focusSessionDao.getCompletedSessions().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getSessionById(id: String): FocusSession? {
        return focusSessionDao.getSessionById(id)?.toDomain()
    }

    override suspend fun saveSession(session: FocusSession) {
        focusSessionDao.insertSession(session.toEntity())
    }

    override suspend fun updateSession(session: FocusSession) {
        focusSessionDao.updateSession(session.toEntity())
    }

    override suspend fun deleteSession(session: FocusSession) {
        focusSessionDao.deleteSession(session.toEntity())
    }

    private fun FocusSessionEntity.toDomain() = FocusSession(
        id = id,
        startTime = startTime,
        endTime = endTime,
        durationMinutes = durationMinutes,
        completed = completed,
        type = type,
        notes = notes
    )

    private fun FocusSession.toEntity() = FocusSessionEntity(
        id = id,
        startTime = startTime,
        endTime = endTime,
        durationMinutes = durationMinutes,
        completed = completed,
        type = type,
        notes = notes,
        syncedWithCloud = false
    )
}
