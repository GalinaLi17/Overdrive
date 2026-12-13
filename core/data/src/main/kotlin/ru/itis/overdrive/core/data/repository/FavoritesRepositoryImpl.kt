package ru.itis.overdrive.core.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.itis.overdrive.core.database.dao.FavoriteDao
import ru.itis.overdrive.core.database.entity.FavoriteEntity
import ru.itis.overdrive.core.domain.model.FavoriteItem
import ru.itis.overdrive.core.domain.model.FavoriteType
import ru.itis.overdrive.core.domain.repository.FavoritesRepository
import java.time.Clock
import javax.inject.Inject

internal class FavoritesRepositoryImpl @Inject constructor(
    private val favoriteDao: FavoriteDao,
    private val clock: Clock,
) : FavoritesRepository {

    override fun observeFavorites(userId: Long): Flow<List<FavoriteItem>> =
        favoriteDao.observeAll(userId).map { list ->
            list.mapNotNull { entity ->
                FavoriteType.entries.firstOrNull { it.name == entity.type }?.let { type ->
                    FavoriteItem(type = type, id = entity.itemId, name = entity.name, imageUrl = entity.imageUrl)
                }
            }
        }

    override fun observeIsFavorite(userId: Long, type: FavoriteType, id: String): Flow<Boolean> =
        favoriteDao.observeExists(userId, type.name, id)

    override suspend fun add(userId: Long, item: FavoriteItem) {
        favoriteDao.upsert(
            FavoriteEntity(
                userId = userId,
                type = item.type.name,
                itemId = item.id,
                name = item.name,
                imageUrl = item.imageUrl,
                addedAt = clock.millis(),
            ),
        )
    }

    override suspend fun remove(userId: Long, type: FavoriteType, id: String) {
        favoriteDao.delete(userId, type.name, id)
    }
}
