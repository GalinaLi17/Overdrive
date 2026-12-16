package ru.itis.overdrive.core.domain.usecase.season

import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.model.Race
import ru.itis.overdrive.core.domain.repository.SeasonRepository
import javax.inject.Inject

/** Календарь текущего сезона (у прошедших этапов заполнен победитель). */
class GetCurrentScheduleUseCase @Inject constructor(
    private val seasonRepository: SeasonRepository,
) {
    suspend operator fun invoke(forceRefresh: Boolean = false): AppResult<List<Race>> =
        seasonRepository.getSchedule(season = null, forceRefresh = forceRefresh)
}
