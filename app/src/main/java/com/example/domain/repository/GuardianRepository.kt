package com.example.domain.repository

import com.example.domain.model.GuardianRequest
import kotlinx.coroutines.flow.Flow

interface GuardianRepository {
    fun getAllRequests(): Flow<List<GuardianRequest>>
    suspend fun getRequestById(id: String): GuardianRequest?
    suspend fun createRequest(request: GuardianRequest)
    suspend fun updateRequestStatus(id: String, status: String)
    suspend fun verifyAndApplyBypassToken(token: String, targetPackage: String): Boolean
}
