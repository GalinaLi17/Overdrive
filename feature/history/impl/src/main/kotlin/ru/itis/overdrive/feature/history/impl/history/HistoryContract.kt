package ru.itis.overdrive.feature.history.impl.history

import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.core.domain.model.Legend
import ru.itis.overdrive.core.domain.model.SearchResults
import ru.itis.overdrive.core.domain.model.SeasonSummary
import ru.itis.overdrive.core.mvi.UiEffect
import ru.itis.overdrive.core.mvi.UiIntent
import ru.itis.overdrive.core.mvi.UiState

data class HistoryState(
    val legend: Legend? = null,
    val isArchiveLoading: Boolean = true,
    val archiveError: AppError? = null,
    val archive: List<SeasonSummary> = emptyList(),
    val query: String = "",
    val isSearching: Boolean = false,
    val searchError: AppError? = null,
    val searchResults: SearchResults = SearchResults.EMPTY,
) : UiState {
    // пока строка поиска пустая — показываю легенду и архив, иначе результаты поиска
    val isSearchMode: Boolean get() = query.isNotBlank()
}

sealed interface HistoryIntent : UiIntent {
    data class QueryChanged(val query: String) : HistoryIntent
    data object ClearQuery : HistoryIntent
    data object RetryArchive : HistoryIntent
    data class SeasonClicked(val season: Int) : HistoryIntent
    data class DriverClicked(val driverId: String) : HistoryIntent
    data class ConstructorClicked(val constructorId: String) : HistoryIntent
}

sealed interface HistoryEffect : UiEffect {
    data class OpenSeason(val season: Int) : HistoryEffect
    data class OpenDriver(val driverId: String) : HistoryEffect
    data class OpenConstructor(val constructorId: String) : HistoryEffect
}
