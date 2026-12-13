package ru.itis.overdrive.core.common.result

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppResultTest {

    @Test
    fun `map transforms data of success`() {
        val result: AppResult<Int> = AppResult.Success(2)

        val mapped = result.map { it * 10 }

        assertEquals(AppResult.Success(20), mapped)
    }

    @Test
    fun `map keeps failure unchanged`() {
        val result: AppResult<Int> = AppResult.Failure(AppError.NoInternet)

        val mapped = result.map { it * 10 }

        assertEquals(AppResult.Failure(AppError.NoInternet), mapped)
    }

    @Test
    fun `getOrNull returns data for success and null for failure`() {
        assertEquals("data", AppResult.Success("data").getOrNull())
        assertNull(AppResult.Failure(AppError.NotFound).getOrNull())
    }

    @Test
    fun `zip combines two successes`() {
        val result = AppResult.Success(2).zip(AppResult.Success(3)) { a, b -> a + b }

        assertEquals(AppResult.Success(5), result)
    }

    @Test
    fun `zip returns first failure`() {
        val result = AppResult.Success(2).zip(AppResult.Failure(AppError.RateLimited)) { a, _: Int -> a }

        assertEquals(AppResult.Failure(AppError.RateLimited), result)
    }

    @Test
    fun `flatMap can turn success into failure`() {
        val result = AppResult.Success(0).flatMap { value ->
            if (value == 0) AppResult.Failure(AppError.NotFound) else AppResult.Success(value)
        }

        assertEquals(AppResult.Failure(AppError.NotFound), result)
    }
}
