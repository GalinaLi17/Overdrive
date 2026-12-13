package ru.itis.overdrive.core.domain.usecase.history

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.fake.FakeHistoryRepository
import ru.itis.overdrive.core.domain.fake.FakeSeasonRepository
import ru.itis.overdrive.core.domain.fake.TestData
import ru.itis.overdrive.core.domain.model.ConstructorChampion
import ru.itis.overdrive.core.domain.model.DriverChampion
import ru.itis.overdrive.core.domain.model.SeasonSummary
import java.time.Instant

class GetSeasonsArchiveUseCaseTest {

    private val history = FakeHistoryRepository()
    private val season = FakeSeasonRepository()
    private val getArchive = GetSeasonsArchiveUseCase(history, season)

    init {
        history.driverChampions = AppResult.Success(
            listOf(
                DriverChampion(1950, TestData.driver("farina")),
                DriverChampion(2025, TestData.driver("norris")),
                DriverChampion(2026, TestData.driver("leader")),
            ),
        )
        history.constructorChampions = AppResult.Success(
            listOf(ConstructorChampion(2025, TestData.constructor("mclaren"))),
        )
        season.schedule = AppResult.Success(
            listOf(TestData.race(1, "2026-03-08T04:00:00Z"), TestData.race(2, "2026-12-06T13:00:00Z")),
        )
    }

    private suspend fun archiveAt(now: String) =
        (getArchive(Instant.parse(now)) as AppResult.Success<List<SeasonSummary>>).data

    @Test
    fun `unfinished current season is excluded and list is newest first`() = runTest {
        val archive = archiveAt("2026-07-01T00:00:00Z")

        assertEquals(listOf(2025, 1950), archive.map { it.season })
    }

    @Test
    fun `finished current season is included`() = runTest {
        val archive = archiveAt("2026-12-12T00:00:00Z")

        assertEquals(listOf(2026, 2025, 1950), archive.map { it.season })
    }

    @Test
    fun `seasons before 1958 have no constructor champion`() = runTest {
        val archive = archiveAt("2026-12-12T00:00:00Z")

        assertEquals("mclaren", archive.first { it.season == 2025 }.constructorChampion?.id)
        assertNull(archive.first { it.season == 1950 }.constructorChampion)
    }

    @Test
    fun `champions error is returned`() = runTest {
        history.driverChampions = AppResult.Failure(AppError.NoInternet)

        assertEquals(AppResult.Failure(AppError.NoInternet), getArchive(Instant.parse("2026-12-12T00:00:00Z")))
    }
}
