package ru.itis.overdrive.feature.auth.impl.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.IntoSet
import ru.itis.overdrive.core.navigation.EntryProviderInstaller
import ru.itis.overdrive.core.navigation.Navigator
import ru.itis.overdrive.feature.auth.api.LoginKey
import ru.itis.overdrive.feature.auth.api.RegisterKey
import ru.itis.overdrive.feature.auth.impl.login.LoginScreen
import ru.itis.overdrive.feature.auth.impl.register.RegisterScreen

/** Регистрирует экраны входа и регистрации в общей навигации. */
@Module
@InstallIn(ActivityRetainedComponent::class)
internal object AuthNavigationModule {

    @IntoSet
    @Provides
    fun provideEntryProviderInstaller(navigator: Navigator): EntryProviderInstaller = {
        entry<LoginKey> {
            LoginScreen(onRegisterClick = { navigator.navigate(RegisterKey) })
        }
        entry<RegisterKey> {
            RegisterScreen(onBackToLogin = { navigator.goBack() })
        }
    }
}
