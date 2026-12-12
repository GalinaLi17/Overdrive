package ru.itis.overdrive.feature.profile.impl

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import ru.itis.overdrive.core.analytics.AnalyticsTracker
import ru.itis.overdrive.core.domain.usecase.settings.GetThemeModeUseCase
import ru.itis.overdrive.core.domain.usecase.settings.SetThemeModeUseCase
import ru.itis.overdrive.core.mvi.MviViewModel
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    getThemeMode: GetThemeModeUseCase,
    private val setThemeMode: SetThemeModeUseCase,
    analytics: AnalyticsTracker,
) : MviViewModel<ProfileState, ProfileIntent, ProfileEffect>(ProfileState()) {

    init {
        analytics.logScreenView(SCREEN_NAME)
        getThemeMode()
            .onEach { mode -> setState { copy(themeMode = mode) } }
            .launchIn(viewModelScope)
    }

    override fun onIntent(intent: ProfileIntent) {
        when (intent) {
            is ProfileIntent.ChangeTheme -> viewModelScope.launch { setThemeMode(intent.mode) }
            ProfileIntent.TestCrash -> throw TestCrashException()
        }
    }

    private companion object {
        const val SCREEN_NAME = "profile"
    }
}
