package ru.itis.overdrive.feature.favorites.impl.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.IntoSet
import ru.itis.overdrive.core.navigation.EntryProviderInstaller
import ru.itis.overdrive.feature.favorites.api.FavoritesKey
import ru.itis.overdrive.feature.favorites.impl.FavoritesScreen

/** Регистрирует экраны фичи в общей навигации приложения. */
@Module
@InstallIn(ActivityRetainedComponent::class)
internal object FavoritesNavigationModule {

    @IntoSet
    @Provides
    fun provideEntryProviderInstaller(): EntryProviderInstaller = {
        entry<FavoritesKey> { FavoritesScreen() }
    }
}
