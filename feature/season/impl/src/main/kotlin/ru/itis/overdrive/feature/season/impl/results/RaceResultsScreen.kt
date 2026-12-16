package ru.itis.overdrive.feature.season.impl.results

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.itis.overdrive.core.designsystem.components.BackNavigationIcon
import ru.itis.overdrive.core.designsystem.components.ErrorState
import ru.itis.overdrive.core.designsystem.components.ScreenScaffold
import ru.itis.overdrive.core.designsystem.components.ShimmerList
import ru.itis.overdrive.core.designsystem.util.formatPoints
import ru.itis.overdrive.core.domain.model.RaceResult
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
            results != null -> LazyColumn(modifier = contentModifier) {
                item {
                    Text(
                        text = "${results.race.circuitName} · " +
                            formatLocalDateTime(results.race.startsAt.atZone(ZoneId.systemDefault())),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp),
                    )
                }
                items(results.results, key = { it.driver.id }) { result ->
                    ResultRow(result, onClick = { onIntent(RaceResultsIntent.DriverClicked(result.driver.id)) })
                    HorizontalDivider()
                }
            }
            state.error != null -> ErrorState(
                message = errorText(state.error),
                onRetry = { onIntent(RaceResultsIntent.Retry) },
                modifier = contentModifier,
            )
            else -> ShimmerList(modifier = contentModifier)
        }
    }
}

@Composable
private fun ResultRow(result: RaceResult, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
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
            Text(result.driver.fullName, style = MaterialTheme.typography.titleMedium, maxLines = 1)
            Text(
                text = result.constructor.name,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = result.time ?: result.status,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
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
