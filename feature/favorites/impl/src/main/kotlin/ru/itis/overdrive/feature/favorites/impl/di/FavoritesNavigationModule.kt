package ru.itis.overdrive.feature.favorites.impl.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.IntoSet
import ru.itis.overdrive.core.navigation.EntryProviderInstaller
import ru.itis.overdrive.core.navigation.Navigator
import ru.itis.overdrive.feature.details.api.ConstructorDetailsKey
import ru.itis.overdrive.feature.details.api.DriverDetailsKey
import ru.itis.overdrive.feature.favorites.api.FavoritesKey
import ru.itis.overdrive.feature.favorites.impl.FavoritesScreen
import ru.itis.overdrive.feature.history.api.HistoryKey

@Module
@InstallIn(ActivityRetainedComponent::class)
internal object FavoritesNavigationModule {

    @IntoSet
    @Provides
    fun provideEntryProviderInstaller(navigator: Navigator): EntryProviderInstaller = {
        entry<FavoritesKey> {
            FavoritesScreen(
                onOpenDriver = { navigator.navigate(DriverDetailsKey(it)) },
                onOpenConstructor = { navigator.navigate(ConstructorDetailsKey(it)) },
                // кнопка в пустом состоянии переключает на вкладку истории
                onOpenHistory = { navigator.resetTo(HistoryKey) },
            )
        }
    }
}
