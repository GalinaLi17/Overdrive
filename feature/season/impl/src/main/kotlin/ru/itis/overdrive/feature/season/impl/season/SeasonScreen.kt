package ru.itis.overdrive.feature.season.impl.season

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.itis.overdrive.core.designsystem.components.ConstructorStandingRow
import ru.itis.overdrive.core.designsystem.components.DriverStandingRow
import ru.itis.overdrive.core.designsystem.components.EmptyState
import ru.itis.overdrive.core.designsystem.components.ErrorState
import ru.itis.overdrive.core.designsystem.components.ScreenScaffold
import ru.itis.overdrive.core.designsystem.components.ShimmerList
import ru.itis.overdrive.core.designsystem.theme.NeutralTeamColor
import ru.itis.overdrive.core.mvi.CollectEffects
import ru.itis.overdrive.feature.season.impl.R
import ru.itis.overdrive.feature.season.impl.common.errorText
import ru.itis.overdrive.feature.season.impl.season.components.LeadersBlock
import ru.itis.overdrive.feature.season.impl.season.components.RaceRow

@Composable
internal fun SeasonScreen(
    isRootActive: Boolean,
    onOpenRaceResults: (season: Int, round: Int) -> Unit,
    onOpenDriver: (String) -> Unit,
    onOpenConstructor: (String) -> Unit,
    viewModel: SeasonViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is SeasonEffect.OpenRaceResults -> onOpenRaceResults(effect.season, effect.round)
            is SeasonEffect.OpenDriver -> onOpenDriver(effect.driverId)
            is SeasonEffect.OpenConstructor -> onOpenConstructor(effect.constructorId)
        }
    }
    SeasonContent(
        state = state,
        onIntent = viewModel::onIntent,
        isRootActive = isRootActive,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SeasonContent(
    state: SeasonState,
    onIntent: (SeasonIntent) -> Unit,
    isRootActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    // На фолде список может быть по-прежнему виден рядом с карточкой.
    // Пока карточка открыта, Back должен закрыть её, а не переключать вкладку списка.
    BackHandler(enabled = isRootActive && state.selectedTab != SeasonTab.CALENDAR) {
        onIntent(SeasonIntent.BackToCalendar)
        listState.requestScrollToItem(0)
    }

    val title = state.season?.let { stringResource(R.string.season_title_year, it) }
        ?: stringResource(R.string.season_title)

    ScreenScaffold(title = title, modifier = modifier) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when {
            state.isLoading && !state.hasContent -> ShimmerList(modifier = contentModifier)
            state.error != null -> ErrorState(
                message = errorText(state.error),
                onRetry = { onIntent(SeasonIntent.Retry) },
                modifier = contentModifier,
            )
            !state.hasContent -> EmptyState(title = stringResource(R.string.season_empty), modifier = contentModifier)
            else -> PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = { onIntent(SeasonIntent.Refresh) },
                modifier = contentModifier,
            ) {
                SeasonList(state = state, onIntent = onIntent, listState = listState)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SeasonList(
    state: SeasonState,
    onIntent: (SeasonIntent) -> Unit,
    listState: LazyListState,
) {
    LazyColumn(modifier = Modifier.fillMaxSize(), state = listState) {
        item(key = "leaders") {
            LeadersBlock(
                season = state.season,
                driverLeader = state.leaders?.driverLeader,
                gapToSecond = state.leaders?.gapToSecond,
                constructorLeader = state.leaders?.constructorLeader,
                nextRace = state.nextRace,
                onDriverClick = { onIntent(SeasonIntent.DriverClicked(it)) },
                onConstructorClick = { onIntent(SeasonIntent.ConstructorClicked(it)) },
            )
        }
        // вкладки «прилипают» к верху, когда лидеров прокрутили
        stickyHeader(key = "tabs") {
            SeasonTabs(selected = state.selectedTab, onSelect = { onIntent(SeasonIntent.SelectTab(it)) })
        }
        when (state.selectedTab) {
            SeasonTab.CALENDAR -> calendarItems(state.races, onIntent)
            SeasonTab.DRIVERS -> driverItems(state, onIntent)
            SeasonTab.CONSTRUCTORS -> constructorItems(state, onIntent)
        }
    }
}

@Composable
private fun SeasonTabs(selected: SeasonTab, onSelect: (SeasonTab) -> Unit) {
    PrimaryTabRow(
        selectedTabIndex = selected.ordinal,
        modifier = Modifier.background(MaterialTheme.colorScheme.surface),
    ) {
        SeasonTab.entries.forEach { tab ->
            Tab(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                text = { Text(stringResource(tab.titleRes())) },
            )
        }
    }
}

private fun LazyListScope.calendarItems(races: List<RaceItem>, onIntent: (SeasonIntent) -> Unit) {
    items(races, key = { "race_${it.race.round}" }) { item ->
        RaceRow(item = item, onClick = { onIntent(SeasonIntent.RaceClicked(item)) })
    }
}

private fun LazyListScope.driverItems(state: SeasonState, onIntent: (SeasonIntent) -> Unit) {
    items(state.drivers, key = { "driver_${it.driver.id}" }) { standing ->
        DriverStandingRow(
            position = standing.position,
            name = standing.driver.fullName,
            teamName = standing.constructor?.name,
            points = standing.points,
            wins = standing.wins,
            photoUrl = standing.photoUrl,
            teamColor = standing.teamColor?.let { Color(it) } ?: NeutralTeamColor,
            onClick = { onIntent(SeasonIntent.DriverClicked(standing.driver.id)) },
        )
    }
}

private fun LazyListScope.constructorItems(state: SeasonState, onIntent: (SeasonIntent) -> Unit) {
    items(state.constructors, key = { "constructor_${it.constructor.id}" }) { standing ->
        ConstructorStandingRow(
            position = standing.position,
            name = standing.constructor.name,
            points = standing.points,
            wins = standing.wins,
            teamColor = standing.teamColor?.let { Color(it) } ?: NeutralTeamColor,
            onClick = { onIntent(SeasonIntent.ConstructorClicked(standing.constructor.id)) },
        )
    }
}

private fun SeasonTab.titleRes(): Int = when (this) {
    SeasonTab.CALENDAR -> R.string.season_tab_calendar
    SeasonTab.DRIVERS -> R.string.season_tab_drivers
    SeasonTab.CONSTRUCTORS -> R.string.season_tab_constructors
}
