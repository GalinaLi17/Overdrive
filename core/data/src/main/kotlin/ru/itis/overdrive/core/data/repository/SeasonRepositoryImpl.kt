package ru.itis.overdrive.core.data.repository

import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.common.result.flatMap
import ru.itis.overdrive.core.common.result.getOrNull
import ru.itis.overdrive.core.common.result.map
import ru.itis.overdrive.core.data.cache.NetworkCache
import ru.itis.overdrive.core.data.mapper.firstStandings
import ru.itis.overdrive.core.data.mapper.races
import ru.itis.overdrive.core.data.mapper.toDomain
import ru.itis.overdrive.core.data.source.CurrentGridSource
import ru.itis.overdrive.core.domain.model.ConstructorStanding
import ru.itis.overdrive.core.domain.model.DriverStanding
import ru.itis.overdrive.core.domain.model.Race
import ru.itis.overdrive.core.domain.model.RaceResults
import ru.itis.overdrive.core.domain.repository.SeasonRepository
import ru.itis.overdrive.core.network.api.JolpicaApi
import ru.itis.overdrive.core.network.dto.JolpicaResponse
import javax.inject.Inject
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes

internal class SeasonRepositoryImpl @Inject constructor(
    private val api: JolpicaApi,
    private val cache: NetworkCache,
    private val currentGrid: CurrentGridSource,
) : SeasonRepository {

    override suspend fun getSchedule(season: Int?, forceRefresh: Boolean): AppResult<List<Race>> {
        val key = seasonKey(season)
        val schedule = cache.load("schedule_$key", ttl(season), JolpicaResponse.serializer(), forceRefresh) {
            api.schedule(key)
        }
        // Победители всех прошедших гонок — одним запросом.
        val winnersByRound = cache.load("winners_$key", ttl(season), JolpicaResponse.serializer(), forceRefresh) {
            api.seasonWinners(key)
        }.getOrNull()?.races.orEmpty()
            .associate { race -> race.round to race.results.firstOrNull()?.driver?.toDomain() }

        return schedule.map { response -> response.races.map { it.toDomain(winner = winnersByRound[it.round]) } }
    }

    override suspend fun getDriverStandings(season: Int?, forceRefresh: Boolean): AppResult<List<DriverStanding>> {
        val key = seasonKey(season)
        val standings = cache.load("driver_standings_$key", ttl(season), JolpicaResponse.serializer(), forceRefresh) {
            api.driverStandings(key)
        }
        // Фото и цвета команд есть только у текущего сезона (OpenF1).
        val grid = if (season == null) currentGrid.load().getOrNull() else null

        return standings.map { response ->
            response.firstStandings?.driverStandings.orEmpty().map { dto ->
                val driver = dto.driver.toDomain()
                dto.toDomain(photoUrl = grid?.photoUrl(driver), teamColor = grid?.teamColor(driver))
            }
        }
    }

    override suspend fun getConstructorStandings(
        season: Int?,
        forceRefresh: Boolean,
    ): AppResult<List<ConstructorStanding>> {
        val key = seasonKey(season)
        val standings = cache.load(
            "constructor_standings_$key",
            ttl(season),
            JolpicaResponse.serializer(),
            forceRefresh,
        ) { api.constructorStandings(key) }

        // Цвет команды берём у её пилотов из личного зачёта текущего сезона.
        val colorByConstructor = if (season == null) {
            getDriverStandings(null, forceRefresh = false).getOrNull().orEmpty()
                .mapNotNull { standing ->
                    val constructorId = standing.constructor?.id
                    val color = standing.teamColor
                    if (constructorId != null && color != null) constructorId to color else null
                }
                .toMap()
        } else {
            emptyMap()
        }

        return standings.map { response ->
            response.firstStandings?.constructorStandings.orEmpty().map { dto ->
                dto.toDomain(teamColor = colorByConstructor[dto.constructor.constructorId])
            }
        }
    }

    override suspend fun getRaceResults(season: Int, round: Int): AppResult<RaceResults> =
        cache.load("results_${season}_$round", RESULTS_TTL, JolpicaResponse.serializer()) {
            api.raceResults(season, round)
        }.flatMap { response ->
            val race = response.races.firstOrNull()
            if (race == null || race.results.isEmpty()) {
                AppResult.Failure(AppError.NotFound)
            } else {
                AppResult.Success(RaceResults(race = race.toDomain(), results = race.results.map { it.toDomain() }))
            }
        }

    private fun seasonKey(season: Int?): String = season?.toString() ?: JolpicaApi.CURRENT

    /** Текущий сезон часто меняется, прошлые — никогда. */
    private fun ttl(season: Int?): Duration = if (season == null) CURRENT_TTL else ARCHIVE_TTL

    private companion object {
        val CURRENT_TTL = 30.minutes
        val ARCHIVE_TTL = 365.days
        val RESULTS_TTL = 1.days
    }
}
