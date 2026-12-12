package ru.itis.overdrive.core.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ru.itis.overdrive.core.data.repository.SettingsRepositoryImpl
import ru.itis.overdrive.core.domain.repository.SettingsRepository
import javax.inject.Singleton

/** Связывает интерфейсы репозиториев из domain с их реализациями. */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository
}
