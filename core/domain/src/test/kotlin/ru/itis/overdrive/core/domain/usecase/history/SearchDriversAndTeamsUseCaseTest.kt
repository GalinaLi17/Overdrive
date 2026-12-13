package ru.itis.overdrive.core.domain.usecase.history

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.fake.FakeHistoryRepository
import ru.itis.overdrive.core.domain.fake.TestData
import ru.itis.overdrive.core.domain.model.SearchResults

class SearchDriversAndTeamsUseCaseTest {

    private val repository = FakeHistoryRepository().apply {
        allDrivers = AppResult.Success(
            listOf(
                TestData.driver("raikkonen", given = "Kimi", family = "Räikkönen").copy(code = "RAI"),
                TestData.driver("hamilton", given = "Lewis", family = "Hamilton").copy(code = "HAM"),
            ),
        )
        allConstructors = AppResult.Success(
            listOf(TestData.constructor("ferrari", "Ferrari"), TestData.constructor("mclaren", "McLaren")),
        )
    }
    private val search = SearchDriversAndTeamsUseCase(repository)

    private suspend fun searchFor(query: String) = (search(query) as AppResult.Success<SearchResults>).data

    @Test
    fun `short query returns empty without loading data`() = runTest {
        assertTrue(searchFor("k").isEmpty)
        assertEquals(0, repository.allDriversCalls)
    }

    @Test
    fun `search ignores case and diacritics`() = runTest {
        assertEquals(listOf("raikkonen"), searchFor("RAIKKON").drivers.map { it.id })
    }

    @Test
    fun `search by driver code`() = runTest {
        assertEquals(listOf("hamilton"), searchFor("ham").drivers.map { it.id })
    }

    @Test
    fun `search finds constructors`() = runTest {
        val result = searchFor("mcla")

        assertEquals(listOf("mclaren"), result.constructors.map { it.id })
        assertTrue(result.drivers.isEmpty())
    }

    @Test
    fun `loading error is returned`() = runTest {
        repository.allConstructors = AppResult.Failure(AppError.NoInternet)

        assertEquals(AppResult.Failure(AppError.NoInternet), search("ferr"))
    }
}
