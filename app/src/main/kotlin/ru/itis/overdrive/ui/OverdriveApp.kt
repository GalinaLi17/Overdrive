package ru.itis.overdrive.ui

import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import ru.itis.overdrive.core.navigation.EntryProviderInstaller
import ru.itis.overdrive.core.navigation.Navigator
import ru.itis.overdrive.navigation.TopLevelDestination

@Composable
fun OverdriveApp(
    navigator: Navigator,
    entryProviderInstallers: Set<EntryProviderInstaller>,
) {
    // на экранах входа вкладки нет -> панель навигации не показываю
    val currentTab = TopLevelDestination.entries.firstOrNull { it.key == navigator.backStack.firstOrNull() }

    if (currentTab == null) {
        OverdriveNavDisplay(navigator, entryProviderInstallers)
        return
    }

    // сам выбирает нижнюю панель или боковую (на широком экране)
    NavigationSuiteScaffold(
        navigationSuiteItems = {
            TopLevelDestination.entries.forEach { destination ->
                item(
                    selected = destination == currentTab,
                    onClick = { navigator.resetTo(destination.key) },
                    icon = { Icon(destination.icon, contentDescription = null) },
                    label = { Text(stringResource(destination.labelRes)) },
                )
            }
        },
    ) {
        OverdriveNavDisplay(navigator, entryProviderInstallers)
    }
}

@Composable
private fun OverdriveNavDisplay(
    navigator: Navigator,
    entryProviderInstallers: Set<EntryProviderInstaller>,
) {
    NavDisplay(
        backStack = navigator.backStack,
        onBack = { navigator.goBack() },
        entryDecorators = listOf(
            // сохраняет скролл и ввод при повороте/сгибе
            rememberSaveableStateHolderNavEntryDecorator(),
            // у каждого экрана своя viewmodel, иначе init (и screen_view) срабатывал бы один раз
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider<NavKey> {
            entryProviderInstallers.forEach { install -> this.install() }
        },
    )
}
