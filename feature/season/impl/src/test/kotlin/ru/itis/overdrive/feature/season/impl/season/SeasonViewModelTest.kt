package ru.itis.overdrive.feature.season.impl.season

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.usecase.season.GetConstructorStandingsUseCase
import ru.itis.overdrive.core.domain.usecase.season.GetCurrentScheduleUseCase
import ru.itis.overdrive.core.domain.usecase.season.GetDriverStandingsUseCase
import ru.itis.overdrive.core.domain.usecase.season.GetNextRaceUseCase
import ru.itis.overdrive.core.domain.usecase.season.GetSeasonLeadersUseCase
import ru.itis.overdrive.feature.season.impl.FakeSeasonRepository
import ru.itis.overdrive.feature.season.impl.RecordingAnalytics
import ru.itis.overdrive.feature.season.impl.RecordingPerformance
import ru.itis.overdrive.feature.season.impl.SeasonTestData
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class SeasonViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val repository = FakeSeasonRepository()
    private val analytics = RecordingAnalytics()
    private val performance = RecordingPerformance()
    private val clock = Clock.fixed(Instant.parse("2026-03-15T12:00:00Z"), ZoneOffset.UTC)

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository.schedule = AppResult.Success(listOf(SeasonTestData.pastRace, SeasonTestData.nextRace))
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun createViewModel() = SeasonViewModel(
        useCases = SeasonUseCases(
            getSchedule = GetCurrentScheduleUseCase(repository),
            getLeaders = GetSeasonLeadersUseCase(repository),
            getDriverStandings = GetDriverStandingsUseCase(repository),
            getConstructorStandings = GetConstructorStandingsUseCase(repository),
            getNextRace = GetNextRaceUseCase(),
        ),
        clock = clock,
        analytics = analytics,
        performance = performance,
    )

    @Test
    fun `loads season and records opening and loading`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        runCurrent()

        assertFalse(viewModel.state.value.isLoading)
        assertTrue(viewModel.state.value.hasContent)
        assertEquals(listOf(RaceStatus.PAST, RaceStatus.NEXT), viewModel.state.value.races.map { it.status })
        assertEquals(listOf("season"), analytics.screens)
        assertEquals(listOf("season_load"), performance.completed)
    }

    @Test
    fun `refresh requests fresh data and finishes refreshing`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        runCurrent()

        viewModel.onIntent(SeasonIntent.Refresh)
        assertTrue(viewModel.state.value.isRefreshing)
        runCurrent()

        assertTrue(repository.lastScheduleForceRefresh)
        assertFalse(viewModel.state.value.isRefreshing)
        assertEquals(listOf("season_load", "season_refresh"), performance.completed)
    }

    @Test
    fun `shows error and recovers after retry`() = runTest(dispatcher) {
        repository.schedule = AppResult.Failure(AppError.NoInternet)
        repository.drivers = AppResult.Failure(AppError.NoInternet)
        val viewModel = createViewModel()
        runCurrent()
        assertEquals(AppError.NoInternet, viewModel.state.value.error)

        repository.schedule = AppResult.Success(listOf(SeasonTestData.pastRace))
        repository.drivers = AppResult.Success(emptyList())
        viewModel.onIntent(SeasonIntent.Retry)
        runCurrent()

        assertEquals(null, viewModel.state.value.error)
        assertTrue(viewModel.state.value.hasContent)
    }

    @Test
    fun `only completed race opens results`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        runCurrent()

        viewModel.effects.test {
            viewModel.onIntent(SeasonIntent.RaceClicked(RaceItem(SeasonTestData.nextRace, RaceStatus.NEXT)))
            runCurrent()
            expectNoEvents()

            val race = SeasonTestData.pastRace
            viewModel.onIntent(SeasonIntent.RaceClicked(RaceItem(race, RaceStatus.PAST)))
            runCurrent()
            assertEquals(SeasonEffect.OpenRaceResults(race.season, race.round), awaitItem())
        }
    }

    @Test
    fun `back from drivers or constructors restores calendar without loading again`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        runCurrent()
        val races = viewModel.state.value.races

        listOf(SeasonTab.DRIVERS, SeasonTab.CONSTRUCTORS).forEach { tab ->
            viewModel.onIntent(SeasonIntent.SelectTab(tab))
            assertEquals(tab, viewModel.state.value.selectedTab)

            viewModel.onIntent(SeasonIntent.BackToCalendar)
            assertEquals(SeasonTab.CALENDAR, viewModel.state.value.selectedTab)
            assertEquals(races, viewModel.state.value.races)
        }

        runCurrent()
        assertEquals(listOf("season_load"), performance.completed)
    }
}
