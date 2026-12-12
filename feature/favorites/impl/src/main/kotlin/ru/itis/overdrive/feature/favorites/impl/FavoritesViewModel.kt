package ru.itis.overdrive.feature.favorites.impl

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import ru.itis.overdrive.core.analytics.AnalyticsTracker
import javax.inject.Inject

/** Временная ViewModel. Полноценный MVI-экран появится на своём этапе. */
@HiltViewModel
class FavoritesViewModel @Inject constructor(
    analytics: AnalyticsTracker,
) : ViewModel() {

    init {
        analytics.logScreenView(SCREEN_NAME)
    }

    private companion object {
        const val SCREEN_NAME = "favorites"
    }
}
