package com.example.mindbridgeapp.feature.planner.domain.usecase

import com.example.mindbridgeapp.feature.planner.domain.preferences.TimerPreferences
import com.example.mindbridgeapp.feature.planner.domain.repository.TimerPreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTimerPreferencesUseCase @Inject constructor(
    private val repository: TimerPreferencesRepository
) {
    operator fun invoke(): Flow<TimerPreferences> {
        return repository.getPreferences()
    }
}

class UpdateTimerPreferencesUseCase @Inject constructor(
    private val repository: TimerPreferencesRepository
) {
    suspend operator fun invoke(preferences: TimerPreferences) {
        repository.updatePreferences(preferences)
    }
}
