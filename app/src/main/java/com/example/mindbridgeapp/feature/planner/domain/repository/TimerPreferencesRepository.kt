package com.example.mindbridgeapp.feature.planner.domain.repository

import com.example.mindbridgeapp.feature.planner.domain.preferences.TimerPreferences
import kotlinx.coroutines.flow.Flow

interface TimerPreferencesRepository {
    fun getPreferences(): Flow<TimerPreferences>
    suspend fun updatePreferences(preferences: TimerPreferences)
}
