package ru.itis.overdrive.feature.history.impl.history

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.itis.overdrive.core.designsystem.components.ScreenScaffold
import ru.itis.overdrive.core.mvi.CollectEffects
import ru.itis.overdrive.feature.history.impl.R
import ru.itis.overdrive.feature.history.impl.common.errorText
import ru.itis.overdrive.feature.history.impl.history.components.ArchiveRow
import ru.itis.overdrive.feature.history.impl.history.components.HistorySearchField
import ru.itis.overdrive.feature.history.impl.history.components.InlineError
import ru.itis.overdrive.feature.history.impl.history.components.InlineLoading
import ru.itis.overdrive.feature.history.impl.history.components.LegendCard
import ru.itis.overdrive.feature.history.impl.history.components.SearchResultRow
import ru.itis.overdrive.feature.history.impl.history.components.SectionTitle

@Composable
internal fun HistoryScreen(
    onOpenSeason: (Int) -> Unit,
    onOpenDriver: (String) -> Unit,
    onOpenConstructor: (String) -> Unit,
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is HistoryEffect.OpenSeason -> onOpenSeason(effect.season)
            is HistoryEffect.OpenDriver -> onOpenDriver(effect.driverId)
            is HistoryEffect.OpenConstructor -> onOpenConstructor(effect.constructorId)
        }
    }
    HistoryContent(state = state, onIntent = viewModel::onIntent)
}

@Composable
internal fun HistoryContent(
    state: HistoryState,
    onIntent: (HistoryIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(title = stringResource(R.string.history_title), modifier = modifier) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            item(key = "search") {
                HistorySearchField(
                    query = state.query,
                    onQueryChange = { onIntent(HistoryIntent.QueryChanged(it)) },
                    onClear = { onIntent(HistoryIntent.ClearQuery) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
            if (state.isSearchMode) {
                searchItems(state, onIntent)
            } else {
                legendAndArchiveItems(state, onIntent)
            }
        }
    }
}

private fun LazyListScope.legendAndArchiveItems(state: HistoryState, onIntent: (HistoryIntent) -> Unit) {
    state.legend?.let { legend ->
        item(key = "legend") {
            LegendCard(
                legend = legend,
                onClick = { onIntent(HistoryIntent.DriverClicked(legend.driver.id)) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
    }
    item(key = "archive_title") { SectionTitle(stringResource(R.string.history_archive)) }
    when {
        state.archive.isNotEmpty() -> items(state.archive, key = { "season_${it.season}" }) { summary ->
            ArchiveRow(summary = summary, onClick = { onIntent(HistoryIntent.SeasonClicked(summary.season)) })
            HorizontalDivider()
        }
        state.isArchiveLoading -> item(key = "archive_loading") {
            InlineLoading(stringResource(R.string.history_archive_loading))
        }
        state.archiveError != null -> item(key = "archive_error") {
            InlineError(text = errorText(state.archiveError), onRetry = { onIntent(HistoryIntent.RetryArchive) })
        }
        else -> item(key = "archive_empty") {
            SectionTitle(stringResource(R.string.history_archive_empty))
        }
    }
}

private fun LazyListScope.searchItems(state: HistoryState, onIntent: (HistoryIntent) -> Unit) {
    val results = state.searchResults
    when {
        state.isSearching -> item(key = "search_loading") {
            InlineLoading(stringResource(R.string.history_searching))
        }
        state.searchError != null -> item(key = "search_error") {
            InlineError(
                text = errorText(state.searchError),
                onRetry = { onIntent(HistoryIntent.QueryChanged(state.query)) },
            )
        }
        results.isEmpty -> item(key = "search_empty") {
            SectionTitle(stringResource(R.string.history_nothing_found))
        }
        else -> {
            if (results.drivers.isNotEmpty()) {
                item(key = "drivers_title") { SectionTitle(stringResource(R.string.history_drivers)) }
                items(results.drivers, key = { "driver_${it.id}" }) { driver ->
                    SearchResultRow(
                        title = driver.fullName,
                        subtitle = driver.nationality,
                        onClick = { onIntent(HistoryIntent.DriverClicked(driver.id)) },
                    )
                }
            }
            if (results.constructors.isNotEmpty()) {
                item(key = "constructors_title") { SectionTitle(stringResource(R.string.history_constructors)) }
                items(results.constructors, key = { "constructor_${it.id}" }) { constructor ->
                    SearchResultRow(
                        title = constructor.name,
                        subtitle = constructor.nationality,
                        onClick = { onIntent(HistoryIntent.ConstructorClicked(constructor.id)) },
                    )
                }
            }
        }
    }
}
