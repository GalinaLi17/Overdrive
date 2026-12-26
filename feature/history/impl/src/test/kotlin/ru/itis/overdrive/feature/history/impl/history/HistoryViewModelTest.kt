package ru.itis.overdrive.feature.history.impl.history

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import ru.itis.overdrive.core.analytics.AnalyticsTracker
import ru.itis.overdrive.core.analytics.PerformanceTracker
import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.model.Constructor
import ru.itis.overdrive.core.domain.model.ConstructorChampion
import ru.itis.overdrive.core.domain.model.ConstructorStanding
import ru.itis.overdrive.core.domain.model.Driver
import ru.itis.overdrive.core.domain.model.DriverChampion
import ru.itis.overdrive.core.domain.model.DriverStanding
import ru.itis.overdrive.core.domain.model.Race
import ru.itis.overdrive.core.domain.model.RaceResults
import ru.itis.overdrive.core.domain.model.WikiSummary
import ru.itis.overdrive.core.domain.repository.HistoryRepository
import ru.itis.overdrive.core.domain.repository.SeasonRepository
import ru.itis.overdrive.core.domain.usecase.history.GetLegendOfDayUseCase
import ru.itis.overdrive.core.domain.usecase.history.GetSeasonsArchiveUseCase
import ru.itis.overdrive.core.domain.usecase.history.SearchDriversAndTeamsUseCase
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {

    private val dispatcher: TestDispatcher = UnconfinedTestDispatcher()
    private val senna = Driver(id = "senna", givenName = "Ayrton", familyName = "Senna", nationality = "Brazilian")
    private val history = FakeHistory(senna)
    private val season = EmptySeason()
    private val clock = Clock.fixed(Instant.parse("2026-12-19T12:00:00Z"), ZoneOffset.UTC)

    private val performance = RecordingPerformance()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun createViewModel() = HistoryViewModel(
        getLegendOfDay = GetLegendOfDayUseCase(history),
        getArchive = GetSeasonsArchiveUseCase(history, season),
        search = SearchDriversAndTeamsUseCase(history),
        clock = clock,
        analytics = NoOpAnalytics,
        performance = performance,
    )

    @Test
    fun `loads archive and legend of the day`() {
        val viewModel = createViewModel()

        val state = viewModel.state.value
        assertEquals(listOf(1991, 1990, 1988), state.archive.map { it.season })
        assertEquals("senna", state.legend?.driver?.id)
        assertEquals(listOf(1988, 1990, 1991), state.legend?.titleYears)
        assertEquals(listOf("history_load"), performance.completed)
    }

    @Test
    fun `search runs after user stops typing`() = runTest(dispatcher) {
        val viewModel = createViewModel()

        viewModel.onIntent(HistoryIntent.QueryChanged("senn"))
        assertTrue(viewModel.state.value.isSearchMode)
        assertTrue(viewModel.state.value.searchResults.isEmpty)

        advanceTimeBy(SEARCH_WAIT_MS)

        assertEquals(listOf("senna"), viewModel.state.value.searchResults.drivers.map { it.id })
    }

    @Test
    fun `archive error is shown`() {
        history.champions = AppResult.Failure(AppError.NoInternet)

        val viewModel = createViewModel()

        assertEquals(AppError.NoInternet, viewModel.state.value.archiveError)
    }

    @Test
    fun `clearing input cancels search and resets the results`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        viewModel.onIntent(HistoryIntent.QueryChanged("senna"))
        viewModel.onIntent(HistoryIntent.ClearQuery)

        advanceTimeBy(SEARCH_WAIT_MS)

        assertEquals("", viewModel.state.value.query)
        assertFalse(viewModel.state.value.isSearching)
        assertTrue(viewModel.state.value.searchResults.isEmpty)
    }

    @Test
    fun `same query can be retried after an error`() = runTest(dispatcher) {
        history.driversResult = AppResult.Failure(AppError.NoInternet)
        val viewModel = createViewModel()
        viewModel.onIntent(HistoryIntent.QueryChanged("senna"))
        advanceTimeBy(SEARCH_WAIT_MS)
        assertEquals(AppError.NoInternet, viewModel.state.value.searchError)

        history.driversResult = AppResult.Success(listOf(senna))
        viewModel.onIntent(HistoryIntent.QueryChanged("senna"))
        advanceTimeBy(SEARCH_WAIT_MS)

        assertEquals(null, viewModel.state.value.searchError)
        assertEquals(listOf("senna"), viewModel.state.value.searchResults.drivers.map { it.id })
    }

    private class FakeHistory(driver: Driver) : HistoryRepository {
        var champions: AppResult<List<DriverChampion>> =
            AppResult.Success(listOf(1988, 1990, 1991).map { DriverChampion(it, driver) })
        var driversResult: AppResult<List<Driver>> = AppResult.Success(listOf(driver))

        override suspend fun getDriverChampions() = champions
        override suspend fun getConstructorChampions(): AppResult<List<ConstructorChampion>> =
            AppResult.Success(emptyList())
        override suspend fun getAllDrivers(): AppResult<List<Driver>> = driversResult
        override suspend fun getAllConstructors(): AppResult<List<Constructor>> = AppResult.Success(emptyList())
        override suspend fun getWikiSummary(wikiUrl: String): AppResult<WikiSummary> =
            AppResult.Failure(AppError.NotFound)
        override suspend fun warmUpCache(): AppResult<Unit> = AppResult.Success(Unit)
    }

    private class EmptySeason : SeasonRepository {
        override suspend fun getSchedule(season: Int?, forceRefresh: Boolean): AppResult<List<Race>> =
            AppResult.Success(emptyList())
        override suspend fun getDriverStandings(season: Int?, forceRefresh: Boolean): AppResult<List<DriverStanding>> =
            AppResult.Success(emptyList())
        override suspend fun getConstructorStandings(
            season: Int?,
            forceRefresh: Boolean,
        ): AppResult<List<ConstructorStanding>> = AppResult.Success(emptyList())
        override suspend fun getRaceResults(season: Int, round: Int): AppResult<RaceResults> =
            AppResult.Failure(AppError.NotFound)
    }

    private class RecordingPerformance : PerformanceTracker {
        val completed = mutableListOf<String>()

        override suspend fun trace(name: String, block: suspend () -> Unit) {
            block()
            completed += name
        }
    }

    private object NoOpAnalytics : AnalyticsTracker {
        override fun logScreenView(screenName: String) = Unit
        override fun logEvent(name: String, params: Map<String, String>) = Unit
    }

    private companion object {
        const val SEARCH_WAIT_MS = 400L
    }
}
