package ru.itis.overdrive.feature.history.impl.history

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import ru.itis.overdrive.core.analytics.AnalyticsTracker
import ru.itis.overdrive.core.analytics.PerformanceTracker
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.common.result.getOrNull
import ru.itis.overdrive.core.domain.model.SearchResults
import ru.itis.overdrive.core.domain.usecase.history.GetLegendOfDayUseCase
import ru.itis.overdrive.core.domain.usecase.history.GetSeasonsArchiveUseCase
import ru.itis.overdrive.core.domain.usecase.history.SearchDriversAndTeamsUseCase
import ru.itis.overdrive.core.mvi.MviViewModel
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val getLegendOfDay: GetLegendOfDayUseCase,
    private val getArchive: GetSeasonsArchiveUseCase,
    private val search: SearchDriversAndTeamsUseCase,
    private val clock: Clock,
    analytics: AnalyticsTracker,
    private val performance: PerformanceTracker,
) : MviViewModel<HistoryState, HistoryIntent, HistoryEffect>(HistoryState()) {

    private var searchJob: Job? = null

    init {
        analytics.logScreenView(SCREEN_NAME)
        loadArchiveAndLegend()
    }

    override fun onIntent(intent: HistoryIntent) {
        when (intent) {
            is HistoryIntent.QueryChanged -> searchFor(intent.query)
            HistoryIntent.ClearQuery -> searchFor("")
            HistoryIntent.RetryArchive -> loadArchiveAndLegend()
            is HistoryIntent.SeasonClicked -> sendEffect(HistoryEffect.OpenSeason(intent.season))
            is HistoryIntent.DriverClicked -> sendEffect(HistoryEffect.OpenDriver(intent.driverId))
            is HistoryIntent.ConstructorClicked -> sendEffect(HistoryEffect.OpenConstructor(intent.constructorId))
        }
    }

    private fun loadArchiveAndLegend() {
        setState { copy(isArchiveLoading = true, archiveError = null) }
        viewModelScope.launch {
            performance.trace(TRACE_LOAD) {
                // сначала архив, потом легенда: легенде нужны те же чемпионы, и они уже будут в кэше
                when (val result = getArchive(clock.instant())) {
                    is AppResult.Success -> setState { copy(isArchiveLoading = false, archive = result.data) }
                    is AppResult.Failure -> setState { copy(isArchiveLoading = false, archiveError = result.error) }
                }
                val legend = getLegendOfDay(LocalDate.now(clock)).getOrNull()
                if (legend != null) setState { copy(legend = legend) }
            }
        }
    }

    // отменяю старый поиск, когда изменился запрос, и жду 300 мс перед новым
    private fun searchFor(query: String) {
        searchJob?.cancel()
        setState {
            copy(
                query = query,
                isSearching = query.isNotBlank(),
                searchError = null,
                searchResults = SearchResults.EMPTY,
            )
        }
        if (query.isBlank()) return
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            val result = search(query)
            currentCoroutineContext().ensureActive()
            when (result) {
                is AppResult.Success -> setState { copy(isSearching = false, searchResults = result.data) }
                is AppResult.Failure -> setState { copy(isSearching = false, searchError = result.error) }
            }
        }
    }

    private companion object {
        const val TRACE_LOAD = "history_load"
        const val SCREEN_NAME = "history"
        const val SEARCH_DEBOUNCE_MS = 300L
    }
}
