package ru.itis.overdrive.feature.details.impl.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.IntoSet
import ru.itis.overdrive.core.navigation.EntryProviderInstaller
import ru.itis.overdrive.core.navigation.Navigator
import ru.itis.overdrive.feature.details.api.ConstructorDetailsKey
import ru.itis.overdrive.feature.details.api.DriverDetailsKey
import ru.itis.overdrive.feature.details.impl.constructor.ConstructorDetailsScreen
import ru.itis.overdrive.feature.details.impl.driver.DriverDetailsScreen

@Module
@InstallIn(ActivityRetainedComponent::class)
internal object DetailsNavigationModule {

    @IntoSet
    @Provides
    fun provideEntryProviderInstaller(navigator: Navigator): EntryProviderInstaller = {
        entry<DriverDetailsKey> { key ->
            DriverDetailsScreen(key = key, onBack = { navigator.goBack() })
        }
        entry<ConstructorDetailsKey> { key ->
            ConstructorDetailsScreen(key = key, onBack = { navigator.goBack() })
        }
    }
}
