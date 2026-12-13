package ru.itis.overdrive.core.domain.fake

import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.model.Constructor
import ru.itis.overdrive.core.domain.model.ConstructorChampion
import ru.itis.overdrive.core.domain.model.Driver
import ru.itis.overdrive.core.domain.model.DriverChampion
import ru.itis.overdrive.core.domain.model.WikiSummary
import ru.itis.overdrive.core.domain.repository.HistoryRepository

class FakeHistoryRepository : HistoryRepository {

    var driverChampions: AppResult<List<DriverChampion>> = AppResult.Success(emptyList())
    var constructorChampions: AppResult<List<ConstructorChampion>> = AppResult.Success(emptyList())
    var allDrivers: AppResult<List<Driver>> = AppResult.Success(emptyList())
    var allConstructors: AppResult<List<Constructor>> = AppResult.Success(emptyList())
    var wikiSummary: AppResult<WikiSummary> = AppResult.Failure(AppError.NotFound)

    var allDriversCalls = 0
        private set

    override suspend fun getDriverChampions() = driverChampions
    override suspend fun getConstructorChampions() = constructorChampions
    override suspend fun getAllDrivers(): AppResult<List<Driver>> {
        allDriversCalls++
        return allDrivers
    }
    override suspend fun getAllConstructors() = allConstructors
    override suspend fun getWikiSummary(wikiUrl: String) = wikiSummary

    var warmUpResult: AppResult<Unit> = AppResult.Success(Unit)
    var warmUpCalls = 0
        private set

    override suspend fun warmUpCache(): AppResult<Unit> {
        warmUpCalls++
        return warmUpResult
    }
}
