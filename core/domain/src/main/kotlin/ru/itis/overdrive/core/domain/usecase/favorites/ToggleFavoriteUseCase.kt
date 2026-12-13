package ru.itis.overdrive.core.domain.usecase.favorites

import kotlinx.coroutines.flow.first
import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.model.FavoriteItem
import ru.itis.overdrive.core.domain.repository.AuthRepository
import ru.itis.overdrive.core.domain.repository.FavoritesRepository
import javax.inject.Inject

/**
 * Добавляет в «Зал славы» или убирает из него (для текущего пользователя).
 * Возвращает новое состояние: true — теперь в избранном.
 */
class ToggleFavoriteUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val favoritesRepository: FavoritesRepository,
) {
    suspend operator fun invoke(item: FavoriteItem): AppResult<Boolean> {
        val user = authRepository.observeCurrentUser().first()
            ?: return AppResult.Failure(AppError.Unknown("Пользователь не вошёл"))

        val isFavorite = favoritesRepository.observeIsFavorite(user.id, item.type, item.id).first()
        return if (isFavorite) {
            favoritesRepository.remove(user.id, item.type, item.id)
            AppResult.Success(false)
        } else {
            favoritesRepository.add(user.id, item)
            AppResult.Success(true)
        }
    }
}
