package ru.itis.overdrive.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

// в datastore лежат только тема и id вошедшего пользователя
@Singleton
class OverdrivePreferencesDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {

    private val safeData: Flow<Preferences> = dataStore.data.catch { error ->
        // если файл не читается — считаем, что настроек нет
        if (error is IOException) emit(emptyPreferences()) else throw error
    }

    val themeMode: Flow<String?> = safeData.map { it[Keys.THEME_MODE] }

    suspend fun setThemeMode(value: String) {
        dataStore.edit { it[Keys.THEME_MODE] = value }
    }

    val sessionUserId: Flow<Long?> = safeData.map { it[Keys.SESSION_USER_ID] }

    suspend fun setSessionUserId(userId: Long?) {
        dataStore.edit { prefs ->
            if (userId == null) prefs.remove(Keys.SESSION_USER_ID) else prefs[Keys.SESSION_USER_ID] = userId
        }
    }

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SESSION_USER_ID = longPreferencesKey("session_user_id")
    }
}
