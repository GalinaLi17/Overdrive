package ru.itis.overdrive.feature.details.impl.driver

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
import ru.itis.overdrive.core.domain.usecase.details.GetDriverDetailsUseCase
import ru.itis.overdrive.core.domain.usecase.favorites.IsFavoriteUseCase
import ru.itis.overdrive.core.domain.usecase.favorites.ToggleFavoriteUseCase
import ru.itis.overdrive.core.mvi.MviViewModel
import ru.itis.overdrive.feature.details.api.DriverDetailsKey
import ru.itis.overdrive.feature.details.impl.common.toHttps

@HiltViewModel(assistedFactory = DriverDetailsViewModel.Factory::class)
class DriverDetailsViewModel @AssistedInject constructor(
    @Assisted private val key: DriverDetailsKey,
    private val getDriverDetails: GetDriverDetailsUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    isFavorite: IsFavoriteUseCase,
    analytics: AnalyticsTracker,
    private val performance: PerformanceTracker,
) : MviViewModel<DriverDetailsState, DriverDetailsIntent, DriverDetailsEffect>(DriverDetailsState()) {

    init {
        analytics.logScreenView(SCREEN_NAME)
        // звезда сама обновится, если пилота добавят/уберут где-то ещё
        isFavorite(FavoriteType.DRIVER, key.driverId)
            .onEach { favorite -> setState { copy(isFavorite = favorite) } }
            .launchIn(viewModelScope)
        load()
    }

    override fun onIntent(intent: DriverDetailsIntent) {
        when (intent) {
            DriverDetailsIntent.Retry -> load()
            DriverDetailsIntent.ToggleFavorite -> toggle()
            DriverDetailsIntent.OpenWikipedia -> currentState.details?.driver?.wikiUrl?.let {
                sendEffect(DriverDetailsEffect.OpenUrl(it.toHttps()))
            }
        }
    }

    private fun load() {
        setState { copy(isLoading = true, error = null) }
        viewModelScope.launch {
            performance.trace(TRACE_LOAD) {
                when (val result = getDriverDetails(key.driverId)) {
                    is AppResult.Success -> setState { copy(isLoading = false, details = result.data) }
                    is AppResult.Failure -> setState { copy(isLoading = false, error = result.error) }
                }
            }
        }
    }

    private fun toggle() {
        val details = currentState.details ?: return
        viewModelScope.launch {
            // имя и фото сохраняю в избранное, чтобы список избранного работал без интернета
            val item = FavoriteItem(
                type = FavoriteType.DRIVER,
                id = details.driver.id,
                name = details.driver.fullName,
                imageUrl = details.photoUrl,
            )
            val result = toggleFavorite(item)
            if (result is AppResult.Success) sendEffect(DriverDetailsEffect.FavoriteChanged(added = result.data))
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(key: DriverDetailsKey): DriverDetailsViewModel
    }

    private companion object {
        const val TRACE_LOAD = "driver_details_load"
        const val SCREEN_NAME = "driver_details"
    }
}
