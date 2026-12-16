package ru.itis.overdrive.core.domain.usecase.season

import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.common.result.getOrNull
import ru.itis.overdrive.core.domain.model.SeasonLeaders
import ru.itis.overdrive.core.domain.repository.SeasonRepository
import javax.inject.Inject

/**
 * Лидеры текущего сезона: лидер личного зачёта (и отрыв от второго места)
 * и лидер Кубка конструкторов. Без личного зачёта блок не показать — это ошибка;
 * без Кубка конструкторов — показываем то, что есть.
 */
class GetSeasonLeadersUseCase @Inject constructor(
    private val seasonRepository: SeasonRepository,
) {
    suspend operator fun invoke(forceRefresh: Boolean = false): AppResult<SeasonLeaders> {
        val drivers = when (val result = seasonRepository.getDriverStandings(null, forceRefresh)) {
            is AppResult.Success -> result.data.sortedBy { it.position }
            is AppResult.Failure -> return result
        }
        val constructors = seasonRepository.getConstructorStandings(null, forceRefresh)
            .getOrNull()
            ?.minByOrNull { it.position }

        val leader = drivers.firstOrNull()
        val second = drivers.getOrNull(1)
        val gap = if (leader != null && second != null) leader.points - second.points else null

        return AppResult.Success(
            SeasonLeaders(
                driverLeader = leader,
                gapToSecond = gap,
                constructorLeader = constructors,
            ),
        )
    }
}
