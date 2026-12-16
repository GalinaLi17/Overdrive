package ru.itis.overdrive.feature.auth.impl.register

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import ru.itis.overdrive.core.analytics.AnalyticsTracker
import ru.itis.overdrive.core.domain.model.AuthResult
import ru.itis.overdrive.core.domain.usecase.auth.RegisterUseCase
import ru.itis.overdrive.core.mvi.MviViewModel
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val register: RegisterUseCase,
    analytics: AnalyticsTracker,
) : MviViewModel<RegisterState, RegisterIntent, RegisterEffect>(RegisterState()) {

    init {
        analytics.logScreenView(SCREEN_NAME)
    }

    override fun onIntent(intent: RegisterIntent) {
        when (intent) {
            is RegisterIntent.NameChanged -> setState { copy(name = intent.value, error = null) }
            is RegisterIntent.EmailChanged -> setState { copy(email = intent.value, error = null) }
            is RegisterIntent.PasswordChanged -> setState { copy(password = intent.value, error = null) }
            is RegisterIntent.RepeatPasswordChanged -> setState { copy(repeatPassword = intent.value, error = null) }
            RegisterIntent.Submit -> submit()
        }
    }

    private fun submit() {
        if (currentState.isLoading) return
        setState { copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val state = currentState
            val result = register(state.name, state.email, state.password, state.repeatPassword)
            setState {
                copy(isLoading = false, error = (result as? AuthResult.Failure)?.reason)
            }
        }
    }

    private companion object {
        const val SCREEN_NAME = "register"
    }
}
