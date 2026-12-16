package ru.itis.overdrive

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.itis.overdrive.core.domain.model.ThemeMode
import ru.itis.overdrive.core.domain.usecase.auth.ObserveCurrentUserUseCase
import ru.itis.overdrive.core.domain.usecase.history.WarmUpHistoryCacheUseCase
import ru.itis.overdrive.core.domain.usecase.settings.GetThemeModeUseCase
import javax.inject.Inject

sealed interface MainUiState {
    data object Loading : MainUiState

    data class Ready(val themeMode: ThemeMode, val isLoggedIn: Boolean) : MainUiState
}

@HiltViewModel
class MainViewModel @Inject constructor(
    getThemeMode: GetThemeModeUseCase,
    observeCurrentUser: ObserveCurrentUserUseCase,
    warmUpHistoryCache: WarmUpHistoryCacheUseCase,
) : ViewModel() {

    val uiState: StateFlow<MainUiState> =
        combine(getThemeMode(), observeCurrentUser()) { themeMode, user ->
            MainUiState.Ready(themeMode = themeMode, isLoggedIn = user != null)
        }.stateIn(viewModelScope, SharingStarted.Eagerly, MainUiState.Loading)

    init {
        // в фоне подгружаю архив чемпионов, чтобы история потом открывалась сразу
        viewModelScope.launch { warmUpHistoryCache() }
    }
}
