package ru.itis.overdrive.feature.season.impl.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.IntoSet
import ru.itis.overdrive.core.navigation.EntryProviderInstaller
import ru.itis.overdrive.core.navigation.Navigator
import ru.itis.overdrive.feature.details.api.ConstructorDetailsKey
import ru.itis.overdrive.feature.details.api.DriverDetailsKey
import ru.itis.overdrive.feature.season.api.RaceResultsKey
import ru.itis.overdrive.feature.season.api.SeasonKey
import ru.itis.overdrive.feature.season.impl.results.RaceResultsScreen
import ru.itis.overdrive.feature.season.impl.season.SeasonScreen

@Module
@InstallIn(ActivityRetainedComponent::class)
internal object SeasonNavigationModule {

    @IntoSet
    @Provides
    fun provideEntryProviderInstaller(navigator: Navigator): EntryProviderInstaller = {
        entry<SeasonKey> {
            SeasonScreen(
                onOpenRaceResults = { season, round -> navigator.navigate(RaceResultsKey(season, round)) },
                onOpenDriver = { navigator.navigate(DriverDetailsKey(it)) },
                onOpenConstructor = { navigator.navigate(ConstructorDetailsKey(it)) },
            )
        }
        entry<RaceResultsKey> { key ->
            RaceResultsScreen(
                key = key,
                onBack = { navigator.goBack() },
                onOpenDriver = { navigator.navigate(DriverDetailsKey(it)) },
            )
        }
    }
}
