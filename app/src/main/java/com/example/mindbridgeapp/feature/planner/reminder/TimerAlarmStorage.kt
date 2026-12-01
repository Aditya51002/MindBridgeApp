package com.example.mindbridgeapp.feature.planner.reminder

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

data class PersistedTimerAlarm(
    val sessionId: String,
    val title: String,
    val sessionType: String,
    val durationMinutes: Int,
    val endWallClockMillis: Long,
    val endElapsedRealtimeMillis: Long,
    val isPaused: Boolean,
    val remainingMillisWhenPaused: Long
)

@Singleton
class TimerAlarmStorage @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private val KEY_SESSION_ID = stringPreferencesKey("alarm_session_id")
    private val KEY_TITLE = stringPreferencesKey("alarm_title")
    private val KEY_SESSION_TYPE = stringPreferencesKey("alarm_session_type")
    private val KEY_DURATION_MINUTES = intPreferencesKey("alarm_duration_minutes")
    private val KEY_END_WALL_CLOCK = longPreferencesKey("alarm_end_wall_clock")
    private val KEY_END_ELAPSED = longPreferencesKey("alarm_end_elapsed")
    private val KEY_IS_PAUSED = booleanPreferencesKey("alarm_is_paused")
    private val KEY_PAUSED_REMAINING = longPreferencesKey("alarm_paused_remaining")
    private val KEY_LAST_NOTIFIED_SESSION_ID = stringPreferencesKey("alarm_last_notified_session_id")

    suspend fun saveScheduledAlarm(alarm: PersistedTimerAlarm) {
        dataStore.edit { prefs ->
            prefs[KEY_SESSION_ID] = alarm.sessionId
            prefs[KEY_TITLE] = alarm.title
            prefs[KEY_SESSION_TYPE] = alarm.sessionType
            prefs[KEY_DURATION_MINUTES] = alarm.durationMinutes
            prefs[KEY_END_WALL_CLOCK] = alarm.endWallClockMillis
            prefs[KEY_END_ELAPSED] = alarm.endElapsedRealtimeMillis
            prefs[KEY_IS_PAUSED] = alarm.isPaused
            prefs[KEY_PAUSED_REMAINING] = alarm.remainingMillisWhenPaused
        }
    }

    suspend fun markPaused(remainingMillis: Long) {
        dataStore.edit { prefs ->
            prefs[KEY_IS_PAUSED] = true
            prefs[KEY_PAUSED_REMAINING] = remainingMillis.coerceAtLeast(0L)
        }
    }

    suspend fun getState(): PersistedTimerAlarm? {
        val prefs = dataStore.data.first()
        val sessionId = prefs[KEY_SESSION_ID] ?: return null
        return PersistedTimerAlarm(
            sessionId = sessionId,
            title = prefs[KEY_TITLE] ?: "Study Session",
            sessionType = prefs[KEY_SESSION_TYPE] ?: "FOCUS",
            durationMinutes = prefs[KEY_DURATION_MINUTES] ?: 25,
            endWallClockMillis = prefs[KEY_END_WALL_CLOCK] ?: 0L,
            endElapsedRealtimeMillis = prefs[KEY_END_ELAPSED] ?: 0L,
            isPaused = prefs[KEY_IS_PAUSED] ?: false,
            remainingMillisWhenPaused = prefs[KEY_PAUSED_REMAINING] ?: 0L
        )
    }

    suspend fun clear() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_SESSION_ID)
            prefs.remove(KEY_TITLE)
            prefs.remove(KEY_SESSION_TYPE)
            prefs.remove(KEY_DURATION_MINUTES)
            prefs.remove(KEY_END_WALL_CLOCK)
            prefs.remove(KEY_END_ELAPSED)
            prefs.remove(KEY_IS_PAUSED)
            prefs.remove(KEY_PAUSED_REMAINING)
        }
    }

    suspend fun tryMarkSessionNotified(sessionId: String): Boolean {
        var markedHere = false
        dataStore.edit { prefs ->
            val last = prefs[KEY_LAST_NOTIFIED_SESSION_ID]
            if (last != sessionId) {
                prefs[KEY_LAST_NOTIFIED_SESSION_ID] = sessionId
                markedHere = true
            }
        }
        return markedHere
    }
}
