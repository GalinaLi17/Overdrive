package ru.itis.overdrive.core.data.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import ru.itis.overdrive.core.data.repository.AuthRepositoryImpl
import ru.itis.overdrive.core.data.repository.DetailsRepositoryImpl
import ru.itis.overdrive.core.data.repository.FavoritesRepositoryImpl
import ru.itis.overdrive.core.data.repository.HistoryRepositoryImpl
import ru.itis.overdrive.core.data.repository.SeasonRepositoryImpl
import ru.itis.overdrive.core.data.repository.SettingsRepositoryImpl
import ru.itis.overdrive.core.domain.repository.AuthRepository
import ru.itis.overdrive.core.domain.repository.DetailsRepository
import ru.itis.overdrive.core.domain.repository.FavoritesRepository
import ru.itis.overdrive.core.domain.repository.HistoryRepository
import ru.itis.overdrive.core.domain.repository.SeasonRepository
import ru.itis.overdrive.core.domain.repository.SettingsRepository
import java.time.Clock
import javax.inject.Singleton

/** Связывает интерфейсы репозиториев из domain с их реализациями. */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindSeasonRepository(impl: SeasonRepositoryImpl): SeasonRepository

    @Binds
    @Singleton
    abstract fun bindHistoryRepository(impl: HistoryRepositoryImpl): HistoryRepository

    @Binds
    @Singleton
    abstract fun bindDetailsRepository(impl: DetailsRepositoryImpl): DetailsRepository

    @Binds
    @Singleton
    abstract fun bindFavoritesRepository(impl: FavoritesRepositoryImpl): FavoritesRepository

    companion object {

        /** Текущее время. Через DI — чтобы в тестах можно было подставить фиксированное. */
        @Provides
        @Singleton
        fun provideClock(): Clock = Clock.systemDefaultZone()

        @Suppress("InjectDispatcher") // это и есть место, где диспетчер внедряется
        @Provides
        @DefaultDispatcher
        fun provideDefaultDispatcher(): CoroutineDispatcher = Dispatchers.Default
    }
}
