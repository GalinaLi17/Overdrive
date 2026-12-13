package ru.itis.overdrive.core.domain.usecase.season

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.fake.FakeSeasonRepository
import ru.itis.overdrive.core.domain.fake.TestData
import ru.itis.overdrive.core.domain.model.DriverStanding

class GetDriverStandingsUseCaseTest {

    @Test
    fun `returns standings of requested season sorted by position`() = runTest {
        val repository = FakeSeasonRepository()
        repository.driverStandings = AppResult.Success(
            listOf(TestData.driverStanding(3, 1.0), TestData.driverStanding(1, 9.0), TestData.driverStanding(2, 5.0)),
        )

        val result = GetDriverStandingsUseCase(repository)(season = 1988)

        assertEquals(listOf(1, 2, 3), (result as AppResult.Success<List<DriverStanding>>).data.map { it.position })
        assertEquals(listOf<Int?>(1988), repository.requestedSeasons)
    }
}
