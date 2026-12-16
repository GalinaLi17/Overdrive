package ru.itis.overdrive.core.domain.fake

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import ru.itis.overdrive.core.domain.model.FavoriteItem
import ru.itis.overdrive.core.domain.model.FavoriteType
import ru.itis.overdrive.core.domain.repository.FavoritesRepository

/** Избранное в памяти: userId -> список. */
class FakeFavoritesRepository : FavoritesRepository {

    private val data = MutableStateFlow<Map<Long, List<FavoriteItem>>>(emptyMap())

    override fun observeFavorites(userId: Long): Flow<List<FavoriteItem>> = data.map { it[userId].orEmpty() }

    override fun observeIsFavorite(userId: Long, type: FavoriteType, id: String): Flow<Boolean> =
        data.map { map -> map[userId].orEmpty().any { it.type == type && it.id == id } }

    override suspend fun add(userId: Long, item: FavoriteItem) {
        data.value = data.value + (userId to (data.value[userId].orEmpty() + item))
    }

    override suspend fun remove(userId: Long, type: FavoriteType, id: String) {
        data.value = data.value + (userId to data.value[userId].orEmpty().filterNot { it.type == type && it.id == id })
    }
}
