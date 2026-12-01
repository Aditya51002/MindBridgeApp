package com.example.mindbridgeapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.mindbridgeapp.data.local.entity.JournalEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface JournalDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsert(entry: JournalEntryEntity)

    @Query("SELECT * FROM journal_entries WHERE userId = :userId AND isDeleted = 0 ORDER BY updatedAt DESC")
    fun getEntriesForUser(userId: String): Flow<List<JournalEntryEntity>>

    @Query("SELECT * FROM journal_entries WHERE id = :id AND userId = :userId LIMIT 1")
    fun getById(id: String, userId: String): JournalEntryEntity?

    @Query("UPDATE journal_entries SET isDeleted = 1, updatedAt = :updatedAt WHERE id = :id AND userId = :userId")
    fun softDelete(id: String, userId: String, updatedAt: Long)
}
