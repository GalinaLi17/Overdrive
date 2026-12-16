package ru.itis.overdrive.feature.auth.impl.login

import ru.itis.overdrive.core.domain.model.AuthFailure
import ru.itis.overdrive.core.mvi.UiEffect
import ru.itis.overdrive.core.mvi.UiIntent
import ru.itis.overdrive.core.mvi.UiState

data class LoginState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: AuthFailure? = null,
) : UiState

sealed interface LoginIntent : UiIntent {
    data class EmailChanged(val value: String) : LoginIntent
    data class PasswordChanged(val value: String) : LoginIntent
    data object Submit : LoginIntent
}

/**
 * После успешного входа сессия сохраняется, и app сам переключает навигацию на «Сезон»,
 * поэтому отдельного события «вход выполнен» не нужно.
 */
sealed interface LoginEffect : UiEffect
