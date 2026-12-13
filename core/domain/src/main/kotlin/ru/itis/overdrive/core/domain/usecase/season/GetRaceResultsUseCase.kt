package ru.itis.overdrive.core.domain.usecase.season

import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.common.result.map
import ru.itis.overdrive.core.domain.model.RaceResults
import ru.itis.overdrive.core.domain.repository.SeasonRepository
import javax.inject.Inject

/** Результаты конкретной гонки, отсортированные по финишной позиции. */
class GetRaceResultsUseCase @Inject constructor(
    private val seasonRepository: SeasonRepository,
) {
    suspend operator fun invoke(season: Int, round: Int): AppResult<RaceResults> =
        seasonRepository.getRaceResults(season, round)
            .map { it.copy(results = it.results.sortedBy { result -> result.position }) }
}
