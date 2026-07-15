package com.example.data.repository

import com.example.core.database.GuardianRequestDao
import com.example.core.database.GuardianRequestEntity
import com.example.core.util.SecurityUtils
import com.example.domain.model.GuardianRequest
import com.example.domain.repository.GuardianRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

class GuardianRepositoryImpl(
    private val guardianRequestDao: GuardianRequestDao
) : GuardianRepository {

    override fun getAllRequests(): Flow<List<GuardianRequest>> {
        return guardianRequestDao.getAllRequests().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getRequestById(id: String): GuardianRequest? {
        return guardianRequestDao.getRequestById(id)?.toDomain()
    }

    override suspend fun createRequest(request: GuardianRequest) {
        guardianRequestDao.insertRequest(request.toEntity())
    }

    override suspend fun updateRequestStatus(id: String, status: String) {
        val existing = guardianRequestDao.getRequestById(id)
        if (existing != null) {
            guardianRequestDao.insertRequest(existing.copy(status = status))
        }
    }

    override suspend fun verifyAndApplyBypassToken(token: String, targetPackage: String): Boolean {
        // Find if we have a request matching this token in local database
        val allRequests = guardianRequestDao.getAllRequests().firstOrNull() ?: emptyList()
        val match = allRequests.find { it.token.trim().uppercase() == token.trim().uppercase() }
        
        if (match != null) {
            // Validate the token cryptographically
            val isValid = SecurityUtils.validateBypassToken(
                token = token,
                userId = match.userId,
                deviceId = match.deviceId,
                targetApp = match.requestedApp,
                durationMinutes = match.durationMinutes,
                timestamp = match.timestamp
            )
            
            if (isValid && match.requestedApp == targetPackage) {
                // Update status in local database
                guardianRequestDao.insertRequest(match.copy(status = "APPROVED"))
                return true
            } else if (!isValid) {
                // Mark as expired if failed
                guardianRequestDao.insertRequest(match.copy(status = "EXPIRED"))
            }
        }
        
        return false
    }

    private fun GuardianRequestEntity.toDomain() = GuardianRequest(
        id = id,
        timestamp = timestamp,
        reason = reason,
        requestedApp = requestedApp,
        durationMinutes = durationMinutes,
        token = token,
        status = status,
        deviceId = deviceId,
        userId = userId
    )

    private fun GuardianRequest.toEntity() = GuardianRequestEntity(
        id = id,
        timestamp = timestamp,
        reason = reason,
        requestedApp = requestedApp,
        durationMinutes = durationMinutes,
        token = token,
        status = status,
        deviceId = deviceId,
        userId = userId,
        syncedWithCloud = false
    )
}
