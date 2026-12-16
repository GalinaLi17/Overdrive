package ru.itis.overdrive.core.domain.usecase.history

import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.common.result.getOrNull
import ru.itis.overdrive.core.domain.model.DriverChampion
import ru.itis.overdrive.core.domain.model.Legend
import ru.itis.overdrive.core.domain.repository.HistoryRepository
import java.time.LocalDate
import javax.inject.Inject

/**
 * «Легенда дня» — один из чемпионов мира. Выбор детерминированный:
 * номер дня с 1970 года по модулю числа чемпионов. Весь день — одна и та же легенда.
 */
class GetLegendOfDayUseCase @Inject constructor(
    private val historyRepository: HistoryRepository,
) {
    suspend operator fun invoke(date: LocalDate): AppResult<Legend> =
        when (val result = historyRepository.getDriverChampions()) {
            is AppResult.Failure -> result
            is AppResult.Success ->
                if (result.data.isEmpty()) {
                    AppResult.Failure(AppError.NotFound)
                } else {
                    AppResult.Success(buildLegend(result.data, date))
                }
        }

    private suspend fun buildLegend(champions: List<DriverChampion>, date: LocalDate): Legend {
        // Пилоты с несколькими титулами встречаются один раз; сортировка по id — чтобы порядок был стабильным.
        val titlesByDriver = champions.groupBy { it.driver.id }
        val driverIds = titlesByDriver.keys.sorted()
        val chosenId = driverIds[Math.floorMod(date.toEpochDay(), driverIds.size.toLong()).toInt()]
        val titles = titlesByDriver.getValue(chosenId)
        val driver = titles.first().driver

        val wiki = driver.wikiUrl?.let { historyRepository.getWikiSummary(it).getOrNull() }
        return Legend(
            driver = driver,
            titleYears = titles.map { it.season }.sorted(),
            bio = wiki?.extract,
            photoUrl = wiki?.imageUrl,
        )
    }
}
