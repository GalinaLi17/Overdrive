package ru.itis.overdrive.feature.profile.impl

import ru.itis.overdrive.core.domain.model.ThemeMode
import ru.itis.overdrive.core.mvi.UiEffect
import ru.itis.overdrive.core.mvi.UiIntent
import ru.itis.overdrive.core.mvi.UiState

/** Всё, что показано на экране Профиля. */
data class ProfileState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
) : UiState

/** Что пользователь может сделать на экране Профиля. */
sealed interface ProfileIntent : UiIntent {
    data class ChangeTheme(val mode: ThemeMode) : ProfileIntent
    data object TestCrash : ProfileIntent
}

/** Одноразовые события Профиля. Пока нет; появятся на этапе 4 (выход из аккаунта). */
sealed interface ProfileEffect : UiEffect
