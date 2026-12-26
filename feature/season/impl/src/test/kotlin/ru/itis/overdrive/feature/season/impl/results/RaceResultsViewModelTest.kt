package ru.itis.overdrive.feature.season.impl.results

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
import org.junit.Before
import org.junit.Test
import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.model.RaceResults
import ru.itis.overdrive.core.domain.usecase.season.GetRaceResultsUseCase
import ru.itis.overdrive.feature.season.api.RaceResultsKey
import ru.itis.overdrive.feature.season.impl.FakeSeasonRepository
import ru.itis.overdrive.feature.season.impl.RecordingAnalytics
import ru.itis.overdrive.feature.season.impl.RecordingPerformance
import ru.itis.overdrive.feature.season.impl.SeasonTestData

@OptIn(ExperimentalCoroutinesApi::class)
class RaceResultsViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val repository = FakeSeasonRepository()
    private val analytics = RecordingAnalytics()
    private val performance = RecordingPerformance()
    private val race = SeasonTestData.pastRace
    private val results = RaceResults(race, listOf(SeasonTestData.otherResult, SeasonTestData.result))

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun createViewModel() = RaceResultsViewModel(
        key = RaceResultsKey(race.season, race.round),
        getRaceResults = GetRaceResultsUseCase(repository),
        analytics = analytics,
        performance = performance,
    )

    @Test
    fun `loads selected race with sorted results`() = runTest(dispatcher) {
        repository.results = AppResult.Success(results)
        val viewModel = createViewModel()
        runCurrent()

        assertEquals(race.season to race.round, repository.requestedRace)
        assertEquals(listOf(1, 2), viewModel.state.value.results?.results?.map { it.position })
        assertFalse(viewModel.state.value.isLoading)
        assertEquals(listOf("race_results"), analytics.screens)
        assertEquals(listOf("race_results_load"), performance.completed)
    }

    @Test
    fun `retry after error reloads the same race`() = runTest(dispatcher) {
        repository.results = AppResult.Failure(AppError.NoInternet)
        val viewModel = createViewModel()
        runCurrent()
        assertEquals(AppError.NoInternet, viewModel.state.value.error)

        repository.results = AppResult.Success(results)
        viewModel.onIntent(RaceResultsIntent.Retry)
        runCurrent()

        assertEquals(null, viewModel.state.value.error)
        assertEquals(race, viewModel.state.value.results?.race)
        assertEquals(List(2) { "race_results_load" }, performance.completed)
    }

    @Test
    fun `opens driver from results`() = runTest(dispatcher) {
        repository.results = AppResult.Success(results)
        val viewModel = createViewModel()
        runCurrent()
        viewModel.effects.test {
            val id = SeasonTestData.driver.id
            viewModel.onIntent(RaceResultsIntent.DriverClicked(id))
            runCurrent()
            assertEquals(RaceResultsEffect.OpenDriver(id), awaitItem())
        }
    }
}
