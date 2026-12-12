package ru.itis.overdrive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import ru.itis.overdrive.core.designsystem.theme.OverdriveTheme
import ru.itis.overdrive.core.domain.model.ThemeMode
import ru.itis.overdrive.core.navigation.EntryProviderInstaller
import ru.itis.overdrive.core.navigation.Navigator
import ru.itis.overdrive.feature.season.api.SeasonKey
import ru.itis.overdrive.ui.OverdriveApp
import javax.inject.Inject

/** Единственная Activity. Весь UI — на Compose. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var navigator: Navigator

    /** Экраны, которые зарегистрировали все фичи (через @IntoSet в их impl-модулях). */
    @Inject
    lateinit var entryProviderInstallers: Set<@JvmSuppressWildcards EntryProviderInstaller>

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Стартовый экран. На этапе 4 здесь будет выбор: экран входа или «Сезон».
        if (navigator.backStack.isEmpty()) {
            navigator.resetTo(SeasonKey)
        }

        setContent {
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            val mode = themeMode

            // Пока тема читается из DataStore (доли секунды), ничего не рисуем — так нет «мигания».
            if (mode != null) {
                val darkTheme = when (mode) {
                    ThemeMode.SYSTEM -> isSystemInDarkTheme()
                    ThemeMode.LIGHT -> false
                    ThemeMode.DARK -> true
                }
                OverdriveTheme(darkTheme = darkTheme) {
                    OverdriveApp(
                        navigator = navigator,
                        entryProviderInstallers = entryProviderInstallers,
                    )
                }
            }
        }
    }
}
