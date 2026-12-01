package com.example.mindbridgeapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.mindbridgeapp.data.local.entity.WellnessRecommendationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecommendationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(recommendation: WellnessRecommendationEntity)

    @Update
    fun update(recommendation: WellnessRecommendationEntity)

    @Query("SELECT * FROM wellness_recommendations WHERE userId = :userId ORDER BY createdAt DESC")
    fun getRecommendationsForUser(userId: String): Flow<List<WellnessRecommendationEntity>>

    @Query("SELECT * FROM wellness_recommendations WHERE userId = :userId AND status = :status ORDER BY priority DESC, createdAt DESC")
    fun getRecommendationsByStatus(userId: String, status: String): Flow<List<WellnessRecommendationEntity>>

    @Query("SELECT * FROM wellness_recommendations WHERE ruleId = :ruleId AND relatedPeriodStart = :periodStart AND relatedPeriodEnd = :periodEnd LIMIT 1")
    fun getRecommendationByRuleAndPeriod(
        ruleId: String,
        periodStart: Long,
        periodEnd: Long
    ): WellnessRecommendationEntity?

    @Query("SELECT * FROM wellness_recommendations WHERE id = :id LIMIT 1")
    fun getRecommendationById(id: String): WellnessRecommendationEntity?
}
