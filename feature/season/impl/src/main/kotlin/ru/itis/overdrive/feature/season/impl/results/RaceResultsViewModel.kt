package ru.itis.overdrive.feature.season.impl.results

import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import ru.itis.overdrive.core.analytics.AnalyticsTracker
import ru.itis.overdrive.core.analytics.PerformanceTracker
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.usecase.season.GetRaceResultsUseCase
import ru.itis.overdrive.core.mvi.MviViewModel
import ru.itis.overdrive.feature.season.api.RaceResultsKey

// сезон и этап приходят из ключа навигации, поэтому тут assisted inject
@HiltViewModel(assistedFactory = RaceResultsViewModel.Factory::class)
class RaceResultsViewModel @AssistedInject constructor(
    @Assisted private val key: RaceResultsKey,
    private val getRaceResults: GetRaceResultsUseCase,
    analytics: AnalyticsTracker,
    private val performance: PerformanceTracker,
) : MviViewModel<RaceResultsState, RaceResultsIntent, RaceResultsEffect>(RaceResultsState()) {

    init {
        analytics.logScreenView(SCREEN_NAME)
        load()
    }

    override fun onIntent(intent: RaceResultsIntent) {
        when (intent) {
            RaceResultsIntent.Retry -> load()
            is RaceResultsIntent.DriverClicked -> sendEffect(RaceResultsEffect.OpenDriver(intent.driverId))
        }
    }

    private fun load() {
        setState { copy(isLoading = true, error = null) }
        viewModelScope.launch {
            performance.trace(TRACE_LOAD) {
                when (val result = getRaceResults(key.season, key.round)) {
                    is AppResult.Success -> setState { copy(isLoading = false, results = result.data) }
                    is AppResult.Failure -> setState { copy(isLoading = false, error = result.error) }
                }
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(key: RaceResultsKey): RaceResultsViewModel
    }

    private companion object {
        const val TRACE_LOAD = "race_results_load"
        const val SCREEN_NAME = "race_results"
    }
}
