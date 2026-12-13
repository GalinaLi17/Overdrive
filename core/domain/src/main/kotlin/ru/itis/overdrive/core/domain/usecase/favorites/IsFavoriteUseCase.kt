package ru.itis.overdrive.core.domain.usecase.favorites

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import ru.itis.overdrive.core.domain.model.FavoriteType
import ru.itis.overdrive.core.domain.repository.AuthRepository
import ru.itis.overdrive.core.domain.repository.FavoritesRepository
import javax.inject.Inject

/** Находится ли пилот/команда в «Зале славы» текущего пользователя (для звезды на карточке). */
class IsFavoriteUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val favoritesRepository: FavoritesRepository,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(type: FavoriteType, id: String): Flow<Boolean> =
        authRepository.observeCurrentUser().flatMapLatest { user ->
            if (user == null) flowOf(false) else favoritesRepository.observeIsFavorite(user.id, type, id)
        }
}
