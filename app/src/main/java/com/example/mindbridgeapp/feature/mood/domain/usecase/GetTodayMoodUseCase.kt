package com.example.mindbridgeapp.feature.mood.domain.usecase

import com.example.mindbridgeapp.core.common.DateUtils
import com.example.mindbridgeapp.feature.mood.domain.model.MoodEntryDomain
import com.example.mindbridgeapp.feature.mood.domain.repository.MoodRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTodayMoodUseCase @Inject constructor(
    private val moodRepository: MoodRepository
) {
    operator fun invoke(
        userId: String,
        localDate: String = DateUtils.getTodayLocalDate()
    ): Flow<MoodEntryDomain?> {
        return moodRepository.getTodayMood(userId, localDate)
    }
}
