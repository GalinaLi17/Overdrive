package ru.itis.overdrive.feature.details.impl.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.itis.overdrive.core.designsystem.components.PersonAvatar
import ru.itis.overdrive.core.domain.model.CareerStats
import ru.itis.overdrive.feature.details.impl.R

// звезда в верхней панели: залитая — уже в зале славы
@Composable
internal fun FavoriteButton(isFavorite: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.Star,
            contentDescription = stringResource(
                if (isFavorite) R.string.details_remove_favorite else R.string.details_add_favorite,
            ),
            tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
internal fun DetailsHeader(
    imageUrl: String?,
    title: String,
    subtitleLines: List<String>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        PersonAvatar(imageUrl = imageUrl, name = title, size = 120.dp)
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
        )
        subtitleLines.forEach { line ->
            Text(
                text = line,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
internal fun StatsCard(stats: CareerStats, modifier: Modifier = Modifier) {
    val first = stats.firstSeason
    val last = stats.lastSeason
    val seasons = when {
        first == null || last == null -> "—"
        first == last -> "$first"
        else -> "$first–$last"
    }
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            StatItem(value = stats.titles.toString(), label = stringResource(R.string.details_stat_titles))
            StatItem(value = stats.wins.toString(), label = stringResource(R.string.details_stat_wins))
            StatItem(value = stats.races.toString(), label = stringResource(R.string.details_stat_races))
            StatItem(value = seasons, label = stringResource(R.string.details_stat_seasons))
        }
    }
}

@Composable
private fun StatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

// биография из википедии + кнопка открыть статью целиком
@Composable
internal fun BioCard(bio: String?, onReadMore: (() -> Unit)?, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.details_history), style = MaterialTheme.typography.titleMedium)
            Text(
                text = bio?.takeIf { it.isNotBlank() } ?: stringResource(R.string.details_no_bio),
                style = MaterialTheme.typography.bodyMedium,
            )
            if (onReadMore != null) {
                OutlinedButton(onClick = onReadMore, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.details_read_wikipedia))
                }
            }
        }
    }
}
