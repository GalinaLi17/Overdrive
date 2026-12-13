package ru.itis.overdrive.core.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.itis.overdrive.core.domain.model.FavoriteItem
import ru.itis.overdrive.core.domain.model.FavoriteType

/** «Зал славы»: избранное каждого пользователя хранится отдельно. */
interface FavoritesRepository {
    fun observeFavorites(userId: Long): Flow<List<FavoriteItem>>
    fun observeIsFavorite(userId: Long, type: FavoriteType, id: String): Flow<Boolean>
    suspend fun add(userId: Long, item: FavoriteItem)
    suspend fun remove(userId: Long, type: FavoriteType, id: String)
}
