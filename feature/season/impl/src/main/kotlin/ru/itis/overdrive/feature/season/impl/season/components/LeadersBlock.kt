package ru.itis.overdrive.feature.season.impl.season.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ru.itis.overdrive.core.designsystem.components.PersonAvatar
import ru.itis.overdrive.core.designsystem.util.formatPoints
import ru.itis.overdrive.core.domain.model.ConstructorStanding
import ru.itis.overdrive.core.domain.model.DriverStanding
import ru.itis.overdrive.core.domain.model.NextRaceInfo
import ru.itis.overdrive.feature.season.impl.R
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun LeadersBlock(
    season: Int?,
    driverLeader: DriverStanding?,
    gapToSecond: Double?,
    constructorLeader: ConstructorStanding?,
    nextRace: NextRaceInfo?,
    onDriverClick: (String) -> Unit,
    onConstructorClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        NextRaceCard(nextRace = nextRace, season = season, champion = driverLeader)
        if (driverLeader != null) {
            DriverLeaderCard(
                leader = driverLeader,
                gapToSecond = gapToSecond,
                onClick = { onDriverClick(driverLeader.driver.id) },
            )
        }
        if (constructorLeader != null) {
            ConstructorLeaderCard(
                leader = constructorLeader,
                onClick = { onConstructorClick(constructorLeader.constructor.id) },
            )
        }
    }
}

@Composable
private fun NextRaceCard(nextRace: NextRaceInfo?, season: Int?, champion: DriverStanding?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            when (nextRace) {
                is NextRaceInfo.Upcoming -> {
                    Text(stringResource(R.string.season_next_race), style = MaterialTheme.typography.labelLarge)
                    Text(nextRace.race.name, style = MaterialTheme.typography.headlineSmall)
                    Text(nextRace.race.circuitName, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = formatLocalDateTime(nextRace.race.startsAt.atZone(ZoneId.systemDefault())),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = countdownText(nextRace.daysLeft),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                // в межсезонье вместо следующей гонки показываю чемпиона
                NextRaceInfo.SeasonFinished, NextRaceInfo.NoRaces, null -> {
                    Text(
                        text = if (season != null) {
                            stringResource(R.string.season_finished_year, season)
                        } else {
                            stringResource(R.string.season_finished)
                        },
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    if (champion != null && nextRace == NextRaceInfo.SeasonFinished) {
                        Text(
                            text = stringResource(R.string.season_champion, champion.driver.fullName),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun countdownText(daysLeft: Long): String = when (daysLeft) {
    0L -> stringResource(R.string.season_race_today)
    1L -> stringResource(R.string.season_race_tomorrow)
    else -> pluralStringResource(R.plurals.season_days_left, daysLeft.toInt(), daysLeft.toInt())
}

@Composable
private fun DriverLeaderCard(leader: DriverStanding, gapToSecond: Double?, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            PersonAvatar(imageUrl = leader.photoUrl, name = leader.driver.fullName, size = 64.dp)
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.season_drivers_leader), style = MaterialTheme.typography.labelMedium)
                Text(leader.driver.fullName, style = MaterialTheme.typography.titleLarge)
                leader.constructor?.let {
                    Text(it.name, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatPoints(leader.points),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                if (gapToSecond != null) {
                    Text(
                        text = stringResource(R.string.season_gap, formatPoints(gapToSecond)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun ConstructorLeaderCard(leader: ConstructorStanding, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.season_constructors_leader), style = MaterialTheme.typography.labelMedium)
                Text(leader.constructor.name, style = MaterialTheme.typography.titleLarge)
            }
            Text(
                text = formatPoints(leader.points),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

// дата и время старта в часовом поясе телефона, например «8 марта, 07:00»
@Composable
internal fun formatLocalDateTime(dateTime: ZonedDateTime): String {
    val formatter = remember { DateTimeFormatter.ofPattern("d MMMM, HH:mm", Locale.forLanguageTag("ru")) }
    return formatter.format(dateTime)
}
