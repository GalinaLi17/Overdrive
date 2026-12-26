package ru.itis.overdrive.feature.season.impl.di

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.ui.res.stringResource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.IntoSet
import ru.itis.overdrive.core.designsystem.components.EmptyState
import ru.itis.overdrive.core.navigation.EntryProviderInstaller
import ru.itis.overdrive.core.navigation.Navigator
import ru.itis.overdrive.feature.details.api.ConstructorDetailsKey
import ru.itis.overdrive.feature.details.api.DriverDetailsKey
import ru.itis.overdrive.feature.season.api.RaceResultsKey
import ru.itis.overdrive.feature.season.api.SeasonKey
import ru.itis.overdrive.feature.season.impl.R
import ru.itis.overdrive.feature.season.impl.results.RaceResultsScreen
import ru.itis.overdrive.feature.season.impl.season.SeasonScreen

@Module
@InstallIn(ActivityRetainedComponent::class)
internal object SeasonNavigationModule {

    @OptIn(ExperimentalMaterial3AdaptiveApi::class)
    @IntoSet
    @Provides
    fun provideEntryProviderInstaller(navigator: Navigator): EntryProviderInstaller = {
        entry<SeasonKey>(
            metadata = ListDetailSceneStrategy.listPane(
                detailPlaceholder = { EmptyState(title = stringResource(R.string.season_select_detail)) },
            ),
        ) {
            SeasonScreen(
                isRootActive = navigator.currentKey == SeasonKey,
                onOpenRaceResults = { season, round ->
                    navigator.navigateFromRoot(SeasonKey, RaceResultsKey(season, round))
                },
                onOpenDriver = { navigator.navigateFromRoot(SeasonKey, DriverDetailsKey(it)) },
                onOpenConstructor = { navigator.navigateFromRoot(SeasonKey, ConstructorDetailsKey(it)) },
            )
        }
        entry<RaceResultsKey>(metadata = ListDetailSceneStrategy.detailPane()) { key ->
            RaceResultsScreen(
                key = key,
                onBack = { navigator.goBack() },
                onOpenDriver = { navigator.navigate(DriverDetailsKey(it)) },
            )
        }
    }
}
