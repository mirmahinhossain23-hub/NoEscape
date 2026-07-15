package com.example.domain.repository

import com.example.domain.model.BlockedApp
import kotlinx.coroutines.flow.Flow

interface AppBlockRepository {
    fun getAllBlockedApps(): Flow<List<BlockedApp>>
    fun getActiveBlockedApps(): Flow<List<BlockedApp>>
    suspend fun getActiveBlockedPackages(): List<String>
    suspend fun saveApp(app: BlockedApp)
    suspend fun saveApps(apps: List<BlockedApp>)
    suspend fun setBlockedStatus(packageName: String, isBlocked: Boolean)
    suspend fun removeApp(app: BlockedApp)
}
