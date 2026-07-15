package com.example.core.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GuardianRequestDao {
    @Query("SELECT * FROM guardian_requests ORDER BY timestamp DESC")
    fun getAllRequests(): Flow<List<GuardianRequestEntity>>

    @Query("SELECT * FROM guardian_requests WHERE id = :id")
    suspend fun getRequestById(id: String): GuardianRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: GuardianRequestEntity)

    @Update
    suspend fun updateRequest(request: GuardianRequestEntity)

    @Query("SELECT * FROM guardian_requests WHERE syncedWithCloud = 0")
    suspend fun getUnsyncedRequests(): List<GuardianRequestEntity>
}
