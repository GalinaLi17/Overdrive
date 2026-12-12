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

/**
 * Маленькие настройки приложения в DataStore (файл "ключ — значение" на устройстве):
 * выбранная тема и id вошедшего пользователя (сессия).
 *
 * Здесь только «сырые» значения (строки, числа). Превращение в модели domain — в core:data.
 */
@Singleton
class OverdrivePreferencesDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {

    private val safeData: Flow<Preferences> = dataStore.data.catch { error ->
        // Если файл повреждён или не читается — работаем как с пустыми настройками.
        if (error is IOException) emit(emptyPreferences()) else throw error
    }

    /** Название темы (SYSTEM / LIGHT / DARK) или null, если ещё не выбирали. */
    val themeMode: Flow<String?> = safeData.map { it[Keys.THEME_MODE] }

    suspend fun setThemeMode(value: String) {
        dataStore.edit { it[Keys.THEME_MODE] = value }
    }

    /** id вошедшего пользователя или null, если никто не вошёл. */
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
