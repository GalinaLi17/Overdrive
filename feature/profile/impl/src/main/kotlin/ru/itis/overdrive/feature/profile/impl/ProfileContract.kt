package ru.itis.overdrive.feature.profile.impl

import ru.itis.overdrive.core.domain.model.ThemeMode
import ru.itis.overdrive.core.mvi.UiEffect
import ru.itis.overdrive.core.mvi.UiIntent
import ru.itis.overdrive.core.mvi.UiState

data class ProfileState(
    val userName: String = "",
    val userEmail: String = "",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
) : UiState

sealed interface ProfileIntent : UiIntent {
    data class ChangeTheme(val mode: ThemeMode) : ProfileIntent
    data object Logout : ProfileIntent
    data object TestCrash : ProfileIntent
}

// после выхода навигацию переключает app, поэтому эффектов нет
sealed interface ProfileEffect : UiEffect
