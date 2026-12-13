package ru.itis.overdrive.core.domain.repository

import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.model.ConstructorDetails
import ru.itis.overdrive.core.domain.model.DriverDetails

/** Карточки пилотов и команд: статистика + биография + фото. */
interface DetailsRepository {
    suspend fun getDriverDetails(driverId: String): AppResult<DriverDetails>
    suspend fun getConstructorDetails(constructorId: String): AppResult<ConstructorDetails>
}
