package ru.itis.overdrive.feature.favorites.impl

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.itis.overdrive.core.designsystem.components.EmptyState
import ru.itis.overdrive.core.designsystem.components.LoadingState
import ru.itis.overdrive.core.designsystem.components.ScreenScaffold
import ru.itis.overdrive.core.mvi.CollectEffects
import ru.itis.overdrive.feature.favorites.impl.components.FavoriteCard

@Composable
internal fun FavoritesScreen(
    onOpenDriver: (String) -> Unit,
    onOpenConstructor: (String) -> Unit,
    onOpenHistory: () -> Unit,
    viewModel: FavoritesViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is FavoritesEffect.OpenDriver -> onOpenDriver(effect.driverId)
            is FavoritesEffect.OpenConstructor -> onOpenConstructor(effect.constructorId)
            is FavoritesEffect.ShowRemoved -> {
                // удалили случайно — можно вернуть из snackbar
                val result = snackbarHostState.showSnackbar(
                    message = context.getString(R.string.favorites_removed, effect.item.name),
                    actionLabel = context.getString(R.string.favorites_undo),
                    duration = SnackbarDuration.Short,
                )
                if (result == SnackbarResult.ActionPerformed) {
                    viewModel.onIntent(FavoritesIntent.Undo(effect.item))
                }
            }
        }
    }

    FavoritesContent(
        state = state,
        onIntent = viewModel::onIntent,
        onOpenHistory = onOpenHistory,
        snackbarHostState = snackbarHostState,
    )
}

@Composable
internal fun FavoritesContent(
    state: FavoritesState,
    onIntent: (FavoritesIntent) -> Unit,
    onOpenHistory: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        title = stringResource(R.string.favorites_title),
        snackbarHostState = snackbarHostState,
        modifier = modifier,
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when {
            state.isLoading -> LoadingState(modifier = contentModifier)
            state.items.isEmpty() -> EmptyFavorites(onOpenHistory = onOpenHistory, modifier = contentModifier)
            else -> Column(modifier = contentModifier) {
                FilterRow(selected = state.filter, onSelect = { onIntent(FavoritesIntent.SelectFilter(it)) })
                if (state.visibleItems.isEmpty()) {
                    EmptyState(title = stringResource(R.string.favorites_filter_empty))
                } else {
                    FavoritesGrid(state = state, onIntent = onIntent)
                }
            }
        }
    }
}

@Composable
private fun FilterRow(selected: FavoritesFilter, onSelect: (FavoritesFilter) -> Unit) {
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FavoritesFilter.entries.forEach { filter ->
            FilterChip(
                selected = filter == selected,
                onClick = { onSelect(filter) },
                label = { Text(stringResource(filter.titleRes())) },
            )
        }
    }
}

// сетка сама подбирает число колонок под ширину: на телефоне 2, на планшете больше
@Composable
private fun FavoritesGrid(state: FavoritesState, onIntent: (FavoritesIntent) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 150.dp),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(state.visibleItems, key = { "${it.type}_${it.id}" }) { item ->
            FavoriteCard(
                item = item,
                onClick = { onIntent(FavoritesIntent.ItemClicked(item)) },
                onRemove = { onIntent(FavoritesIntent.Remove(item)) },
            )
        }
    }
}

@Composable
private fun EmptyFavorites(onOpenHistory: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        EmptyState(
            title = stringResource(R.string.favorites_empty_title),
            subtitle = stringResource(R.string.favorites_empty_subtitle),
            icon = Icons.Filled.Star,
            modifier = Modifier.weight(1f),
        )
        Button(onClick = onOpenHistory, modifier = Modifier.padding(bottom = 48.dp)) {
            Text(stringResource(R.string.favorites_open_history))
        }
    }
}

private fun FavoritesFilter.titleRes(): Int = when (this) {
    FavoritesFilter.ALL -> R.string.favorites_filter_all
    FavoritesFilter.DRIVERS -> R.string.favorites_filter_drivers
    FavoritesFilter.CONSTRUCTORS -> R.string.favorites_filter_teams
}
