package ru.itis.overdrive.core.domain.usecase.history

import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.repository.HistoryRepository
import javax.inject.Inject

class WarmUpHistoryCacheUseCase @Inject constructor(
    private val historyRepository: HistoryRepository,
) {
    suspend operator fun invoke(): AppResult<Unit> = historyRepository.warmUpCache()
}
