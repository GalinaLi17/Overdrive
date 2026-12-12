package ru.itis.overdrive.feature.season.impl.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.IntoSet
import ru.itis.overdrive.core.navigation.EntryProviderInstaller
import ru.itis.overdrive.feature.season.api.SeasonKey
import ru.itis.overdrive.feature.season.impl.SeasonScreen

/** Регистрирует экраны фичи в общей навигации приложения. */
@Module
@InstallIn(ActivityRetainedComponent::class)
internal object SeasonNavigationModule {

    @IntoSet
    @Provides
    fun provideEntryProviderInstaller(): EntryProviderInstaller = {
        entry<SeasonKey> { SeasonScreen() }
    }
}
