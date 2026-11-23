package com.example.mindbridgeapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.mindbridgeapp.data.local.entity.MoodEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MoodDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrUpdate(entry: MoodEntity)

    @Query("SELECT * FROM mood_entries WHERE userId = :userId AND localDate = :localDate LIMIT 1")
    fun getMoodForDate(userId: String, localDate: String): Flow<MoodEntity?>

    @Query("SELECT * FROM mood_entries WHERE userId = :userId AND localDate = :localDate LIMIT 1")
    fun getMoodForDateDirect(userId: String, localDate: String): MoodEntity?

    @Query("SELECT * FROM mood_entries WHERE userId = :userId AND localDate >= :startDate AND localDate <= :endDate ORDER BY localDate ASC")
    fun getMoodsForDateRange(userId: String, startDate: String, endDate: String): Flow<List<MoodEntity>>

    @Query("SELECT * FROM mood_entries WHERE userId = :userId ORDER BY localDate DESC, createdAt DESC")
    fun getAllMoodsForUser(userId: String): Flow<List<MoodEntity>>

    @Query("SELECT COUNT(*) FROM mood_entries WHERE userId = :userId AND localDate >= :startDate AND localDate <= :endDate")
    fun getCheckInCountForRange(userId: String, startDate: String, endDate: String): Flow<Int>
}
