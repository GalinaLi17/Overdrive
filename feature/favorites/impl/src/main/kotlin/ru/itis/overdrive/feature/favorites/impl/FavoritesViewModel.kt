package ru.itis.overdrive.feature.favorites.impl

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import ru.itis.overdrive.core.analytics.AnalyticsTracker
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.model.FavoriteItem
import ru.itis.overdrive.core.domain.model.FavoriteType
import ru.itis.overdrive.core.domain.usecase.favorites.ObserveFavoritesUseCase
import ru.itis.overdrive.core.domain.usecase.favorites.ToggleFavoriteUseCase
import ru.itis.overdrive.core.mvi.MviViewModel
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    observeFavorites: ObserveFavoritesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    analytics: AnalyticsTracker,
) : MviViewModel<FavoritesState, FavoritesIntent, FavoritesEffect>(FavoritesState()) {

    init {
        analytics.logScreenView(SCREEN_NAME)
        // список из room сам обновляется, когда в карточке жмут звезду
        observeFavorites()
            .onEach { items -> setState { copy(isLoading = false, items = items) } }
            .launchIn(viewModelScope)
    }

    override fun onIntent(intent: FavoritesIntent) {
        when (intent) {
            is FavoritesIntent.SelectFilter -> setState { copy(filter = intent.filter) }
            is FavoritesIntent.ItemClicked -> open(intent.item)
            is FavoritesIntent.Remove -> remove(intent.item)
            // «вернуть» из snackbar: тот же toggle, элемента уже нет — значит добавится обратно
            is FavoritesIntent.Undo -> viewModelScope.launch { toggleFavorite(intent.item) }
        }
    }

    private fun open(item: FavoriteItem) {
        val effect = when (item.type) {
            FavoriteType.DRIVER -> FavoritesEffect.OpenDriver(item.id)
            FavoriteType.CONSTRUCTOR -> FavoritesEffect.OpenConstructor(item.id)
        }
        sendEffect(effect)
    }

    private fun remove(item: FavoriteItem) {
        viewModelScope.launch {
            val result = toggleFavorite(item)
            if (result is AppResult.Success && !result.data) sendEffect(FavoritesEffect.ShowRemoved(item))
        }
    }

    private companion object {
        const val SCREEN_NAME = "favorites"
    }
}
