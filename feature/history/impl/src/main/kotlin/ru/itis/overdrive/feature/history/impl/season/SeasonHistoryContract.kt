package ru.itis.overdrive.feature.history.impl.season

import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.core.domain.model.ConstructorStanding
import ru.itis.overdrive.core.domain.model.DriverStanding
import ru.itis.overdrive.core.mvi.UiEffect
import ru.itis.overdrive.core.mvi.UiIntent
import ru.itis.overdrive.core.mvi.UiState

enum class SeasonHistoryTab { DRIVERS, CONSTRUCTORS }

data class SeasonHistoryState(
    val isLoading: Boolean = true,
    val error: AppError? = null,
    val drivers: List<DriverStanding> = emptyList(),
    val constructors: List<ConstructorStanding> = emptyList(),
    val selectedTab: SeasonHistoryTab = SeasonHistoryTab.DRIVERS,
) : UiState

sealed interface SeasonHistoryIntent : UiIntent {
    data object Retry : SeasonHistoryIntent
    data class SelectTab(val tab: SeasonHistoryTab) : SeasonHistoryIntent
    data class DriverClicked(val driverId: String) : SeasonHistoryIntent
    data class ConstructorClicked(val constructorId: String) : SeasonHistoryIntent
}

sealed interface SeasonHistoryEffect : UiEffect {
    data class OpenDriver(val driverId: String) : SeasonHistoryEffect
    data class OpenConstructor(val constructorId: String) : SeasonHistoryEffect
}
