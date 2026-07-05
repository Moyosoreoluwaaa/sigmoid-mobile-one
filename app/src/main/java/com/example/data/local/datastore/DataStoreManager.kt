package com.example.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DataStoreManager(private val context: Context) {

    companion object {
        private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sigmoid_prefs")

        private val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        private val USER_UID = stringPreferencesKey("user_uid")
        private val USER_EMAIL = stringPreferencesKey("user_email")
        private val USER_NAME = stringPreferencesKey("user_name")
        private val USER_HANDLE = stringPreferencesKey("user_handle")
        private val USER_AVATAR = stringPreferencesKey("user_avatar")
        private val USER_ACCURACY = intPreferencesKey("user_accuracy")
        private val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        private val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    val isLoggedInFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[IS_LOGGED_IN] ?: false
    }

    val userSessionFlow: Flow<UserSession> = context.dataStore.data.map { preferences ->
        UserSession(
            uid = preferences[USER_UID] ?: "",
            email = preferences[USER_EMAIL] ?: "",
            name = preferences[USER_NAME] ?: "",
            handle = preferences[USER_HANDLE] ?: "",
            avatar = preferences[USER_AVATAR] ?: "https://api.dicebear.com/7.x/adventurer/svg?seed=guest",
            accuracy = preferences[USER_ACCURACY] ?: 0,
            isLoggedIn = preferences[IS_LOGGED_IN] ?: false
        )
    }

    val isDarkThemeFlow: Flow<Boolean?> = context.dataStore.data.map { preferences ->
        preferences[IS_DARK_THEME]
    }

    val onboardingCompletedFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[ONBOARDING_COMPLETED] ?: false
    }

    suspend fun saveSession(session: UserSession) {
        context.dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = session.isLoggedIn
            preferences[USER_UID] = session.uid
            preferences[USER_EMAIL] = session.email
            preferences[USER_NAME] = session.name
            preferences[USER_HANDLE] = session.handle
            preferences[USER_AVATAR] = session.avatar
            preferences[USER_ACCURACY] = session.accuracy
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = false
            preferences[USER_UID] = ""
            preferences[USER_EMAIL] = ""
            preferences[USER_NAME] = "Guest User"
            preferences[USER_HANDLE] = "@guest"
            preferences[USER_AVATAR] = ""
            preferences[USER_ACCURACY] = 0
        }
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[IS_DARK_THEME] = isDark
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[ONBOARDING_COMPLETED] = completed
        }
    }
}

data class UserSession(
    val uid: String,
    val email: String,
    val name: String,
    val handle: String,
    val avatar: String,
    val accuracy: Int,
    val isLoggedIn: Boolean
)
