package ru.itis.overdrive.feature.season.impl.results

import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.core.domain.model.RaceResults
import ru.itis.overdrive.core.mvi.UiEffect
import ru.itis.overdrive.core.mvi.UiIntent
import ru.itis.overdrive.core.mvi.UiState

data class RaceResultsState(
    val isLoading: Boolean = true,
    val error: AppError? = null,
    val results: RaceResults? = null,
) : UiState

sealed interface RaceResultsIntent : UiIntent {
    data object Retry : RaceResultsIntent
    data class DriverClicked(val driverId: String) : RaceResultsIntent
}

sealed interface RaceResultsEffect : UiEffect {
    data class OpenDriver(val driverId: String) : RaceResultsEffect
}
