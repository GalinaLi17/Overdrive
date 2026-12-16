package ru.itis.overdrive.feature.details.impl.di

import androidx.compose.ui.res.stringResource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.IntoSet
import ru.itis.overdrive.core.navigation.EntryProviderInstaller
import ru.itis.overdrive.core.navigation.Navigator
import ru.itis.overdrive.feature.details.api.ConstructorDetailsKey
import ru.itis.overdrive.feature.details.api.DriverDetailsKey
import ru.itis.overdrive.feature.details.impl.DetailsPlaceholderScreen
import ru.itis.overdrive.feature.details.impl.R

@Module
@InstallIn(ActivityRetainedComponent::class)
internal object DetailsNavigationModule {

    @IntoSet
    @Provides
    fun provideEntryProviderInstaller(navigator: Navigator): EntryProviderInstaller = {
        entry<DriverDetailsKey> {
            DetailsPlaceholderScreen(stringResource(R.string.details_driver_title)) { navigator.goBack() }
        }
        entry<ConstructorDetailsKey> {
            DetailsPlaceholderScreen(stringResource(R.string.details_constructor_title)) { navigator.goBack() }
        }
    }
}
