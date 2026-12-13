package ru.itis.overdrive.core.domain.repository

import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.model.Constructor
import ru.itis.overdrive.core.domain.model.ConstructorChampion
import ru.itis.overdrive.core.domain.model.Driver
import ru.itis.overdrive.core.domain.model.DriverChampion
import ru.itis.overdrive.core.domain.model.WikiSummary

/** Исторические данные: чемпионы, все пилоты и команды, статьи Википедии. */
interface HistoryRepository {
    suspend fun getDriverChampions(): AppResult<List<DriverChampion>>
    suspend fun getConstructorChampions(): AppResult<List<ConstructorChampion>>
    suspend fun getAllDrivers(): AppResult<List<Driver>>
    suspend fun getAllConstructors(): AppResult<List<Constructor>>
    suspend fun getWikiSummary(wikiUrl: String): AppResult<WikiSummary>

    /**
     * Заранее загружает в кэш архив чемпионов и списки всех пилотов/команд.
     * Первый раз это ~160 запросов к Jolpica, поэтому делаем в фоне при старте приложения.
     */
    suspend fun warmUpCache(): AppResult<Unit>
}
