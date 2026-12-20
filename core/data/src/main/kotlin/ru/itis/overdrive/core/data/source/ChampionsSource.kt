package ru.itis.overdrive.core.data.source

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.common.result.flatMap
import ru.itis.overdrive.core.common.result.map
import ru.itis.overdrive.core.data.cache.NetworkCache
import ru.itis.overdrive.core.data.mapper.firstStandings
import ru.itis.overdrive.core.data.mapper.seasonYears
import ru.itis.overdrive.core.data.mapper.toDomain
import ru.itis.overdrive.core.domain.model.ConstructorChampion
import ru.itis.overdrive.core.domain.model.DriverChampion
import ru.itis.overdrive.core.network.api.JolpicaApi
import ru.itis.overdrive.core.network.dto.JolpicaResponse
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours

// чемпионы всех лет. без сезона jolpica таблицы не отдаёт, поэтому по запросу на год.
// прошлые сезоны не меняются — кэширую навсегда. первый раз это ~150 запросов
@Singleton
internal class ChampionsSource @Inject constructor(
    private val api: JolpicaApi,
    private val cache: NetworkCache,
) {

    // фоновая предзагрузка и экран истории могут попросить чемпионов одновременно —
    // мьютекс заставляет второго подождать и взять уже готовое из кэша, а не качать всё заново
    private val mutex = Mutex()

    suspend fun driverChampions(): AppResult<List<DriverChampion>> = mutex.withLock { loadDriverChampions() }

    suspend fun constructorChampions(): AppResult<List<ConstructorChampion>> =
        mutex.withLock { loadConstructorChampions() }

    private suspend fun loadDriverChampions(): AppResult<List<DriverChampion>> = seasons().flatMap { years ->
        val latest = years.maxOrNull() ?: 0
        loadEach(years) { year ->
            cache.load("champion_driver_$year", ttlFor(year, latest), JolpicaResponse.serializer()) {
                api.driverChampion(year)
            }.map { response ->
                response.firstStandings?.driverStandings?.firstOrNull()?.driver?.let {
                    DriverChampion(season = year, driver = it.toDomain())
                }
            }
        }
    }

    private suspend fun loadConstructorChampions(): AppResult<List<ConstructorChampion>> = seasons().flatMap { years ->
        val latest = years.maxOrNull() ?: 0
        loadEach(years.filter { it >= FIRST_CONSTRUCTORS_CUP }) { year ->
            cache.load("champion_constructor_$year", ttlFor(year, latest), JolpicaResponse.serializer()) {
                api.constructorChampion(year)
            }.map { response ->
                response.firstStandings?.constructorStandings?.firstOrNull()?.constructor?.let {
                    ConstructorChampion(season = year, constructor = it.toDomain())
                }
            }
        }
    }

    private suspend fun seasons(): AppResult<List<Int>> =
        cache.load("seasons", SEASONS_TTL, JolpicaResponse.serializer()) { api.seasons() }
            .map { it.seasonYears.sorted() }

    private suspend fun <T : Any> loadEach(
        years: List<Int>,
        load: suspend (Int) -> AppResult<T?>,
    ): AppResult<List<T>> {
        val items = mutableListOf<T>()
        for (year in years) {
            when (val result = load(year)) {
                is AppResult.Success -> result.data?.let(items::add)
                is AppResult.Failure -> return result
            }
        }
        return AppResult.Success(items)
    }

    private fun ttlFor(year: Int, latest: Int): Duration = if (year >= latest) LATEST_SEASON_TTL else PAST_SEASON_TTL

    private companion object {
        // кубок конструкторов разыгрывают с 1958
        const val FIRST_CONSTRUCTORS_CUP = 1958
        val SEASONS_TTL = 7.days
        val LATEST_SEASON_TTL = 6.hours
        val PAST_SEASON_TTL = 3650.days
    }
}
