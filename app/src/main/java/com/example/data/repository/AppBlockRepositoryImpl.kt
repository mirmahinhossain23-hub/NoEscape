package com.example.data.repository

import com.example.core.database.BlockedAppDao
import com.example.core.database.BlockedAppEntity
import com.example.domain.model.BlockedApp
import com.example.domain.repository.AppBlockRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AppBlockRepositoryImpl(
    private val blockedAppDao: BlockedAppDao
) : AppBlockRepository {

    override fun getAllBlockedApps(): Flow<List<BlockedApp>> {
        return blockedAppDao.getAllBlockedApps().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getActiveBlockedApps(): Flow<List<BlockedApp>> {
        return blockedAppDao.getActiveBlockedApps().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getActiveBlockedPackages(): List<String> {
        return blockedAppDao.getActiveBlockedPackages()
    }

    override suspend fun saveApp(app: BlockedApp) {
        blockedAppDao.insertOrUpdateApp(app.toEntity())
    }

    override suspend fun saveApps(apps: List<BlockedApp>) {
        blockedAppDao.insertApps(apps.map { it.toEntity() })
    }

    override suspend fun setBlockedStatus(packageName: String, isBlocked: Boolean) {
        blockedAppDao.updateBlockStatus(packageName, isBlocked)
    }

    override suspend fun removeApp(app: BlockedApp) {
        blockedAppDao.deleteApp(app.toEntity())
    }

    private fun BlockedAppEntity.toDomain() = BlockedApp(
        packageName = packageName,
        appName = appName,
        isBlocked = isBlocked,
        category = category
    )

    private fun BlockedApp.toEntity() = BlockedAppEntity(
        packageName = packageName,
        appName = appName,
        isBlocked = isBlocked,
        category = category
    )
}
