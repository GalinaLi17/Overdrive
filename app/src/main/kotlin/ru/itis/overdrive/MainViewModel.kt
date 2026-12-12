package ru.itis.overdrive

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import ru.itis.overdrive.core.domain.model.ThemeMode
import ru.itis.overdrive.core.domain.usecase.settings.GetThemeModeUseCase
import javax.inject.Inject

/**
 * ViewModel уровня приложения: следит за выбранной темой.
 * null — тема ещё читается из DataStore (доли секунды при запуске).
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    getThemeMode: GetThemeModeUseCase,
) : ViewModel() {

    val themeMode: StateFlow<ThemeMode?> = getThemeMode()
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = null)
}
