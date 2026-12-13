package ru.itis.overdrive.core.domain.usecase.details

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.fake.FakeDetailsRepository
import ru.itis.overdrive.core.domain.fake.TestData
import ru.itis.overdrive.core.domain.model.CareerStats
import ru.itis.overdrive.core.domain.model.DriverDetails

class GetDriverDetailsUseCaseTest {

    private val repository = FakeDetailsRepository()
    private val getDetails = GetDriverDetailsUseCase(repository)

    @Test
    fun `returns details for requested driver`() = runTest {
        val details = DriverDetails(
            driver = TestData.driver("senna"),
            stats = CareerStats(titles = 3, wins = 41, races = 161, firstSeason = 1984, lastSeason = 1994),
            photoUrl = null,
            bio = "Brazilian racing driver",
        )
        repository.driverDetails = AppResult.Success(details)

        assertEquals(AppResult.Success(details), getDetails("senna"))
        assertEquals(listOf("senna"), repository.requestedIds)
    }

    @Test
    fun `passes error through`() = runTest {
        repository.driverDetails = AppResult.Failure(AppError.NotFound)

        assertEquals(AppResult.Failure(AppError.NotFound), getDetails("unknown"))
    }
}
