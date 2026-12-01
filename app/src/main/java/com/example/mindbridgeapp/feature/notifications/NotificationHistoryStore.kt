package com.example.mindbridgeapp.feature.notifications

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class AppNotificationItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val message: String,
    val type: String, // "STUDY_COMPLETE", "BREAK_COMPLETE", "REMINDER"
    val timestampMillis: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

@Singleton
class NotificationHistoryStore @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val json: Json
) {
    private val KEY_NOTIFICATIONS = stringPreferencesKey("app_notifications_history_json")

    val notificationsFlow: Flow<List<AppNotificationItem>> = dataStore.data.map { prefs ->
        val raw = prefs[KEY_NOTIFICATIONS].orEmpty()
        if (raw.isBlank()) {
            emptyList()
        } else {
            try {
                json.decodeFromString<List<AppNotificationItem>>(raw)
                    .sortedByDescending { it.timestampMillis }
            } catch (_: Exception) {
                emptyList()
            }
        }
    }

    val unreadCountFlow: Flow<Int> = notificationsFlow.map { list ->
        list.count { !it.isRead }
    }

    suspend fun addNotification(
        title: String,
        message: String,
        type: String,
        id: String = UUID.randomUUID().toString()
    ) {
        dataStore.edit { prefs ->
            val current = decode(prefs[KEY_NOTIFICATIONS].orEmpty())
            if (current.any { it.id == id }) return@edit
            val updated = (listOf(
                AppNotificationItem(
                    id = id,
                    title = title,
                    message = message,
                    type = type,
                    timestampMillis = System.currentTimeMillis(),
                    isRead = false
                )
            ) + current).take(50)
            prefs[KEY_NOTIFICATIONS] = json.encodeToString(updated)
        }
    }

    suspend fun markAllRead() {
        dataStore.edit { prefs ->
            val current = decode(prefs[KEY_NOTIFICATIONS].orEmpty())
            val updated = current.map { it.copy(isRead = true) }
            prefs[KEY_NOTIFICATIONS] = json.encodeToString(updated)
        }
    }

    suspend fun markRead(id: String) {
        dataStore.edit { prefs ->
            val current = decode(prefs[KEY_NOTIFICATIONS].orEmpty())
            val updated = current.map { if (it.id == id) it.copy(isRead = true) else it }
            prefs[KEY_NOTIFICATIONS] = json.encodeToString(updated)
        }
    }

    suspend fun clearAll() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_NOTIFICATIONS)
        }
    }

    private fun decode(raw: String): List<AppNotificationItem> {
        if (raw.isBlank()) return emptyList()
        return try {
            json.decodeFromString(raw)
        } catch (_: Exception) {
            emptyList()
        }
    }
}
