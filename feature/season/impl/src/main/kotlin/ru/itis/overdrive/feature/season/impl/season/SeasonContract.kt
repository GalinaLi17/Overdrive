package ru.itis.overdrive.feature.season.impl.season

import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.core.domain.model.ConstructorStanding
import ru.itis.overdrive.core.domain.model.DriverStanding
import ru.itis.overdrive.core.domain.model.NextRaceInfo
import ru.itis.overdrive.core.domain.model.Race
import ru.itis.overdrive.core.domain.model.SeasonLeaders
import ru.itis.overdrive.core.mvi.UiEffect
import ru.itis.overdrive.core.mvi.UiIntent
import ru.itis.overdrive.core.mvi.UiState

enum class SeasonTab { CALENDAR, DRIVERS, CONSTRUCTORS }

enum class RaceStatus { PAST, NEXT, UPCOMING }

data class RaceItem(val race: Race, val status: RaceStatus)

data class SeasonState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: AppError? = null,
    val season: Int? = null,
    val leaders: SeasonLeaders? = null,
    val nextRace: NextRaceInfo? = null,
    val races: List<RaceItem> = emptyList(),
    val drivers: List<DriverStanding> = emptyList(),
    val constructors: List<ConstructorStanding> = emptyList(),
    val selectedTab: SeasonTab = SeasonTab.CALENDAR,
) : UiState {
    val hasContent: Boolean get() = races.isNotEmpty() || drivers.isNotEmpty()
}

sealed interface SeasonIntent : UiIntent {
    data object Refresh : SeasonIntent
    data object Retry : SeasonIntent
    data object BackToCalendar : SeasonIntent
    data class SelectTab(val tab: SeasonTab) : SeasonIntent
    data class RaceClicked(val item: RaceItem) : SeasonIntent
    data class DriverClicked(val driverId: String) : SeasonIntent
    data class ConstructorClicked(val constructorId: String) : SeasonIntent
}

sealed interface SeasonEffect : UiEffect {
    data class OpenRaceResults(val season: Int, val round: Int) : SeasonEffect
    data class OpenDriver(val driverId: String) : SeasonEffect
    data class OpenConstructor(val constructorId: String) : SeasonEffect
}
