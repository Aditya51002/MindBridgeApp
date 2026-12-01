package com.example.mindbridgeapp.feature.mood.data.repository

import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.core.sync.RemoteMoodDto
import com.example.mindbridgeapp.core.sync.SyncRepository
import com.example.mindbridgeapp.data.local.dao.MoodDao
import com.example.mindbridgeapp.data.local.entity.MoodEntity
import com.example.mindbridgeapp.feature.mood.data.mapper.toDomain
import com.example.mindbridgeapp.feature.mood.domain.model.MoodEntryDomain
import com.example.mindbridgeapp.feature.mood.domain.model.MoodType
import com.example.mindbridgeapp.feature.mood.domain.repository.MoodRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MoodRepositoryImpl @Inject constructor(
    private val moodDao: MoodDao,
    private val syncRepository: SyncRepository,
    private val json: Json
) : MoodRepository {

    override fun getTodayMood(userId: String, localDate: String): Flow<MoodEntryDomain?> {
        return moodDao.getMoodForDate(userId, localDate).map { it?.toDomain() }
    }

    override fun getWeeklyMoods(
        userId: String,
        startDate: String,
        endDate: String
    ): Flow<List<MoodEntryDomain>> {
        return moodDao.getMoodsForDateRange(userId, startDate, endDate).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getMoodHistory(userId: String): Flow<List<MoodEntryDomain>> {
        return moodDao.getAllMoodsForUser(userId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getWeeklyCheckInCount(
        userId: String,
        startDate: String,
        endDate: String
    ): Flow<Int> {
        return moodDao.getCheckInCountForRange(userId, startDate, endDate)
    }

    override suspend fun saveOrUpdateMood(
        userId: String,
        mood: MoodType,
        intensity: Int,
        note: String?,
        localDate: String
    ): Result<MoodEntryDomain> {
        return try {
            val now = System.currentTimeMillis()
            val existing = moodDao.getMoodForDateDirect(userId, localDate)

            val entityToSave = if (existing != null) {
                existing.copy(
                    mood = mood.name,
                    intensity = intensity.coerceIn(1, 5),
                    note = note?.trim(),
                    updatedAt = now
                )
            } else {
                MoodEntity(
                    id = UUID.randomUUID().toString(),
                    userId = userId,
                    mood = mood.name,
                    intensity = intensity.coerceIn(1, 5),
                    note = note?.trim(),
                    createdAt = now,
                    updatedAt = now,
                    localDate = localDate
                )
            }

            moodDao.insertOrUpdate(entityToSave)
            val dto = RemoteMoodDto(
                id = entityToSave.id,
                mood = entityToSave.mood,
                intensity = entityToSave.intensity,
                note = entityToSave.note,
                localDate = entityToSave.localDate,
                createdAt = entityToSave.createdAt,
                updatedAt = entityToSave.updatedAt
            )
            syncRepository.enqueueChange(
                userId = userId,
                entityType = "MOOD",
                entityId = entityToSave.id,
                operation = if (existing != null) "UPDATE" else "CREATE",
                payloadJson = json.encodeToString(dto),
                clientUpdatedAt = now
            )
            Result.Success(entityToSave.toDomain())
        } catch (e: Exception) {
            Result.Error(e, "Failed to save mood entry: ${e.message}")
        }
    }
}
