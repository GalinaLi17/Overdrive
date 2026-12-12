package ru.itis.overdrive.core.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.itis.overdrive.core.domain.model.ThemeMode

/**
 * Контракт хранилища настроек. Domain описывает ЧТО нужно,
 * а КАК это хранится (DataStore) — решает core:data.
 */
interface SettingsRepository {
    fun observeThemeMode(): Flow<ThemeMode>
    suspend fun setThemeMode(mode: ThemeMode)
}
