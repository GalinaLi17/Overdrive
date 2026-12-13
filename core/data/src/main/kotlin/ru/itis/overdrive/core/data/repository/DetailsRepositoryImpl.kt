package ru.itis.overdrive.core.data.repository

import kotlinx.serialization.Serializable
import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.common.result.flatMap
import ru.itis.overdrive.core.common.result.getOrNull
import ru.itis.overdrive.core.data.cache.NetworkCache
import ru.itis.overdrive.core.data.mapper.constructors
import ru.itis.overdrive.core.data.mapper.drivers
import ru.itis.overdrive.core.data.mapper.seasonYears
import ru.itis.overdrive.core.data.mapper.toDomain
import ru.itis.overdrive.core.data.mapper.total
import ru.itis.overdrive.core.data.source.ChampionsSource
import ru.itis.overdrive.core.data.source.CurrentGridSource
import ru.itis.overdrive.core.data.source.WikipediaSource
import ru.itis.overdrive.core.domain.model.CareerStats
import ru.itis.overdrive.core.domain.model.ConstructorDetails
import ru.itis.overdrive.core.domain.model.DriverDetails
import ru.itis.overdrive.core.domain.repository.DetailsRepository
import ru.itis.overdrive.core.network.api.JolpicaStatsApi
import ru.itis.overdrive.core.network.dto.ConstructorDto
import ru.itis.overdrive.core.network.dto.DriverDto
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlin.time.Duration.Companion.days

/** Статистика пилота, собранная из нескольких запросов Jolpica (сохраняется в кэш целиком). */
@Serializable
internal data class DriverStatsBundle(
    val driver: DriverDto?,
    val races: Int,
    val wins: Int,
    val seasons: List<Int>,
)

@Serializable
internal data class ConstructorStatsBundle(
    val constructor: ConstructorDto?,
    val races: Int,
    val wins: Int,
    val seasons: List<Int>,
)

internal class DetailsRepositoryImpl @Inject constructor(
    private val api: JolpicaStatsApi,
    private val cache: NetworkCache,
    private val champions: ChampionsSource,
    private val wikipedia: WikipediaSource,
    private val currentGrid: CurrentGridSource,
    private val clock: Clock,
) : DetailsRepository {

    override suspend fun getDriverDetails(driverId: String): AppResult<DriverDetails> =
        cache.load("driver_stats_$driverId", STATS_TTL, DriverStatsBundle.serializer()) {
            DriverStatsBundle(
                driver = api.driver(driverId).drivers.firstOrNull(),
                races = api.driverRaces(driverId).total,
                wins = api.driverWins(driverId).total,
                seasons = api.driverSeasons(driverId).seasonYears,
            )
        }.flatMap { bundle ->
            val dto = bundle.driver ?: return@flatMap AppResult.Failure(AppError.NotFound)
            val driver = dto.toDomain()
            val titles = champions.driverChampions().getOrNull().orEmpty().count { it.driver.id == driverId }
            val wiki = driver.wikiUrl?.let { wikipedia.summary(it).getOrNull() }
            // Фото из OpenF1 берём только для тех, кто выступает в этом сезоне.
            val isActive = (bundle.seasons.maxOrNull() ?: 0) >= LocalDate.now(clock).year
            val gridPhoto = if (isActive) currentGrid.load().getOrNull()?.photoUrl(driver) else null

            AppResult.Success(
                DriverDetails(
                    driver = driver,
                    stats = CareerStats(
                        titles = titles,
                        wins = bundle.wins,
                        races = bundle.races,
                        firstSeason = bundle.seasons.minOrNull(),
                        lastSeason = bundle.seasons.maxOrNull(),
                    ),
                    photoUrl = gridPhoto ?: wiki?.imageUrl,
                    bio = wiki?.extract,
                ),
            )
        }

    override suspend fun getConstructorDetails(constructorId: String): AppResult<ConstructorDetails> =
        cache.load("constructor_stats_$constructorId", STATS_TTL, ConstructorStatsBundle.serializer()) {
            ConstructorStatsBundle(
                constructor = api.constructor(constructorId).constructors.firstOrNull(),
                races = api.constructorRaces(constructorId).total,
                wins = api.constructorWins(constructorId).total,
                seasons = api.constructorSeasons(constructorId).seasonYears,
            )
        }.flatMap { bundle ->
            val dto = bundle.constructor ?: return@flatMap AppResult.Failure(AppError.NotFound)
            val constructor = dto.toDomain()
            val titles = champions.constructorChampions().getOrNull().orEmpty()
                .count { it.constructor.id == constructorId }
            val wiki = constructor.wikiUrl?.let { wikipedia.summary(it).getOrNull() }

            AppResult.Success(
                ConstructorDetails(
                    constructor = constructor,
                    stats = CareerStats(
                        titles = titles,
                        wins = bundle.wins,
                        races = bundle.races,
                        firstSeason = bundle.seasons.minOrNull(),
                        lastSeason = bundle.seasons.maxOrNull(),
                    ),
                    imageUrl = wiki?.imageUrl,
                    bio = wiki?.extract,
                ),
            )
        }

    private companion object {
        val STATS_TTL = 1.days
    }
}
