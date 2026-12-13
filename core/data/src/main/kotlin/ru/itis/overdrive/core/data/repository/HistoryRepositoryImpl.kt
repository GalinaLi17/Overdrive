package ru.itis.overdrive.core.data.repository

import kotlinx.serialization.builtins.ListSerializer
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.common.result.flatMap
import ru.itis.overdrive.core.common.result.map
import ru.itis.overdrive.core.data.cache.NetworkCache
import ru.itis.overdrive.core.data.mapper.constructors
import ru.itis.overdrive.core.data.mapper.drivers
import ru.itis.overdrive.core.data.mapper.toDomain
import ru.itis.overdrive.core.data.mapper.total
import ru.itis.overdrive.core.data.source.ChampionsSource
import ru.itis.overdrive.core.data.source.WikipediaSource
import ru.itis.overdrive.core.domain.model.Constructor
import ru.itis.overdrive.core.domain.model.ConstructorChampion
import ru.itis.overdrive.core.domain.model.Driver
import ru.itis.overdrive.core.domain.model.DriverChampion
import ru.itis.overdrive.core.domain.model.WikiSummary
import ru.itis.overdrive.core.domain.repository.HistoryRepository
import ru.itis.overdrive.core.network.api.JolpicaApi
import ru.itis.overdrive.core.network.dto.ConstructorDto
import ru.itis.overdrive.core.network.dto.DriverDto
import ru.itis.overdrive.core.network.dto.JolpicaResponse
import javax.inject.Inject
import kotlin.time.Duration.Companion.days

internal class HistoryRepositoryImpl @Inject constructor(
    private val api: JolpicaApi,
    private val cache: NetworkCache,
    private val champions: ChampionsSource,
    private val wikipedia: WikipediaSource,
) : HistoryRepository {

    override suspend fun getDriverChampions(): AppResult<List<DriverChampion>> = champions.driverChampions()

    override suspend fun getConstructorChampions(): AppResult<List<ConstructorChampion>> =
        champions.constructorChampions()

    override suspend fun getAllDrivers(): AppResult<List<Driver>> =
        cache.load("all_drivers", LISTS_TTL, ListSerializer(DriverDto.serializer())) {
            loadAllPages { offset -> api.drivers(offset = offset) }.flatMap { it.drivers }
        }.map { list -> list.map { it.toDomain() } }

    override suspend fun getAllConstructors(): AppResult<List<Constructor>> =
        cache.load("all_constructors", LISTS_TTL, ListSerializer(ConstructorDto.serializer())) {
            loadAllPages { offset -> api.constructors(offset = offset) }.flatMap { it.constructors }
        }.map { list -> list.map { it.toDomain() } }

    override suspend fun getWikiSummary(wikiUrl: String): AppResult<WikiSummary> = wikipedia.summary(wikiUrl)

    override suspend fun warmUpCache(): AppResult<Unit> =
        getDriverChampions()
            .flatMap { getConstructorChampions() }
            .flatMap { getAllDrivers() }
            .flatMap { getAllConstructors() }
            .map { }

    /** Jolpica отдаёт максимум 100 записей за раз — листаем страницы, пока не получим все. */
    private suspend fun loadAllPages(request: suspend (offset: Int) -> JolpicaResponse): List<JolpicaResponse> {
        val pages = mutableListOf<JolpicaResponse>()
        var offset = 0
        do {
            val page = request(offset)
            pages += page
            offset += JolpicaApi.MAX_LIMIT
        } while (offset < page.total)
        return pages
    }

    private companion object {
        val LISTS_TTL = 30.days
    }
}
