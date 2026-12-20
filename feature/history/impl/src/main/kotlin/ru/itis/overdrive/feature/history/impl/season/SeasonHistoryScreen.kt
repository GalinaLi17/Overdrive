package ru.itis.overdrive.feature.history.impl.season

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.itis.overdrive.core.designsystem.components.BackNavigationIcon
import ru.itis.overdrive.core.designsystem.components.ConstructorStandingRow
import ru.itis.overdrive.core.designsystem.components.DriverStandingRow
import ru.itis.overdrive.core.designsystem.components.EmptyState
import ru.itis.overdrive.core.designsystem.components.ErrorState
import ru.itis.overdrive.core.designsystem.components.ScreenScaffold
import ru.itis.overdrive.core.designsystem.components.ShimmerList
import ru.itis.overdrive.core.mvi.CollectEffects
import ru.itis.overdrive.feature.history.api.SeasonHistoryKey
import ru.itis.overdrive.feature.history.impl.R
import ru.itis.overdrive.feature.history.impl.common.errorText

@Composable
internal fun SeasonHistoryScreen(
    key: SeasonHistoryKey,
    onBack: () -> Unit,
    onOpenDriver: (String) -> Unit,
    onOpenConstructor: (String) -> Unit,
) {
    val viewModel = hiltViewModel<SeasonHistoryViewModel, SeasonHistoryViewModel.Factory>(
        creationCallback = { factory -> factory.create(key) },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is SeasonHistoryEffect.OpenDriver -> onOpenDriver(effect.driverId)
            is SeasonHistoryEffect.OpenConstructor -> onOpenConstructor(effect.constructorId)
        }
    }
    SeasonHistoryContent(season = key.season, state = state, onIntent = viewModel::onIntent, onBack = onBack)
}

@Composable
internal fun SeasonHistoryContent(
    season: Int,
    state: SeasonHistoryState,
    onIntent: (SeasonHistoryIntent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        title = stringResource(R.string.history_season_title, season),
        navigationIcon = { BackNavigationIcon(onBack) },
        modifier = modifier,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            PrimaryTabRow(selectedTabIndex = state.selectedTab.ordinal) {
                SeasonHistoryTab.entries.forEach { tab ->
                    Tab(
                        selected = tab == state.selectedTab,
                        onClick = { onIntent(SeasonHistoryIntent.SelectTab(tab)) },
                        text = { Text(stringResource(tab.titleRes())) },
                    )
                }
            }
            when {
                state.isLoading -> ShimmerList()
                state.error != null -> ErrorState(
                    message = errorText(state.error),
                    onRetry = { onIntent(SeasonHistoryIntent.Retry) },
                )
                state.selectedTab == SeasonHistoryTab.DRIVERS -> DriversTable(state, onIntent)
                else -> ConstructorsTable(state, onIntent)
            }
        }
    }
}

@Composable
private fun DriversTable(state: SeasonHistoryState, onIntent: (SeasonHistoryIntent) -> Unit) {
    LazyColumn {
        items(state.drivers, key = { it.driver.id }) { standing ->
            DriverStandingRow(
                position = standing.position,
                name = standing.driver.fullName,
                teamName = standing.constructor?.name,
                points = standing.points,
                wins = standing.wins,
                onClick = { onIntent(SeasonHistoryIntent.DriverClicked(standing.driver.id)) },
            )
        }
    }
}

@Composable
private fun ConstructorsTable(state: SeasonHistoryState, onIntent: (SeasonHistoryIntent) -> Unit) {
    // в 1950–1957 кубка конструкторов не было, таблица пустая
    if (state.constructors.isEmpty()) {
        EmptyState(title = stringResource(R.string.history_no_constructors_cup))
        return
    }
    LazyColumn {
        items(state.constructors, key = { it.constructor.id }) { standing ->
            ConstructorStandingRow(
                position = standing.position,
                name = standing.constructor.name,
                points = standing.points,
                wins = standing.wins,
                onClick = { onIntent(SeasonHistoryIntent.ConstructorClicked(standing.constructor.id)) },
            )
        }
    }
}

private fun SeasonHistoryTab.titleRes(): Int = when (this) {
    SeasonHistoryTab.DRIVERS -> R.string.history_drivers
    SeasonHistoryTab.CONSTRUCTORS -> R.string.history_constructors
}
