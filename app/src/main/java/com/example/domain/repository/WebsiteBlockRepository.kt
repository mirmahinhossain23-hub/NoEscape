package com.example.domain.repository

import com.example.domain.model.BlockedWebsite
import kotlinx.coroutines.flow.Flow

interface WebsiteBlockRepository {
    fun getAllBlockedWebsites(): Flow<List<BlockedWebsite>>
    suspend fun saveWebsite(website: BlockedWebsite)
    suspend fun removeWebsite(website: BlockedWebsite)
    suspend fun isDomainBlocked(domain: String): Boolean
}
