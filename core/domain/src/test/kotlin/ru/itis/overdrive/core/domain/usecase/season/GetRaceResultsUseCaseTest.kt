package ru.itis.overdrive.core.domain.usecase.season

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.fake.FakeSeasonRepository
import ru.itis.overdrive.core.domain.fake.TestData
import ru.itis.overdrive.core.domain.model.RaceResult
import ru.itis.overdrive.core.domain.model.RaceResults

class GetRaceResultsUseCaseTest {

    private fun result(position: Int) = RaceResult(
        position = position,
        driver = TestData.driver("d$position"),
        constructor = TestData.constructor("team"),
        points = 0.0,
        time = null,
        status = "Finished",
    )

    @Test
    fun `results are sorted by finishing position`() = runTest {
        val repository = FakeSeasonRepository()
        repository.raceResults = AppResult.Success(
            RaceResults(TestData.race(5, "2026-05-03T13:00:00Z"), listOf(result(3), result(1), result(2))),
        )

        val results = GetRaceResultsUseCase(repository)(season = 2026, round = 5)

        assertEquals(listOf(1, 2, 3), (results as AppResult.Success<RaceResults>).data.results.map { it.position })
    }
}
