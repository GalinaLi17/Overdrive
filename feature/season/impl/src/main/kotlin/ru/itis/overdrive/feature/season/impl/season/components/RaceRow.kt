package ru.itis.overdrive.feature.season.impl.season.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.itis.overdrive.feature.season.impl.R
import ru.itis.overdrive.feature.season.impl.season.RaceItem
import ru.itis.overdrive.feature.season.impl.season.RaceStatus
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun RaceRow(item: RaceItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val race = item.race
    val dateFormatter = remember { DateTimeFormatter.ofPattern("d MMM", Locale.forLanguageTag("ru")) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = item.status == RaceStatus.PAST, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = race.round.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(32.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = race.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${race.circuitName} · ${race.country}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            race.winner?.let { winner ->
                Text(
                    text = stringResource(R.string.season_winner, winner.fullName),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = dateFormatter.format(race.startsAt.atZone(ZoneId.systemDefault())),
                style = MaterialTheme.typography.bodyMedium,
            )
            StatusChip(item.status)
        }
    }
}

@Composable
private fun StatusChip(status: RaceStatus) {
    val (textRes, highlighted) = when (status) {
        RaceStatus.PAST -> R.string.season_status_past to false
        RaceStatus.NEXT -> R.string.season_status_next to true
        RaceStatus.UPCOMING -> R.string.season_status_upcoming to false
    }
    AssistChip(
        onClick = {},
        enabled = false,
        label = { Text(stringResource(textRes), style = MaterialTheme.typography.labelSmall) },
        colors = if (highlighted) {
            AssistChipDefaults.assistChipColors(
                disabledContainerColor = MaterialTheme.colorScheme.primary,
                disabledLabelColor = MaterialTheme.colorScheme.onPrimary,
            )
        } else {
            AssistChipDefaults.assistChipColors()
        },
    )
}
