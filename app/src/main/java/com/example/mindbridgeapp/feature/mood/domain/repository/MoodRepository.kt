package com.example.mindbridgeapp.feature.mood.domain.repository

import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.feature.mood.domain.model.MoodEntryDomain
import com.example.mindbridgeapp.feature.mood.domain.model.MoodType
import kotlinx.coroutines.flow.Flow

interface MoodRepository {
    fun getTodayMood(userId: String, localDate: String): Flow<MoodEntryDomain?>
    fun getWeeklyMoods(userId: String, startDate: String, endDate: String): Flow<List<MoodEntryDomain>>
    fun getMoodHistory(userId: String): Flow<List<MoodEntryDomain>>
    fun getWeeklyCheckInCount(userId: String, startDate: String, endDate: String): Flow<Int>
    suspend fun saveOrUpdateMood(
        userId: String,
        mood: MoodType,
        intensity: Int,
        note: String?,
        localDate: String
    ): Result<MoodEntryDomain>
}
