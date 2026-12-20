package ru.itis.overdrive.feature.history.impl.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.IntoSet
import ru.itis.overdrive.core.navigation.EntryProviderInstaller
import ru.itis.overdrive.core.navigation.Navigator
import ru.itis.overdrive.feature.details.api.ConstructorDetailsKey
import ru.itis.overdrive.feature.details.api.DriverDetailsKey
import ru.itis.overdrive.feature.history.api.HistoryKey
import ru.itis.overdrive.feature.history.api.SeasonHistoryKey
import ru.itis.overdrive.feature.history.impl.history.HistoryScreen
import ru.itis.overdrive.feature.history.impl.season.SeasonHistoryScreen

@Module
@InstallIn(ActivityRetainedComponent::class)
internal object HistoryNavigationModule {

    @IntoSet
    @Provides
    fun provideEntryProviderInstaller(navigator: Navigator): EntryProviderInstaller = {
        entry<HistoryKey> {
            HistoryScreen(
                onOpenSeason = { navigator.navigate(SeasonHistoryKey(it)) },
                onOpenDriver = { navigator.navigate(DriverDetailsKey(it)) },
                onOpenConstructor = { navigator.navigate(ConstructorDetailsKey(it)) },
            )
        }
        entry<SeasonHistoryKey> { key ->
            SeasonHistoryScreen(
                key = key,
                onBack = { navigator.goBack() },
                onOpenDriver = { navigator.navigate(DriverDetailsKey(it)) },
                onOpenConstructor = { navigator.navigate(ConstructorDetailsKey(it)) },
            )
        }
    }
}
