package com.example.mindbridgeapp.feature.mood.domain.usecase

import com.example.mindbridgeapp.feature.mood.domain.model.MoodEntryDomain
import com.example.mindbridgeapp.feature.mood.domain.repository.MoodRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMoodHistoryUseCase @Inject constructor(
    private val moodRepository: MoodRepository
) {
    operator fun invoke(userId: String): Flow<List<MoodEntryDomain>> {
        return moodRepository.getMoodHistory(userId)
    }
}
