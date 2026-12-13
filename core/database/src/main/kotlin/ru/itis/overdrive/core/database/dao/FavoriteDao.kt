package ru.itis.overdrive.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import ru.itis.overdrive.core.database.entity.FavoriteEntity

@Dao
interface FavoriteDao {

    @Query("SELECT * FROM favorites WHERE userId = :userId ORDER BY addedAt DESC")
    fun observeAll(userId: Long): Flow<List<FavoriteEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE userId = :userId AND type = :type AND itemId = :itemId)")
    fun observeExists(userId: Long, type: String, itemId: String): Flow<Boolean>

    @Upsert
    suspend fun upsert(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE userId = :userId AND type = :type AND itemId = :itemId")
    suspend fun delete(userId: Long, type: String, itemId: String)
}
