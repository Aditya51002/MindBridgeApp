package com.example.mindbridgeapp.feature.planner.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.mindbridgeapp.feature.planner.domain.preferences.TimerPreferences
import com.example.mindbridgeapp.feature.planner.domain.repository.TimerPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TimerPreferencesRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : TimerPreferencesRepository {

    private val KEY_FOCUS_DURATION = intPreferencesKey("focus_duration")
    private val KEY_SHORT_BREAK = intPreferencesKey("short_break_duration")
    private val KEY_LONG_BREAK = intPreferencesKey("long_break_duration")
    private val KEY_SESSIONS_BEFORE_LONG = intPreferencesKey("sessions_before_long_break")
    private val KEY_SOUND_ENABLED = booleanPreferencesKey("completion_sound_enabled")
    private val KEY_SOUND_URI = stringPreferencesKey("completion_sound_uri")
    private val KEY_VIBRATION_ENABLED = booleanPreferencesKey("completion_vibration_enabled")
    private val KEY_BUTTON_HAPTICS = booleanPreferencesKey("button_haptics_enabled")
    private val KEY_WARNING_ENABLED = booleanPreferencesKey("last_minute_warning_enabled")
    private val KEY_AUTO_START_BREAK = booleanPreferencesKey("auto_start_next_break")
    private val KEY_AUTO_START_FOCUS = booleanPreferencesKey("auto_start_next_focus")
    private val KEY_KEEP_AWAKE = booleanPreferencesKey("keep_screen_awake")
    private val KEY_REDUCED_MOTION = booleanPreferencesKey("reduced_motion")

    override fun getPreferences(): Flow<TimerPreferences> {
        return dataStore.data.map { preferences ->
            TimerPreferences(
                focusDurationMinutes = preferences[KEY_FOCUS_DURATION] ?: 25,
                shortBreakDurationMinutes = preferences[KEY_SHORT_BREAK] ?: 5,
                longBreakDurationMinutes = preferences[KEY_LONG_BREAK] ?: 15,
                sessionsBeforeLongBreak = preferences[KEY_SESSIONS_BEFORE_LONG] ?: 4,
                completionSoundEnabled = preferences[KEY_SOUND_ENABLED] ?: true,
                completionSoundUri = preferences[KEY_SOUND_URI],
                completionVibrationEnabled = preferences[KEY_VIBRATION_ENABLED] ?: true,
                buttonHapticsEnabled = preferences[KEY_BUTTON_HAPTICS] ?: true,
                lastMinuteWarningEnabled = preferences[KEY_WARNING_ENABLED] ?: false,
                autoStartNextBreak = preferences[KEY_AUTO_START_BREAK] ?: false,
                autoStartNextFocus = preferences[KEY_AUTO_START_FOCUS] ?: false,
                keepScreenAwake = preferences[KEY_KEEP_AWAKE] ?: false,
                reducedMotion = preferences[KEY_REDUCED_MOTION] ?: false
            )
        }
    }

    override suspend fun updatePreferences(prefs: TimerPreferences) {
        dataStore.edit { preferences ->
            preferences[KEY_FOCUS_DURATION] = prefs.focusDurationMinutes
            preferences[KEY_SHORT_BREAK] = prefs.shortBreakDurationMinutes
            preferences[KEY_LONG_BREAK] = prefs.longBreakDurationMinutes
            preferences[KEY_SESSIONS_BEFORE_LONG] = prefs.sessionsBeforeLongBreak
            preferences[KEY_SOUND_ENABLED] = prefs.completionSoundEnabled
            prefs.completionSoundUri?.let { preferences[KEY_SOUND_URI] = it }
            preferences[KEY_VIBRATION_ENABLED] = prefs.completionVibrationEnabled
            preferences[KEY_BUTTON_HAPTICS] = prefs.buttonHapticsEnabled
            preferences[KEY_WARNING_ENABLED] = prefs.lastMinuteWarningEnabled
            preferences[KEY_AUTO_START_BREAK] = prefs.autoStartNextBreak
            preferences[KEY_AUTO_START_FOCUS] = prefs.autoStartNextFocus
            preferences[KEY_KEEP_AWAKE] = prefs.keepScreenAwake
            preferences[KEY_REDUCED_MOTION] = prefs.reducedMotion
        }
    }
}
