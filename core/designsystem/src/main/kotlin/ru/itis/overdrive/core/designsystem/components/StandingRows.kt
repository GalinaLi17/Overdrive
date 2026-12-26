package ru.itis.overdrive.core.designsystem.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.itis.overdrive.core.designsystem.R
import ru.itis.overdrive.core.designsystem.theme.NeutralTeamColor
import ru.itis.overdrive.core.designsystem.theme.OverdriveTheme
import ru.itis.overdrive.core.designsystem.util.formatPoints

// строки таблиц специально без доменных моделей, только простые параметры,
// чтобы их можно было использовать и в сезоне, и в истории

@Composable
fun DriverStandingRow(
    position: Int,
    name: String,
    teamName: String?,
    points: Double,
    wins: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    photoUrl: String? = null,
    teamColor: Color = NeutralTeamColor,
) {
    StandingRowLayout(position = position, teamColor = teamColor, onClick = onClick, modifier = modifier) {
        PersonAvatar(imageUrl = photoUrl, name = name, size = 40.dp)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (teamName != null) {
                Text(
                    text = teamName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
        PointsColumn(points = points, wins = wins)
    }
}

@Composable
fun ConstructorStandingRow(
    position: Int,
    name: String,
    points: Double,
    wins: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    teamColor: Color = NeutralTeamColor,
) {
    StandingRowLayout(position = position, teamColor = teamColor, onClick = onClick, modifier = modifier) {
        Text(
            text = name,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        PointsColumn(points = points, wins = wins)
    }
}

@Composable
private fun StandingRowLayout(
    position: Int,
    teamColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                role = Role.Button,
                onClickLabel = stringResource(R.string.designsystem_open_details),
                onClick = onClick,
            )
            .height(IntrinsicSize.Min)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = position.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(32.dp),
        )
        TeamColorStripe(color = teamColor, modifier = Modifier.padding(vertical = 4.dp))
        Spacer(Modifier.width(12.dp))
        content()
    }
}

@Composable
private fun PointsColumn(points: Double, wins: Int) {
    Column(horizontalAlignment = Alignment.End) {
        Text(
            text = formatPoints(points),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = pluralStringResource(R.plurals.designsystem_wins, wins, wins),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun StandingRowsPreview() {
    OverdriveTheme {
        Column {
            DriverStandingRow(1, "Lando Norris", "McLaren", 423.0, 7, onClick = {}, teamColor = Color(0xFFFF8000))
            ConstructorStandingRow(1, "McLaren", 833.5, 14, onClick = {}, teamColor = Color(0xFFFF8000))
        }
    }
}
