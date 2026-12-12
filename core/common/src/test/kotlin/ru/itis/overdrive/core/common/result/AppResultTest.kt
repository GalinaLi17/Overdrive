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
}
