package ru.itis.overdrive.core.domain.usecase.details

import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.model.DriverDetails
import ru.itis.overdrive.core.domain.repository.DetailsRepository
import javax.inject.Inject

/** Карточка пилота: данные, статистика карьеры, биография и фото. */
class GetDriverDetailsUseCase @Inject constructor(
    private val detailsRepository: DetailsRepository,
) {
    suspend operator fun invoke(driverId: String): AppResult<DriverDetails> =
        detailsRepository.getDriverDetails(driverId)
}
