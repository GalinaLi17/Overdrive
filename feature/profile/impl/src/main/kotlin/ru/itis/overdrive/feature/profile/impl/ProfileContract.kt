package ru.itis.overdrive.feature.profile.impl

import ru.itis.overdrive.core.domain.model.ThemeMode
import ru.itis.overdrive.core.mvi.UiEffect
import ru.itis.overdrive.core.mvi.UiIntent
import ru.itis.overdrive.core.mvi.UiState

/** Всё, что показано на экране Профиля. */
data class ProfileState(
    val userName: String = "",
    val userEmail: String = "",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
) : UiState

/** Что пользователь может сделать на экране Профиля. */
sealed interface ProfileIntent : UiIntent {
    data class ChangeTheme(val mode: ThemeMode) : ProfileIntent
    data object Logout : ProfileIntent
    data object TestCrash : ProfileIntent
}

/**
 * Одноразовых событий у Профиля нет: после выхода сессия очищается,
 * и app сам переводит пользователя на экран входа.
 */
sealed interface ProfileEffect : UiEffect
