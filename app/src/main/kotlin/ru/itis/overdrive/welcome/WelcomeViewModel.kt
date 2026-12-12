package ru.itis.overdrive.welcome

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import ru.itis.overdrive.core.analytics.AnalyticsTracker
import javax.inject.Inject

/**
 * Временный экран этапа 1. Показывает, как будет работать требование
 * преподавателя: событие открытия экрана отправляется в init ViewModel.
 */
@HiltViewModel
class WelcomeViewModel @Inject constructor(
    analytics: AnalyticsTracker,
) : ViewModel() {

    init {
        analytics.logScreenView(SCREEN_NAME)
    }

    private companion object {
        const val SCREEN_NAME = "welcome"
    }
}
