package com.example.mindbridgeapp.feature.mood.domain.usecase

import com.example.mindbridgeapp.core.common.DateUtils
import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.feature.mood.domain.model.MoodEntryDomain
import com.example.mindbridgeapp.feature.mood.domain.model.MoodType
import com.example.mindbridgeapp.feature.mood.domain.repository.MoodRepository
import javax.inject.Inject

class SaveMoodCheckInUseCase @Inject constructor(
    private val moodRepository: MoodRepository
) {
    suspend operator fun invoke(
        userId: String,
        mood: MoodType,
        intensity: Int,
        note: String?,
        localDate: String = DateUtils.getTodayLocalDate()
    ): Result<MoodEntryDomain> {
        if (userId.isBlank()) {
            return Result.Error(message = "User must be authenticated to save check-in.")
        }
        val clampedIntensity = intensity.coerceIn(1, 5)
        return moodRepository.saveOrUpdateMood(userId, mood, clampedIntensity, note, localDate)
    }
}
