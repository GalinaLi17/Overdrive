package ru.itis.overdrive.core.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.itis.overdrive.core.domain.model.ThemeMode

interface SettingsRepository {
    fun observeThemeMode(): Flow<ThemeMode>
    suspend fun setThemeMode(mode: ThemeMode)
}
