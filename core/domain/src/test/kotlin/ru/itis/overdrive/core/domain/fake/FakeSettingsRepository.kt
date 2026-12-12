package ru.itis.overdrive.core.domain.fake

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import ru.itis.overdrive.core.domain.model.ThemeMode
import ru.itis.overdrive.core.domain.repository.SettingsRepository

/** Подделка репозитория для тестов: хранит тему в памяти. */
class FakeSettingsRepository(initial: ThemeMode = ThemeMode.SYSTEM) : SettingsRepository {

    private val themeMode = MutableStateFlow(initial)

    var setCallsCount = 0
        private set

    override fun observeThemeMode(): Flow<ThemeMode> = themeMode

    override suspend fun setThemeMode(mode: ThemeMode) {
        setCallsCount++
        themeMode.value = mode
    }
}
