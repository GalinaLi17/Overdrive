package ru.itis.overdrive.core.domain.usecase.favorites

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import ru.itis.overdrive.core.domain.model.FavoriteItem
import ru.itis.overdrive.core.domain.repository.AuthRepository
import ru.itis.overdrive.core.domain.repository.FavoritesRepository
import javax.inject.Inject

/** Избранное текущего пользователя. При смене пользователя список переключается сам. */
class ObserveFavoritesUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val favoritesRepository: FavoritesRepository,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<List<FavoriteItem>> =
        authRepository.observeCurrentUser().flatMapLatest { user ->
            if (user == null) flowOf(emptyList()) else favoritesRepository.observeFavorites(user.id)
        }
}
