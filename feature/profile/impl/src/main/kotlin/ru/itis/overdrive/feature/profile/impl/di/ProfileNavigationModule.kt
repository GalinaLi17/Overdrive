package ru.itis.overdrive.feature.profile.impl.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.IntoSet
import ru.itis.overdrive.core.navigation.EntryProviderInstaller
import ru.itis.overdrive.feature.profile.api.ProfileKey
import ru.itis.overdrive.feature.profile.impl.ProfileScreen

/** Регистрирует экран Профиля в общей навигации приложения. */
@Module
@InstallIn(ActivityRetainedComponent::class)
internal object ProfileNavigationModule {

    @IntoSet
    @Provides
    fun provideEntryProviderInstaller(): EntryProviderInstaller = {
        entry<ProfileKey> { ProfileScreen() }
    }
}
