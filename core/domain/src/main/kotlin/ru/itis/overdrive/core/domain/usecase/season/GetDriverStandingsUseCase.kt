package ru.itis.overdrive.core.domain.usecase.season

import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.common.result.map
import ru.itis.overdrive.core.domain.model.DriverStanding
import ru.itis.overdrive.core.domain.repository.SeasonRepository
import javax.inject.Inject

/** Личный зачёт сезона ([season] = null — текущий), отсортированный по месту. */
class GetDriverStandingsUseCase @Inject constructor(
    private val seasonRepository: SeasonRepository,
) {
    suspend operator fun invoke(season: Int? = null, forceRefresh: Boolean = false): AppResult<List<DriverStanding>> =
        seasonRepository.getDriverStandings(season, forceRefresh).map { list -> list.sortedBy { it.position } }
}
