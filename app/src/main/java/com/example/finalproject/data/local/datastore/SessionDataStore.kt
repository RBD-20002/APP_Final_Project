package com.example.finalproject.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import com.example.finalproject.model.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_session_prefs")

class SessionDataStore(private val dataStore: DataStore<Preferences>) {

    private val memorySession = MutableStateFlow<UserSession?>(null)

    private val diskSession: Flow<UserSession?> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val idUser = preferences[SessionPreferences.KEY_ID_USER]
            val userName = preferences[SessionPreferences.KEY_USER_NAME]
            val userEmail = preferences[SessionPreferences.KEY_USER_EMAIL]
            val token = preferences[SessionPreferences.KEY_TOKEN]

            if (!idUser.isNullOrBlank() && !userName.isNullOrBlank() && !userEmail.isNullOrBlank() && !token.isNullOrBlank()) {
                UserSession(idUser = idUser, userName = userName, userEmail = userEmail, token = token)
            } else {
                null
            }
        }

    val userSession: Flow<UserSession?> = combine(diskSession, memorySession) { disk, memory ->
        memory ?: disk
    }

    suspend fun saveSession(user: UserSession, remember: Boolean = true) {
        memorySession.value = user
        if (remember) {
            dataStore.edit { preferences ->
                preferences[SessionPreferences.KEY_ID_USER] = user.idUser
                preferences[SessionPreferences.KEY_USER_NAME] = user.userName
                preferences[SessionPreferences.KEY_USER_EMAIL] = user.userEmail
                preferences[SessionPreferences.KEY_TOKEN] = user.token
            }
        } else {
            dataStore.edit { preferences ->
                preferences.clear()
            }
        }
    }

    suspend fun clearSession() {
        memorySession.value = null
        dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    fun getCachedToken(): String? = memorySession.value?.token

    suspend fun getUserId(): String? {
        memorySession.value?.idUser?.let { return it }
        val session = userSession.firstOrNull()
        if (session != null) {
            memorySession.value = session
        }
        return session?.idUser
    }

    suspend fun getToken(): String? {
        memorySession.value?.token?.let { return it }
        val session = userSession.firstOrNull()
        if (session != null) {
            memorySession.value = session
        }
        return session?.token
    }
}