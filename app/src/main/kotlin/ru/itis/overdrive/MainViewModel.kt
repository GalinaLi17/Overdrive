package ru.itis.overdrive

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.itis.overdrive.core.domain.model.ThemeMode
import ru.itis.overdrive.core.domain.usecase.history.WarmUpHistoryCacheUseCase
import ru.itis.overdrive.core.domain.usecase.settings.GetThemeModeUseCase
import javax.inject.Inject

/**
 * ViewModel уровня приложения:
 * - следит за выбранной темой (null — тема ещё читается из DataStore);
 * - при запуске в фоне подгружает исторические данные в кэш.
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    getThemeMode: GetThemeModeUseCase,
    warmUpHistoryCache: WarmUpHistoryCacheUseCase,
) : ViewModel() {

    val themeMode: StateFlow<ThemeMode?> = getThemeMode()
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = null)

    init {
        // Ошибку не показываем: если не получилось — «История» догрузит данные сама при открытии.
        viewModelScope.launch { warmUpHistoryCache() }
    }
}
