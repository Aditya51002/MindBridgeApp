package com.example.mindbridgeapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.mindbridgeapp.data.local.entity.PendingSyncEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PendingSyncDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsert(item: PendingSyncEntity)

    @Query("SELECT * FROM pending_sync_outbox WHERE userId = :userId AND status IN ('PENDING', 'SYNC_FAILED') ORDER BY createdAt ASC")
    fun getPendingForUser(userId: String): List<PendingSyncEntity>

    @Query("SELECT COUNT(*) FROM pending_sync_outbox WHERE userId = :userId AND status IN ('PENDING', 'SYNC_FAILED')")
    fun observePendingCount(userId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM pending_sync_outbox WHERE userId = :userId AND status = 'SYNC_FAILED'")
    fun observeFailedCount(userId: String): Flow<Int>

    @Query("UPDATE pending_sync_outbox SET status = 'SYNCED', lastError = NULL WHERE id IN (:ids)")
    fun markSynced(ids: List<String>)

    @Query("UPDATE pending_sync_outbox SET status = 'SYNC_FAILED', retryCount = retryCount + 1, lastError = :error WHERE id = :id")
    fun markFailed(id: String, error: String?)

    @Query("DELETE FROM pending_sync_outbox WHERE status = 'SYNCED' AND createdAt < :olderThanMillis")
    fun pruneSynced(olderThanMillis: Long)
}
