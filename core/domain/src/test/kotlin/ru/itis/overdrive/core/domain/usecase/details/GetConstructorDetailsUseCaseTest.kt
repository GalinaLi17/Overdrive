package ru.itis.overdrive.core.domain.usecase.details

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.fake.FakeDetailsRepository
import ru.itis.overdrive.core.domain.fake.TestData
import ru.itis.overdrive.core.domain.model.CareerStats
import ru.itis.overdrive.core.domain.model.ConstructorDetails

class GetConstructorDetailsUseCaseTest {

    private val repository = FakeDetailsRepository()
    private val getDetails = GetConstructorDetailsUseCase(repository)

    @Test
    fun `returns details for requested constructor`() = runTest {
        val details = ConstructorDetails(
            constructor = TestData.constructor("ferrari", "Ferrari"),
            stats = CareerStats(titles = 16, wins = 248, races = 1100, firstSeason = 1950, lastSeason = 2026),
            imageUrl = null,
            bio = "Italian team",
        )
        repository.constructorDetails = AppResult.Success(details)

        assertEquals(AppResult.Success(details), getDetails("ferrari"))
        assertEquals(listOf("ferrari"), repository.requestedIds)
    }

    @Test
    fun `passes error through`() = runTest {
        repository.constructorDetails = AppResult.Failure(AppError.NoInternet)

        assertEquals(AppResult.Failure(AppError.NoInternet), getDetails("ferrari"))
    }
}
