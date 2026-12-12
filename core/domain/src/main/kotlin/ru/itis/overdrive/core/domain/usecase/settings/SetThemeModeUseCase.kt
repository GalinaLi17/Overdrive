package ru.itis.overdrive.core.domain.usecase.settings

import ru.itis.overdrive.core.domain.model.ThemeMode
import ru.itis.overdrive.core.domain.repository.SettingsRepository
import javax.inject.Inject

/** Сохраняет выбранную тему. */
class SetThemeModeUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(mode: ThemeMode) {
        settingsRepository.setThemeMode(mode)
    }
}
