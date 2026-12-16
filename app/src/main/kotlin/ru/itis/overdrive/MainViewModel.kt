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

/** Состояние уровня приложения. */
sealed interface MainUiState {
    /** Тема и сессия ещё читаются из DataStore (доли секунды при запуске). */
    data object Loading : MainUiState

    data class Ready(val themeMode: ThemeMode, val isLoggedIn: Boolean) : MainUiState
}

/**
 * ViewModel уровня приложения:
 * - следит за темой и за тем, вошёл ли пользователь (от этого зависит стартовый экран);
 * - при запуске в фоне подгружает исторические данные в кэш.
 */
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
        // Ошибку не показываем: если не получилось — «История» догрузит данные сама при открытии.
        viewModelScope.launch { warmUpHistoryCache() }
    }
}
