package ru.itis.overdrive.feature.history.impl.di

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
import ru.itis.overdrive.feature.history.api.HistoryKey
import ru.itis.overdrive.feature.history.api.SeasonHistoryKey
import ru.itis.overdrive.feature.history.impl.R
import ru.itis.overdrive.feature.history.impl.history.HistoryScreen
import ru.itis.overdrive.feature.history.impl.season.SeasonHistoryScreen

@Module
@InstallIn(ActivityRetainedComponent::class)
internal object HistoryNavigationModule {

    @OptIn(ExperimentalMaterial3AdaptiveApi::class)
    @IntoSet
    @Provides
    fun provideEntryProviderInstaller(navigator: Navigator): EntryProviderInstaller = {
        entry<HistoryKey>(
            metadata = ListDetailSceneStrategy.listPane(
                detailPlaceholder = { EmptyState(title = stringResource(R.string.history_select_detail)) },
            ),
        ) {
            HistoryScreen(
                onOpenSeason = { navigator.navigateFromRoot(HistoryKey, SeasonHistoryKey(it)) },
                onOpenDriver = { navigator.navigateFromRoot(HistoryKey, DriverDetailsKey(it)) },
                onOpenConstructor = { navigator.navigateFromRoot(HistoryKey, ConstructorDetailsKey(it)) },
            )
        }
        entry<SeasonHistoryKey>(metadata = ListDetailSceneStrategy.detailPane()) { key ->
            SeasonHistoryScreen(
                key = key,
                onBack = { navigator.goBack() },
                onOpenDriver = { navigator.navigate(DriverDetailsKey(it)) },
                onOpenConstructor = { navigator.navigate(ConstructorDetailsKey(it)) },
            )
        }
    }
}
