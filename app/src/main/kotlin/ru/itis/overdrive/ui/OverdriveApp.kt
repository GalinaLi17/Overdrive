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

/**
 * Каркас приложения.
 *
 * NavigationSuiteScaffold сам выбирает вид навигации по ширине окна:
 * телефон — нижняя панель, планшет/раскрытый фолд — боковая NavigationRail.
 * Внутри — NavDisplay из Navigation 3, который показывает верхний экран стека.
 */
@Composable
fun OverdriveApp(
    navigator: Navigator,
    entryProviderInstallers: Set<EntryProviderInstaller>,
) {
    // Вкладка определяется по первому экрану в стеке. На экранах входа вкладки нет —
    // тогда нижнюю/боковую панель не показываем.
    val currentTab = TopLevelDestination.entries.firstOrNull { it.key == navigator.backStack.firstOrNull() }

    if (currentTab == null) {
        OverdriveNavDisplay(navigator, entryProviderInstallers)
        return
    }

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

/** NavDisplay из Navigation 3: показывает верхний экран стека. */
@Composable
private fun OverdriveNavDisplay(
    navigator: Navigator,
    entryProviderInstallers: Set<EntryProviderInstaller>,
) {
    NavDisplay(
        backStack = navigator.backStack,
        onBack = { navigator.goBack() },
        entryDecorators = listOf(
            // Сохраняет состояние экранов (скролл, ввод) при сгибе/повороте
            rememberSaveableStateHolderNavEntryDecorator(),
            // Даёт каждому экрану свою ViewModel, которая удаляется, когда экран закрыт
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider<NavKey> {
            entryProviderInstallers.forEach { install -> this.install() }
        },
    )
}
