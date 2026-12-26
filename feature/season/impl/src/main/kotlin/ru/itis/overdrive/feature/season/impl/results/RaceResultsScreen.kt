package ru.itis.overdrive.feature.season.impl.results

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.itis.overdrive.core.designsystem.components.BackNavigationIcon
import ru.itis.overdrive.core.designsystem.components.EmptyState
import ru.itis.overdrive.core.designsystem.components.ErrorState
import ru.itis.overdrive.core.designsystem.components.ScreenScaffold
import ru.itis.overdrive.core.designsystem.components.ShimmerList
import ru.itis.overdrive.core.designsystem.util.formatPoints
import ru.itis.overdrive.core.domain.model.RaceResult
import ru.itis.overdrive.core.domain.model.RaceResults
import ru.itis.overdrive.core.mvi.CollectEffects
import ru.itis.overdrive.feature.season.api.RaceResultsKey
import ru.itis.overdrive.feature.season.impl.R
import ru.itis.overdrive.feature.season.impl.common.errorText
import ru.itis.overdrive.feature.season.impl.season.components.formatLocalDateTime
import java.time.ZoneId

@Composable
internal fun RaceResultsScreen(
    key: RaceResultsKey,
    onBack: () -> Unit,
    onOpenDriver: (String) -> Unit,
) {
    val viewModel = hiltViewModel<RaceResultsViewModel, RaceResultsViewModel.Factory>(
        creationCallback = { factory -> factory.create(key) },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is RaceResultsEffect.OpenDriver -> onOpenDriver(effect.driverId)
        }
    }
    RaceResultsContent(state = state, onIntent = viewModel::onIntent, onBack = onBack)
}

@Composable
internal fun RaceResultsContent(
    state: RaceResultsState,
    onIntent: (RaceResultsIntent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        title = state.results?.race?.name ?: stringResource(R.string.season_results_title),
        navigationIcon = { BackNavigationIcon(onBack) },
        modifier = modifier,
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        val results = state.results
        when {
            results != null && results.results.isEmpty() -> EmptyState(
                title = stringResource(R.string.season_results_empty),
                modifier = contentModifier,
            )
            results != null -> RaceResultsBody(
                results = results,
                onOpenDriver = { onIntent(RaceResultsIntent.DriverClicked(it)) },
                modifier = contentModifier,
            )
            state.error != null -> ErrorState(
                message = errorText(state.error),
                onRetry = { onIntent(RaceResultsIntent.Retry) },
                modifier = contentModifier,
            )
            else -> ShimmerList(modifier = contentModifier)
        }
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
private fun RaceResultsBody(
    results: RaceResults,
    onOpenDriver: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val posture = currentWindowAdaptiveInfoV2().windowPosture
    val hinge = if (posture.isTabletop) {
        posture.hingeList.firstOrNull { !it.isVertical && !it.isFlat }?.bounds
    } else {
        null
    }
    var contentTop by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current

    // координаты сгиба приходят относительно окна, а контент начинается под верхней панелью
    BoxWithConstraints(
        modifier = modifier.onGloballyPositioned { contentTop = it.positionInWindow().y },
    ) {
        val upperHeight = with(density) { ((hinge?.top ?: contentTop) - contentTop).toDp() }
            .coerceIn(0.dp, maxHeight)
        val lowerStart = with(density) { ((hinge?.bottom ?: contentTop) - contentTop).toDp() }
            .coerceIn(upperHeight, maxHeight)
        val split = hinge != null && upperHeight >= 56.dp && maxHeight - lowerStart >= 56.dp

        Column(modifier = Modifier.fillMaxSize()) {
            if (split) {
                TabletopRaceSummary(
                    results = results,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(upperHeight)
                        .verticalScroll(rememberScrollState()),
                )
                Spacer(Modifier.height(lowerStart - upperHeight))
            } else {
                RaceInfo(results)
            }
            // один LazyListState для обоих режимов, чтобы не сбрасывать прокрутку при сгибе
            RaceResultList(
                results = results,
                listState = listState,
                onOpenDriver = onOpenDriver,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun RaceInfo(results: RaceResults) {
    Text(
        text = stringResource(
            R.string.season_race_meta,
            results.race.circuitName,
            formatLocalDateTime(results.race.startsAt.atZone(ZoneId.systemDefault())),
        ),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(16.dp),
    )
}

@Composable
private fun TabletopRaceSummary(results: RaceResults, modifier: Modifier = Modifier) {
    val winner = results.results.firstOrNull { it.position == 1 }
    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.season_tabletop_summary),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(results.race.name, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Text(
            text = stringResource(
                R.string.season_race_meta,
                results.race.circuitName,
                formatLocalDateTime(results.race.startsAt.atZone(ZoneId.systemDefault())),
            ),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        if (winner != null) {
            Text(
                text = stringResource(R.string.season_winner, winner.driver.fullName),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 12.dp),
            )
        }
    }
}

@Composable
private fun RaceResultList(
    results: RaceResults,
    listState: LazyListState,
    onOpenDriver: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier, state = listState) {
        items(results.results, key = { it.driver.id }) { result ->
            ResultRow(result, onClick = { onOpenDriver(result.driver.id) })
            HorizontalDivider()
        }
    }
}

@Composable
private fun ResultRow(result: RaceResult, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                role = Role.Button,
                onClickLabel = stringResource(R.string.season_open_driver),
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            // у сошедших позиции нет, вместо 999 показываю прочерк
            text = if (result.position < UNKNOWN_POSITION) result.position.toString() else "—",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(32.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = result.driver.fullName,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = result.constructor.name,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(modifier = Modifier.widthIn(max = 112.dp), horizontalAlignment = Alignment.End) {
            Text(
                text = result.time ?: result.status,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
            )
            if (result.points > 0) {
                Text(
                    text = stringResource(R.string.season_points_short, formatPoints(result.points)),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

private const val UNKNOWN_POSITION = 999
