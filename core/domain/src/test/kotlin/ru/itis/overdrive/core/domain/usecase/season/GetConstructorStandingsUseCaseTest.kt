package ru.itis.overdrive.core.domain.usecase.season

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.fake.FakeSeasonRepository
import ru.itis.overdrive.core.domain.fake.TestData
import ru.itis.overdrive.core.domain.model.ConstructorStanding

class GetConstructorStandingsUseCaseTest {

    private val repository = FakeSeasonRepository()
    private val getStandings = GetConstructorStandingsUseCase(repository)

    @Test
    fun `returns standings sorted by position`() = runTest {
        repository.constructorStandings = AppResult.Success(
            listOf(TestData.constructorStanding(2, 5.0), TestData.constructorStanding(1, 9.0)),
        )

        val result = getStandings(season = null)

        assertEquals(listOf(1, 2), (result as AppResult.Success<List<ConstructorStanding>>).data.map { it.position })
    }

    @Test
    fun `passes error through`() = runTest {
        repository.constructorStandings = AppResult.Failure(AppError.RateLimited)

        assertEquals(AppResult.Failure(AppError.RateLimited), getStandings(season = 2000))
    }
}
