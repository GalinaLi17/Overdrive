package ru.itis.overdrive.core.domain.usecase.season

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.fake.FakeSeasonRepository
import ru.itis.overdrive.core.domain.fake.TestData

class GetCurrentScheduleUseCaseTest {

    @Test
    fun `requests current season and passes forceRefresh`() = runTest {
        val repository = FakeSeasonRepository()
        val races = listOf(TestData.race(1, "2026-03-08T04:00:00Z"))
        repository.schedule = AppResult.Success(races)

        val result = GetCurrentScheduleUseCase(repository)(forceRefresh = true)

        assertEquals(AppResult.Success(races), result)
        assertEquals(listOf<Int?>(null), repository.requestedSeasons)
        assertEquals(true, repository.lastForceRefresh)
    }
}
