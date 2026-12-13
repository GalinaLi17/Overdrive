package ru.itis.overdrive.core.database.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ru.itis.overdrive.core.database.OverdriveDatabase
import ru.itis.overdrive.core.database.dao.CacheDao
import ru.itis.overdrive.core.database.dao.FavoriteDao
import ru.itis.overdrive.core.database.dao.UserDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): OverdriveDatabase =
        Room.databaseBuilder(context, OverdriveDatabase::class.java, "overdrive.db").build()

    @Provides
    fun provideUserDao(database: OverdriveDatabase): UserDao = database.userDao()

    @Provides
    fun provideFavoriteDao(database: OverdriveDatabase): FavoriteDao = database.favoriteDao()

    @Provides
    fun provideCacheDao(database: OverdriveDatabase): CacheDao = database.cacheDao()
}
