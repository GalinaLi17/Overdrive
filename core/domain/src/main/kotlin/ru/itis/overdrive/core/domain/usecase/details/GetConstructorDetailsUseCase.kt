package ru.itis.overdrive.core.domain.usecase.details

import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.model.ConstructorDetails
import ru.itis.overdrive.core.domain.repository.DetailsRepository
import javax.inject.Inject

/** Карточка команды: данные, статистика, история и изображение. */
class GetConstructorDetailsUseCase @Inject constructor(
    private val detailsRepository: DetailsRepository,
) {
    suspend operator fun invoke(constructorId: String): AppResult<ConstructorDetails> =
        detailsRepository.getConstructorDetails(constructorId)
}
