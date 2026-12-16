package ru.itis.overdrive.core.domain.usecase.history

import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.common.result.zip
import ru.itis.overdrive.core.domain.model.Constructor
import ru.itis.overdrive.core.domain.model.Driver
import ru.itis.overdrive.core.domain.model.SearchResults
import ru.itis.overdrive.core.domain.repository.HistoryRepository
import java.text.Normalizer
import javax.inject.Inject

/**
 * Локальный поиск по всем пилотам и командам за историю (списки кэшируются в Room).
 * Регистр и диакритика не важны: "raikkonen" найдёт «Räikkönen».
 */
class SearchDriversAndTeamsUseCase @Inject constructor(
    private val historyRepository: HistoryRepository,
) {
    suspend operator fun invoke(query: String): AppResult<SearchResults> {
        val normalizedQuery = normalize(query)
        if (normalizedQuery.length < MIN_QUERY_LENGTH) return AppResult.Success(SearchResults.EMPTY)

        return historyRepository.getAllDrivers().zip(historyRepository.getAllConstructors()) { drivers, constructors ->
            SearchResults(
                drivers = filterDrivers(drivers, normalizedQuery),
                constructors = filterConstructors(constructors, normalizedQuery),
            )
        }
    }

    private fun filterDrivers(drivers: List<Driver>, query: String): List<Driver> = drivers
        .filter { driver ->
            normalize(driver.fullName).contains(query) || driver.code?.let { normalize(it) == query } == true
        }
        .sortedBy { it.familyName }
        .take(MAX_RESULTS)

    private fun filterConstructors(constructors: List<Constructor>, query: String): List<Constructor> = constructors
        .filter { normalize(it.name).contains(query) }
        .sortedBy { it.name }
        .take(MAX_RESULTS)

    private fun normalize(text: String): String =
        Normalizer.normalize(text.trim().lowercase(), Normalizer.Form.NFD).replace(DIACRITICS, "")

    private companion object {
        const val MIN_QUERY_LENGTH = 2
        const val MAX_RESULTS = 50
        val DIACRITICS = Regex("\\p{M}+")
    }
}
