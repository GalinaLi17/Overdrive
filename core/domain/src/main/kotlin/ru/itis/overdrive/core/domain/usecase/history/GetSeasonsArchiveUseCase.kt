package ru.itis.overdrive.core.domain.usecase.history

import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.common.result.getOrNull
import ru.itis.overdrive.core.domain.model.SeasonSummary
import ru.itis.overdrive.core.domain.repository.HistoryRepository
import ru.itis.overdrive.core.domain.repository.SeasonRepository
import java.time.Instant
import javax.inject.Inject

/**
 * Архив сезонов: от последнего ЗАВЕРШЁННОГО сезона до 1950 года,
 * у каждого — чемпион и команда-чемпион.
 *
 * Текущий сезон попадает в архив, только когда все его гонки прошли
 * (иначе «чемпионом» оказался бы просто текущий лидер).
 */
class GetSeasonsArchiveUseCase @Inject constructor(
    private val historyRepository: HistoryRepository,
    private val seasonRepository: SeasonRepository,
) {
    suspend operator fun invoke(now: Instant): AppResult<List<SeasonSummary>> {
        val driverChampions = when (val result = historyRepository.getDriverChampions()) {
            is AppResult.Success -> result.data
            is AppResult.Failure -> return result
        }
        val constructorChampions = historyRepository.getConstructorChampions().getOrNull().orEmpty()
            .associateBy { it.season }

        val currentSchedule = seasonRepository.getSchedule().getOrNull().orEmpty()
        val unfinishedSeason = currentSchedule
            .takeIf { schedule -> schedule.any { it.startsAt.isAfter(now) } }
            ?.firstOrNull()
            ?.season

        val archive = driverChampions
            .filter { it.season != unfinishedSeason }
            .sortedByDescending { it.season }
            .map { champion ->
                SeasonSummary(
                    season = champion.season,
                    driverChampion = champion.driver,
                    constructorChampion = constructorChampions[champion.season]?.constructor,
                )
            }
        return AppResult.Success(archive)
    }
}
