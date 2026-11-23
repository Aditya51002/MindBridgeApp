package com.example.mindbridgeapp.feature.mood.domain.usecase

import com.example.mindbridgeapp.core.common.DateUtils
import com.example.mindbridgeapp.feature.mood.domain.model.MoodEntryDomain
import com.example.mindbridgeapp.feature.mood.domain.repository.MoodRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

data class WeeklyMoodOverview(
    val dayEntries: List<DayMoodItem>,
    val checkInCount: Int
)

data class DayMoodItem(
    val dayLabel: String,
    val dateStr: String,
    val moodEntry: MoodEntryDomain?
)

class GetWeeklyMoodOverviewUseCase @Inject constructor(
    private val moodRepository: MoodRepository
) {
    operator fun invoke(userId: String): Flow<List<MoodEntryDomain>> {
        val (startDate, endDate) = DateUtils.getStartAndEndOfWeekDates()
        return moodRepository.getWeeklyMoods(userId, startDate, endDate)
    }

    fun getWeeklyCheckInCount(userId: String): Flow<Int> {
        val (startDate, endDate) = DateUtils.getStartAndEndOfWeekDates()
        return moodRepository.getWeeklyCheckInCount(userId, startDate, endDate)
    }
}
