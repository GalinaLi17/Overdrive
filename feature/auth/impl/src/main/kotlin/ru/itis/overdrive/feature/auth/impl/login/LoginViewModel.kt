package ru.itis.overdrive.feature.auth.impl.login

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import ru.itis.overdrive.core.analytics.AnalyticsTracker
import ru.itis.overdrive.core.domain.model.AuthResult
import ru.itis.overdrive.core.domain.usecase.auth.LoginUseCase
import ru.itis.overdrive.core.mvi.MviViewModel
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val login: LoginUseCase,
    analytics: AnalyticsTracker,
) : MviViewModel<LoginState, LoginIntent, LoginEffect>(LoginState()) {

    init {
        analytics.logScreenView(SCREEN_NAME)
    }

    override fun onIntent(intent: LoginIntent) {
        when (intent) {
            // При вводе убираем старую ошибку — пользователь её исправляет.
            is LoginIntent.EmailChanged -> setState { copy(email = intent.value, error = null) }
            is LoginIntent.PasswordChanged -> setState { copy(password = intent.value, error = null) }
            LoginIntent.Submit -> submit()
        }
    }

    private fun submit() {
        if (currentState.isLoading) return
        setState { copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val result = login(currentState.email, currentState.password)
            setState {
                copy(isLoading = false, error = (result as? AuthResult.Failure)?.reason)
            }
        }
    }

    private companion object {
        const val SCREEN_NAME = "login"
    }
}
