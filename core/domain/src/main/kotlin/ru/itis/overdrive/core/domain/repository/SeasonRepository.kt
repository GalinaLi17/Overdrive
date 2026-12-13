package ru.itis.overdrive.core.domain.repository

import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.model.ConstructorStanding
import ru.itis.overdrive.core.domain.model.DriverStanding
import ru.itis.overdrive.core.domain.model.Race
import ru.itis.overdrive.core.domain.model.RaceResults

/**
 * Данные о сезонах. season = null означает «текущий сезон».
 * forceRefresh = true — игнорировать кэш (pull-to-refresh).
 */
interface SeasonRepository {
    suspend fun getSchedule(season: Int? = null, forceRefresh: Boolean = false): AppResult<List<Race>>
    suspend fun getDriverStandings(season: Int? = null, forceRefresh: Boolean = false): AppResult<List<DriverStanding>>
    suspend fun getConstructorStandings(
        season: Int? = null,
        forceRefresh: Boolean = false,
    ): AppResult<List<ConstructorStanding>>
    suspend fun getRaceResults(season: Int, round: Int): AppResult<RaceResults>
}
