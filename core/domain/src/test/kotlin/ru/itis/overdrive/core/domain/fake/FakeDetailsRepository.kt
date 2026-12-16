package ru.itis.overdrive.core.domain.fake

import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.model.ConstructorDetails
import ru.itis.overdrive.core.domain.model.DriverDetails
import ru.itis.overdrive.core.domain.repository.DetailsRepository

class FakeDetailsRepository : DetailsRepository {

    var driverDetails: AppResult<DriverDetails> = AppResult.Failure(AppError.NotFound)
    var constructorDetails: AppResult<ConstructorDetails> = AppResult.Failure(AppError.NotFound)
    val requestedIds = mutableListOf<String>()

    override suspend fun getDriverDetails(driverId: String): AppResult<DriverDetails> {
        requestedIds += driverId
        return driverDetails
    }

    override suspend fun getConstructorDetails(constructorId: String): AppResult<ConstructorDetails> {
        requestedIds += constructorId
        return constructorDetails
    }
}
