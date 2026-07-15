package com.example.data.repository

import com.example.core.database.BlockedWebsiteDao
import com.example.core.database.BlockedWebsiteEntity
import com.example.domain.model.BlockedWebsite
import com.example.domain.repository.WebsiteBlockRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WebsiteBlockRepositoryImpl(
    private val blockedWebsiteDao: BlockedWebsiteDao
) : WebsiteBlockRepository {

    override fun getAllBlockedWebsites(): Flow<List<BlockedWebsite>> {
        return blockedWebsiteDao.getAllBlockedWebsites().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun saveWebsite(website: BlockedWebsite) {
        blockedWebsiteDao.insertWebsite(website.toEntity())
    }

    override suspend fun removeWebsite(website: BlockedWebsite) {
        blockedWebsiteDao.deleteWebsite(website.toEntity())
    }

    override suspend fun isDomainBlocked(domain: String): Boolean {
        return blockedWebsiteDao.isDomainBlocked(domain) > 0
    }

    private fun BlockedWebsiteEntity.toDomain() = BlockedWebsite(
        domain = domain,
        isAdult = isAdult,
        isCustomBlocked = isCustomBlocked,
        dateAdded = dateAdded
    )

    private fun BlockedWebsite.toEntity() = BlockedWebsiteEntity(
        domain = domain,
        isAdult = isAdult,
        isCustomBlocked = isCustomBlocked,
        dateAdded = dateAdded
    )
}
