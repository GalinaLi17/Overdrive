package ru.itis.overdrive.feature.season.impl.season

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import ru.itis.overdrive.core.analytics.AnalyticsTracker
import ru.itis.overdrive.core.analytics.PerformanceTracker
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.common.result.getOrNull
import ru.itis.overdrive.core.mvi.MviViewModel
import java.time.Clock
import javax.inject.Inject

@HiltViewModel
class SeasonViewModel @Inject constructor(
    private val useCases: SeasonUseCases,
    private val clock: Clock,
    analytics: AnalyticsTracker,
    private val performance: PerformanceTracker,
) : MviViewModel<SeasonState, SeasonIntent, SeasonEffect>(SeasonState()) {

    init {
        analytics.logScreenView(SCREEN_NAME)
        load(forceRefresh = false)
    }

    override fun onIntent(intent: SeasonIntent) {
        when (intent) {
            SeasonIntent.Refresh -> load(forceRefresh = true)
            SeasonIntent.Retry -> {
                setState { copy(isLoading = true, error = null) }
                load(forceRefresh = true)
            }
            SeasonIntent.BackToCalendar -> setState { copy(selectedTab = SeasonTab.CALENDAR) }
            is SeasonIntent.SelectTab -> setState { copy(selectedTab = intent.tab) }
            is SeasonIntent.RaceClicked -> openRace(intent.item)
            is SeasonIntent.DriverClicked -> sendEffect(SeasonEffect.OpenDriver(intent.driverId))
            is SeasonIntent.ConstructorClicked -> sendEffect(SeasonEffect.OpenConstructor(intent.constructorId))
        }
    }

    private fun openRace(item: RaceItem) {
        // у будущих гонок результатов ещё нет
        if (item.status == RaceStatus.PAST) {
            sendEffect(SeasonEffect.OpenRaceResults(item.race.season, item.race.round))
        }
    }

    private fun load(forceRefresh: Boolean) {
        if (forceRefresh && currentState.hasContent) setState { copy(isRefreshing = true) }
        viewModelScope.launch {
            performance.trace(if (forceRefresh) TRACE_REFRESH else TRACE_LOAD) {
                // календарь и лидеры грузятся параллельно, а таблицы потом берутся уже из кэша,
                // иначе при обновлении одни и те же standings запрашивались бы дважды
                val scheduleDeferred = async { useCases.getSchedule(forceRefresh) }
                val leadersResult = useCases.getLeaders(forceRefresh)
                val scheduleResult = scheduleDeferred.await()
                val driversResult = useCases.getDriverStandings(season = null)
                val constructorsResult = useCases.getConstructorStandings(season = null)

                val races = scheduleResult.getOrNull().orEmpty()
                val nextRace = useCases.getNextRace(races, clock.instant(), clock.zone)
                val error = listOf(scheduleResult, driversResult)
                    .filterIsInstance<AppResult.Failure>()
                    .firstOrNull()
                    ?.error

                setState {
                    copy(
                        isLoading = false,
                        isRefreshing = false,
                        season = races.firstOrNull()?.season ?: season,
                        leaders = leadersResult.getOrNull() ?: leaders,
                        nextRace = if (races.isEmpty()) this.nextRace else nextRace,
                        races = buildRaceItems(races, nextRace).ifEmpty { this.races },
                        drivers = driversResult.getOrNull() ?: drivers,
                        constructors = constructorsResult.getOrNull() ?: constructors,
                        // ошибку показываю на весь экран, только если показать вообще нечего
                        error = if (races.isEmpty() && driversResult.getOrNull().isNullOrEmpty()) error else null,
                    )
                }
            }
        }
    }

    private companion object {
        const val TRACE_LOAD = "season_load"
        const val TRACE_REFRESH = "season_refresh"
        const val SCREEN_NAME = "season"
    }
}
