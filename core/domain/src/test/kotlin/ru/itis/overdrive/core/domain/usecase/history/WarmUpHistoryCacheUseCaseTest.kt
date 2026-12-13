package ru.itis.overdrive.core.domain.usecase.history

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.fake.FakeHistoryRepository

class WarmUpHistoryCacheUseCaseTest {

    @Test
    fun `delegates to repository and returns its result`() = runTest {
        val repository = FakeHistoryRepository().apply { warmUpResult = AppResult.Failure(AppError.RateLimited) }

        val result = WarmUpHistoryCacheUseCase(repository)()

        assertEquals(1, repository.warmUpCalls)
        assertEquals(AppResult.Failure(AppError.RateLimited), result)
    }
}
