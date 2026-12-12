package ru.itis.overdrive.core.domain.usecase.settings

import kotlinx.coroutines.flow.Flow
import ru.itis.overdrive.core.domain.model.ThemeMode
import ru.itis.overdrive.core.domain.repository.SettingsRepository
import javax.inject.Inject

/** Подписка на выбранную тему. При каждом изменении приходит новое значение. */
class GetThemeModeUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    operator fun invoke(): Flow<ThemeMode> = settingsRepository.observeThemeMode()
}
