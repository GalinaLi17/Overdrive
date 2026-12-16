package ru.itis.overdrive.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import ru.itis.overdrive.core.database.entity.CacheEntryEntity

@Dao
interface CacheDao {

    @Query("SELECT * FROM cache WHERE `key` = :key LIMIT 1")
    suspend fun get(key: String): CacheEntryEntity?

    @Upsert
    suspend fun put(entry: CacheEntryEntity)
}
