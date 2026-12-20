package ru.itis.overdrive.feature.history.impl.history.components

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.itis.overdrive.core.designsystem.components.PersonAvatar
import ru.itis.overdrive.core.domain.model.Legend
import ru.itis.overdrive.feature.history.impl.R

@Composable
internal fun LegendCard(legend: Legend, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(stringResource(R.string.history_legend_of_day), style = MaterialTheme.typography.labelLarge)
            Row(modifier = Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                PersonAvatar(imageUrl = legend.photoUrl, name = legend.driver.fullName, size = 72.dp)
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(legend.driver.fullName, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = pluralStringResource(
                            R.plurals.history_titles,
                            legend.titleYears.size,
                            legend.titleYears.joinToString(", "),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            legend.bio?.takeIf { it.isNotBlank() }?.let { bio ->
                Text(
                    text = bio,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
        }
    }
}
