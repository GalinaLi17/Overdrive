package ru.itis.overdrive.core.domain.usecase.season

import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.common.result.map
import ru.itis.overdrive.core.domain.model.ConstructorStanding
import ru.itis.overdrive.core.domain.repository.SeasonRepository
import javax.inject.Inject

/** Кубок конструкторов сезона ([season] = null — текущий), отсортированный по месту. */
class GetConstructorStandingsUseCase @Inject constructor(
    private val seasonRepository: SeasonRepository,
) {
    suspend operator fun invoke(
        season: Int? = null,
        forceRefresh: Boolean = false,
    ): AppResult<List<ConstructorStanding>> =
        seasonRepository.getConstructorStandings(season, forceRefresh).map { list -> list.sortedBy { it.position } }
}
