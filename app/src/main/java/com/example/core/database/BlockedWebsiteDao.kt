package com.example.core.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockedWebsiteDao {
    @Query("SELECT * FROM blocked_websites ORDER BY dateAdded DESC")
    fun getAllBlockedWebsites(): Flow<List<BlockedWebsiteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWebsite(website: BlockedWebsiteEntity)

    @Delete
    suspend fun deleteWebsite(website: BlockedWebsiteEntity)

    @Query("SELECT COUNT(*) FROM blocked_websites WHERE domain = :domain")
    suspend fun isDomainBlocked(domain: String): Int
}
