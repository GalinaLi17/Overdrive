package ru.itis.overdrive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import ru.itis.overdrive.core.designsystem.theme.OverdriveTheme
import ru.itis.overdrive.core.domain.model.ThemeMode
import ru.itis.overdrive.core.navigation.EntryProviderInstaller
import ru.itis.overdrive.core.navigation.Navigator
import ru.itis.overdrive.feature.auth.api.AuthKeys
import ru.itis.overdrive.feature.auth.api.LoginKey
import ru.itis.overdrive.feature.season.api.SeasonKey
import ru.itis.overdrive.ui.OverdriveApp
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var navigator: Navigator

    @Inject
    lateinit var entryProviderInstallers: Set<@JvmSuppressWildcards EntryProviderInstaller>

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val state = uiState

            // пока тема и сессия не прочитались, ничего не рисую — так нет мигания
            if (state is MainUiState.Ready) {
                LaunchedEffect(state.isLoggedIn) { syncNavigationWithSession(state.isLoggedIn) }

                val darkTheme = when (state.themeMode) {
                    ThemeMode.SYSTEM -> isSystemInDarkTheme()
                    ThemeMode.LIGHT -> false
                    ThemeMode.DARK -> true
                }
                OverdriveTheme(darkTheme = darkTheme) {
                    if (navigator.backStack.isNotEmpty()) {
                        OverdriveApp(
                            navigator = navigator,
                            entryProviderInstallers = entryProviderInstallers,
                        )
                    }
                }
            }
        }
    }

    // вышла -> экран входа, вошла -> сезон.
    // при повороте и сгибе фолда стек не трогаю
    private fun syncNavigationWithSession(isLoggedIn: Boolean) {
        val current = navigator.currentKey
        val onAuthScreen = current != null && current in AuthKeys
        when {
            isLoggedIn && (current == null || onAuthScreen) -> navigator.resetTo(SeasonKey)
            !isLoggedIn && !onAuthScreen -> navigator.resetTo(LoginKey)
        }
    }
}
