package ru.itis.overdrive.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import ru.itis.overdrive.core.database.dao.CacheDao
import ru.itis.overdrive.core.database.dao.FavoriteDao
import ru.itis.overdrive.core.database.dao.UserDao
import ru.itis.overdrive.core.database.entity.CacheEntryEntity
import ru.itis.overdrive.core.database.entity.FavoriteEntity
import ru.itis.overdrive.core.database.entity.UserEntity

@Database(
    entities = [UserEntity::class, FavoriteEntity::class, CacheEntryEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class OverdriveDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun cacheDao(): CacheDao
}
