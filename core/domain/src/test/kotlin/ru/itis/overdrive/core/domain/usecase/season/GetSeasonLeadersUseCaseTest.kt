package ru.itis.overdrive.core.domain.usecase.season

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.fake.FakeSeasonRepository
import ru.itis.overdrive.core.domain.fake.TestData
import ru.itis.overdrive.core.domain.model.SeasonLeaders

class GetSeasonLeadersUseCaseTest {

    private val repository = FakeSeasonRepository()
    private val getLeaders = GetSeasonLeadersUseCase(repository)

    @Test
    fun `finds leaders and gap to second place`() = runTest {
        repository.driverStandings = AppResult.Success(
            listOf(TestData.driverStanding(2, 400.0), TestData.driverStanding(1, 437.0)),
        )
        repository.constructorStandings = AppResult.Success(
            listOf(TestData.constructorStanding(1, 666.0), TestData.constructorStanding(2, 600.0)),
        )

        val leaders = (getLeaders() as AppResult.Success<SeasonLeaders>).data

        assertEquals(1, leaders.driverLeader?.position)
        assertEquals(37.0, leaders.gapToSecond ?: 0.0, 0.001)
        assertEquals("team1", leaders.constructorLeader?.constructor?.id)
    }

    @Test
    fun `driver standings error is returned`() = runTest {
        repository.driverStandings = AppResult.Failure(AppError.NoInternet)

        assertEquals(AppResult.Failure(AppError.NoInternet), getLeaders())
    }

    @Test
    fun `constructor standings error keeps driver leader`() = runTest {
        repository.driverStandings = AppResult.Success(listOf(TestData.driverStanding(1, 10.0)))
        repository.constructorStandings = AppResult.Failure(AppError.NoInternet)

        val leaders = (getLeaders() as AppResult.Success<SeasonLeaders>).data

        assertEquals(1, leaders.driverLeader?.position)
        assertNull(leaders.gapToSecond)
        assertNull(leaders.constructorLeader)
    }
}
