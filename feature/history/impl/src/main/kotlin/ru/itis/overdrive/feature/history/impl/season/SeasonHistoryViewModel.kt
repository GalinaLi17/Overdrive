package ru.itis.overdrive.feature.history.impl.season

import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import ru.itis.overdrive.core.analytics.AnalyticsTracker
import ru.itis.overdrive.core.analytics.PerformanceTracker
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.common.result.getOrNull
import ru.itis.overdrive.core.domain.usecase.season.GetConstructorStandingsUseCase
import ru.itis.overdrive.core.domain.usecase.season.GetDriverStandingsUseCase
import ru.itis.overdrive.core.mvi.MviViewModel
import ru.itis.overdrive.feature.history.api.SeasonHistoryKey

// те же use case'ы, что и в сезоне, только с конкретным годом
@HiltViewModel(assistedFactory = SeasonHistoryViewModel.Factory::class)
class SeasonHistoryViewModel @AssistedInject constructor(
    @Assisted private val key: SeasonHistoryKey,
    private val getDriverStandings: GetDriverStandingsUseCase,
    private val getConstructorStandings: GetConstructorStandingsUseCase,
    analytics: AnalyticsTracker,
    private val performance: PerformanceTracker,
) : MviViewModel<SeasonHistoryState, SeasonHistoryIntent, SeasonHistoryEffect>(SeasonHistoryState()) {

    init {
        analytics.logScreenView(SCREEN_NAME)
        load()
    }

    override fun onIntent(intent: SeasonHistoryIntent) {
        when (intent) {
            SeasonHistoryIntent.Retry -> load()
            is SeasonHistoryIntent.SelectTab -> setState { copy(selectedTab = intent.tab) }
            is SeasonHistoryIntent.DriverClicked -> sendEffect(SeasonHistoryEffect.OpenDriver(intent.driverId))
            is SeasonHistoryIntent.ConstructorClicked ->
                sendEffect(SeasonHistoryEffect.OpenConstructor(intent.constructorId))
        }
    }

    private fun load() {
        setState { copy(isLoading = true, error = null) }
        viewModelScope.launch {
            performance.trace(TRACE_LOAD) {
                val constructorsDeferred = async { getConstructorStandings(season = key.season) }
                val driversResult = getDriverStandings(season = key.season)
                val constructorsResult = constructorsDeferred.await()
                setState {
                    copy(
                        isLoading = false,
                        drivers = driversResult.getOrNull().orEmpty(),
                        constructors = constructorsResult.getOrNull().orEmpty(),
                        error = (driversResult as? AppResult.Failure)?.error,
                    )
                }
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(key: SeasonHistoryKey): SeasonHistoryViewModel
    }

    private companion object {
        const val TRACE_LOAD = "season_history_load"
        const val SCREEN_NAME = "season_history"
    }
}
