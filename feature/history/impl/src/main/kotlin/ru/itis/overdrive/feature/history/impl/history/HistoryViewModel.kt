package ru.itis.overdrive.feature.history.impl.history

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import ru.itis.overdrive.core.analytics.AnalyticsTracker
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.common.result.getOrNull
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
) : MviViewModel<HistoryState, HistoryIntent, HistoryEffect>(HistoryState()) {

    private val queryFlow = MutableStateFlow("")

    init {
        analytics.logScreenView(SCREEN_NAME)
        loadArchiveAndLegend()
        observeSearch()
    }

    override fun onIntent(intent: HistoryIntent) {
        when (intent) {
            is HistoryIntent.QueryChanged -> {
                setState { copy(query = intent.query) }
                queryFlow.value = intent.query
            }
            HistoryIntent.ClearQuery -> {
                setState { copy(query = "") }
                queryFlow.value = ""
            }
            HistoryIntent.RetryArchive -> loadArchiveAndLegend()
            is HistoryIntent.SeasonClicked -> sendEffect(HistoryEffect.OpenSeason(intent.season))
            is HistoryIntent.DriverClicked -> sendEffect(HistoryEffect.OpenDriver(intent.driverId))
            is HistoryIntent.ConstructorClicked -> sendEffect(HistoryEffect.OpenConstructor(intent.constructorId))
        }
    }

    private fun loadArchiveAndLegend() {
        setState { copy(isArchiveLoading = true, archiveError = null) }
        viewModelScope.launch {
            // сначала архив, потом легенда: легенде нужны те же чемпионы, и они уже будут в кэше
            when (val result = getArchive(clock.instant())) {
                is AppResult.Success -> setState { copy(isArchiveLoading = false, archive = result.data) }
                is AppResult.Failure -> setState { copy(isArchiveLoading = false, archiveError = result.error) }
            }
            val legend = getLegendOfDay(LocalDate.now(clock)).getOrNull()
            if (legend != null) setState { copy(legend = legend) }
        }
    }

    // ищу не на каждую букву, а когда пользователь перестал печатать на 300 мс
    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    private fun observeSearch() {
        queryFlow
            .debounce(SEARCH_DEBOUNCE_MS)
            .distinctUntilChanged()
            .filter { it.isNotBlank() }
            .onEach { setState { copy(isSearching = true, searchError = null) } }
            .mapLatest { query -> search(query) }
            .onEach { result ->
                when (result) {
                    is AppResult.Success -> setState { copy(isSearching = false, searchResults = result.data) }
                    is AppResult.Failure -> setState { copy(isSearching = false, searchError = result.error) }
                }
            }
            .launchIn(viewModelScope)
    }

    private companion object {
        const val SCREEN_NAME = "history"
        const val SEARCH_DEBOUNCE_MS = 300L
    }
}
