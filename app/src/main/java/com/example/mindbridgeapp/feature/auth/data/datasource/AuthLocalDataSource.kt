package com.example.mindbridgeapp.feature.auth.data.datasource

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.mindbridgeapp.feature.auth.domain.model.AuthSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthLocalDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    companion object {
        private val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        private val KEY_USER_ID = stringPreferencesKey("session_user_id")
        private val KEY_USER_NAME = stringPreferencesKey("session_user_name")
        private val KEY_USER_EMAIL = stringPreferencesKey("session_user_email")
        private val KEY_AUTH_TOKEN = stringPreferencesKey("session_auth_token")
        private val KEY_REGISTERED_USERS = stringPreferencesKey("registered_users_db")
    }

    val sessionFlow: Flow<AuthSession> = dataStore.data.map { preferences ->
        val userId = preferences[KEY_USER_ID]
        val userName = preferences[KEY_USER_NAME]
        val email = preferences[KEY_USER_EMAIL]
        val token = preferences[KEY_AUTH_TOKEN]
        val onboardingCompleted = preferences[KEY_ONBOARDING_COMPLETED] ?: false

        AuthSession(
            userId = userId,
            userName = userName,
            email = email,
            token = token,
            isOnboardingCompleted = onboardingCompleted,
            isLoggedIn = !token.isNullOrEmpty() && !userId.isNullOrEmpty()
        )
    }

    val registeredUsersFlow: Flow<String> = dataStore.data.map { preferences ->
        preferences[KEY_REGISTERED_USERS] ?: ""
    }

    suspend fun setOnboardingCompleted() {
        dataStore.edit { preferences ->
            preferences[KEY_ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun saveActiveSession(userId: String, userName: String, email: String, token: String) {
        dataStore.edit { preferences ->
            preferences[KEY_USER_ID] = userId
            preferences[KEY_USER_NAME] = userName
            preferences[KEY_USER_EMAIL] = email
            preferences[KEY_AUTH_TOKEN] = token
        }
    }

    suspend fun saveRegisteredUsersJson(json: String) {
        dataStore.edit { preferences ->
            preferences[KEY_REGISTERED_USERS] = json
        }
    }

    suspend fun clearSession() {
        dataStore.edit { preferences ->
            preferences.remove(KEY_USER_ID)
            preferences.remove(KEY_USER_NAME)
            preferences.remove(KEY_USER_EMAIL)
            preferences.remove(KEY_AUTH_TOKEN)
        }
    }
}
