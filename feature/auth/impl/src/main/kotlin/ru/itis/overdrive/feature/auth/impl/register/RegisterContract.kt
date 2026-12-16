package ru.itis.overdrive.feature.auth.impl.register

import ru.itis.overdrive.core.domain.model.AuthFailure
import ru.itis.overdrive.core.mvi.UiEffect
import ru.itis.overdrive.core.mvi.UiIntent
import ru.itis.overdrive.core.mvi.UiState

data class RegisterState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val repeatPassword: String = "",
    val isLoading: Boolean = false,
    val error: AuthFailure? = null,
) : UiState

sealed interface RegisterIntent : UiIntent {
    data class NameChanged(val value: String) : RegisterIntent
    data class EmailChanged(val value: String) : RegisterIntent
    data class PasswordChanged(val value: String) : RegisterIntent
    data class RepeatPasswordChanged(val value: String) : RegisterIntent
    data object Submit : RegisterIntent
}

/** После регистрации пользователь сразу входит — навигацию переключает app. */
sealed interface RegisterEffect : UiEffect
