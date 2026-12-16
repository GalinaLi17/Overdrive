package ru.itis.overdrive.core.domain.fake

import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.model.ConstructorStanding
import ru.itis.overdrive.core.domain.model.DriverStanding
import ru.itis.overdrive.core.domain.model.Race
import ru.itis.overdrive.core.domain.model.RaceResults
import ru.itis.overdrive.core.domain.repository.SeasonRepository

/** Подделка репозитория сезона: возвращает то, что в неё положили, и запоминает вызовы. */
class FakeSeasonRepository : SeasonRepository {

    var schedule: AppResult<List<Race>> = AppResult.Success(emptyList())
    var driverStandings: AppResult<List<DriverStanding>> = AppResult.Success(emptyList())
    var constructorStandings: AppResult<List<ConstructorStanding>> = AppResult.Success(emptyList())
    var raceResults: AppResult<RaceResults> = AppResult.Failure(AppError.NotFound)

    val requestedSeasons = mutableListOf<Int?>()
    var lastForceRefresh: Boolean? = null

    override suspend fun getSchedule(season: Int?, forceRefresh: Boolean): AppResult<List<Race>> {
        requestedSeasons += season
        lastForceRefresh = forceRefresh
        return schedule
    }

    override suspend fun getDriverStandings(season: Int?, forceRefresh: Boolean): AppResult<List<DriverStanding>> {
        requestedSeasons += season
        lastForceRefresh = forceRefresh
        return driverStandings
    }

    override suspend fun getConstructorStandings(
        season: Int?,
        forceRefresh: Boolean,
    ): AppResult<List<ConstructorStanding>> {
        requestedSeasons += season
        lastForceRefresh = forceRefresh
        return constructorStandings
    }

    override suspend fun getRaceResults(season: Int, round: Int): AppResult<RaceResults> {
        requestedSeasons += season
        return raceResults
    }
}
