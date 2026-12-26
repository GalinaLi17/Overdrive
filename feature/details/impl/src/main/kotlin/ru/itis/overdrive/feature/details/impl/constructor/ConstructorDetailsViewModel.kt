package ru.itis.overdrive.feature.details.impl.constructor

import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import ru.itis.overdrive.core.analytics.AnalyticsTracker
import ru.itis.overdrive.core.analytics.PerformanceTracker
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.model.FavoriteItem
import ru.itis.overdrive.core.domain.model.FavoriteType
import ru.itis.overdrive.core.domain.usecase.details.GetConstructorDetailsUseCase
import ru.itis.overdrive.core.domain.usecase.favorites.IsFavoriteUseCase
import ru.itis.overdrive.core.domain.usecase.favorites.ToggleFavoriteUseCase
import ru.itis.overdrive.core.mvi.MviViewModel
import ru.itis.overdrive.feature.details.api.ConstructorDetailsKey
import ru.itis.overdrive.feature.details.impl.common.toHttps

// всё как у пилота, только для команды
@HiltViewModel(assistedFactory = ConstructorDetailsViewModel.Factory::class)
class ConstructorDetailsViewModel @AssistedInject constructor(
    @Assisted private val key: ConstructorDetailsKey,
    private val getConstructorDetails: GetConstructorDetailsUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    isFavorite: IsFavoriteUseCase,
    analytics: AnalyticsTracker,
    private val performance: PerformanceTracker,
) : MviViewModel<ConstructorDetailsState, ConstructorDetailsIntent, ConstructorDetailsEffect>(
    ConstructorDetailsState(),
) {

    init {
        analytics.logScreenView(SCREEN_NAME)
        isFavorite(FavoriteType.CONSTRUCTOR, key.constructorId)
            .onEach { favorite -> setState { copy(isFavorite = favorite) } }
            .launchIn(viewModelScope)
        load()
    }

    override fun onIntent(intent: ConstructorDetailsIntent) {
        when (intent) {
            ConstructorDetailsIntent.Retry -> load()
            ConstructorDetailsIntent.ToggleFavorite -> toggle()
            ConstructorDetailsIntent.OpenWikipedia -> currentState.details?.constructor?.wikiUrl?.let {
                sendEffect(ConstructorDetailsEffect.OpenUrl(it.toHttps()))
            }
        }
    }

    private fun load() {
        setState { copy(isLoading = true, error = null) }
        viewModelScope.launch {
            performance.trace(TRACE_LOAD) {
                when (val result = getConstructorDetails(key.constructorId)) {
                    is AppResult.Success -> setState { copy(isLoading = false, details = result.data) }
                    is AppResult.Failure -> setState { copy(isLoading = false, error = result.error) }
                }
            }
        }
    }

    private fun toggle() {
        val details = currentState.details ?: return
        viewModelScope.launch {
            val item = FavoriteItem(
                type = FavoriteType.CONSTRUCTOR,
                id = details.constructor.id,
                name = details.constructor.name,
                imageUrl = details.imageUrl,
            )
            val result = toggleFavorite(item)
            if (result is AppResult.Success) sendEffect(ConstructorDetailsEffect.FavoriteChanged(added = result.data))
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(key: ConstructorDetailsKey): ConstructorDetailsViewModel
    }

    private companion object {
        const val TRACE_LOAD = "constructor_details_load"
        const val SCREEN_NAME = "constructor_details"
    }
}
