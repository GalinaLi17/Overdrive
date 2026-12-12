package ru.itis.overdrive.feature.history.impl.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.IntoSet
import ru.itis.overdrive.core.navigation.EntryProviderInstaller
import ru.itis.overdrive.feature.history.api.HistoryKey
import ru.itis.overdrive.feature.history.impl.HistoryScreen

/** Регистрирует экраны фичи в общей навигации приложения. */
@Module
@InstallIn(ActivityRetainedComponent::class)
internal object HistoryNavigationModule {

    @IntoSet
    @Provides
    fun provideEntryProviderInstaller(): EntryProviderInstaller = {
        entry<HistoryKey> { HistoryScreen() }
    }
}
