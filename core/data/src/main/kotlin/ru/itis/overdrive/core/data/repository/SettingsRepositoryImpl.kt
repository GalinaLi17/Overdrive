package ru.itis.overdrive.core.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import ru.itis.overdrive.core.datastore.OverdrivePreferencesDataSource
import ru.itis.overdrive.core.domain.model.ThemeMode
import ru.itis.overdrive.core.domain.repository.SettingsRepository
import javax.inject.Inject

internal class SettingsRepositoryImpl @Inject constructor(
    private val preferences: OverdrivePreferencesDataSource,
) : SettingsRepository {

    override fun observeThemeMode(): Flow<ThemeMode> = preferences.themeMode
        .map { saved -> ThemeMode.entries.firstOrNull { it.name == saved } ?: ThemeMode.SYSTEM }
        .distinctUntilChanged()

    override suspend fun setThemeMode(mode: ThemeMode) {
        preferences.setThemeMode(mode.name)
    }
}
