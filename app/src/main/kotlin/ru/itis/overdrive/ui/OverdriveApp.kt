package ru.itis.overdrive.ui

import androidx.activity.compose.BackHandler
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirectiveWithTwoPanesOnMediumWidth
import androidx.compose.material3.adaptive.navigation.BackNavigationBehavior
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import ru.itis.overdrive.core.navigation.EntryProviderInstaller
import ru.itis.overdrive.core.navigation.Navigator
import ru.itis.overdrive.feature.history.api.HistoryKey
import ru.itis.overdrive.feature.season.api.SeasonKey
import ru.itis.overdrive.navigation.TopLevelDestination

@Composable
fun OverdriveApp(
    navigator: Navigator,
    entryProviderInstallers: Set<EntryProviderInstaller>,
) {
    // на экранах входа вкладки нет -> панель навигации не показываю
    val currentTab = TopLevelDestination.entries.firstOrNull { it.key == navigator.backStack.firstOrNull() }

    // На корневых вкладках, кроме «Сезона», Navigation 3 не имеет экрана для возврата.
    // Перехватываю Back только здесь, вложенными экранами по-прежнему управляет NavDisplay.
    BackHandler(
        enabled = currentTab != null &&
            currentTab != TopLevelDestination.SEASON &&
            navigator.backStack.size == 1,
    ) {
        navigator.goBack(fallback = SeasonKey)
    }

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

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
private fun OverdriveNavDisplay(
    navigator: Navigator,
    entryProviderInstallers: Set<EntryProviderInstaller>,
) {
    val root = navigator.backStack.firstOrNull()
    val adaptiveInfo = currentWindowAdaptiveInfoV2()
    val useListDetail = (root == SeasonKey || root == HistoryKey) && !adaptiveInfo.windowPosture.isTabletop
    // на средних планшетах даю две панели, только если для них достаточно места
    val windowWidth = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }
    val directive = if (windowWidth >= 720.dp) {
        calculatePaneScaffoldDirectiveWithTwoPanesOnMediumWidth(adaptiveInfo)
    } else {
        calculatePaneScaffoldDirective(adaptiveInfo)
    }
    val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>(
        backNavigationBehavior = BackNavigationBehavior.PopLatest,
        directive = directive,
    )
    val provider = remember(entryProviderInstallers) {
        entryProvider<NavKey> {
            entryProviderInstallers.forEach { install -> this.install() }
        }
    }

    NavDisplay(
        backStack = navigator.backStack,
        onBack = { navigator.goBack() },
        entryDecorators = listOf(
            // сохраняет скролл и ввод при повороте/сгибе
            rememberSaveableStateHolderNavEntryDecorator(),
            // у каждого экрана своя viewmodel, иначе init (и screen_view) срабатывал бы один раз
            rememberViewModelStoreNavEntryDecorator(),
        ),
        // в table-top результаты занимают всю ширину и делятся по горизонтальному сгибу
        sceneStrategies = if (useListDetail) listOf(listDetailStrategy) else emptyList(),
        entryProvider = provider,
    )
}
