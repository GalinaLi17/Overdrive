package ru.itis.overdrive.core.domain.usecase.history

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.fake.FakeHistoryRepository
import ru.itis.overdrive.core.domain.fake.TestData
import ru.itis.overdrive.core.domain.model.DriverChampion
import ru.itis.overdrive.core.domain.model.Legend
import ru.itis.overdrive.core.domain.model.WikiSummary
import java.time.LocalDate

class GetLegendOfDayUseCaseTest {

    private val repository = FakeHistoryRepository()
    private val getLegend = GetLegendOfDayUseCase(repository)

    private val senna = TestData.driver("senna")
    private val prost = TestData.driver("prost")

    init {
        repository.driverChampions = AppResult.Success(
            listOf(
                DriverChampion(1988, senna),
                DriverChampion(1985, prost),
                DriverChampion(1990, senna),
                DriverChampion(1986, prost),
                DriverChampion(1991, senna),
            ),
        )
        repository.wikiSummary = AppResult.Success(WikiSummary("Bio", "https://img", null))
    }

    private suspend fun legendOn(date: String) = (getLegend(LocalDate.parse(date)) as AppResult.Success<Legend>).data

    @Test
    fun `same day gives same legend`() = runTest {
        assertEquals(legendOn("2026-12-13"), legendOn("2026-12-13"))
    }

    @Test
    fun `next day gives next champion and titles are grouped`() = runTest {
        // Чемпионы по id: [prost, senna]. День N и N+1 дают разных.
        val first = legendOn("2026-12-13")
        val second = legendOn("2026-12-14")

        assertEquals(setOf("prost", "senna"), setOf(first.driver.id, second.driver.id))
        val sennaLegend = if (first.driver.id == "senna") first else second
        assertEquals(listOf(1988, 1990, 1991), sennaLegend.titleYears)
        assertEquals("Bio", sennaLegend.bio)
    }

    @Test
    fun `wiki error still returns legend without bio`() = runTest {
        repository.wikiSummary = AppResult.Failure(AppError.NoInternet)

        assertEquals(null, legendOn("2026-12-13").bio)
    }

    @Test
    fun `no champions returns not found`() = runTest {
        repository.driverChampions = AppResult.Success(emptyList())

        assertEquals(AppResult.Failure(AppError.NotFound), getLegend(LocalDate.parse("2026-12-13")))
    }
}
