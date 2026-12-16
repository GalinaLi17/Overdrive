package ru.itis.overdrive.feature.history.impl

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import ru.itis.overdrive.core.analytics.AnalyticsTracker
import javax.inject.Inject

// заглушка, нормальный экран истории будет на этапе 7
@HiltViewModel
class HistoryViewModel @Inject constructor(
    analytics: AnalyticsTracker,
) : ViewModel() {

    init {
        analytics.logScreenView(SCREEN_NAME)
    }

    private companion object {
        const val SCREEN_NAME = "history"
    }
}
