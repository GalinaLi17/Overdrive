package ru.itis.overdrive.feature.profile.impl

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.itis.overdrive.core.designsystem.components.PersonAvatar
import ru.itis.overdrive.core.designsystem.components.ScreenScaffold
import ru.itis.overdrive.core.designsystem.theme.OverdriveTheme
import ru.itis.overdrive.core.domain.model.ThemeMode

/** Обёртка: берёт ViewModel и передаёт состояние в «глупый» ProfileContent. */
@Composable
internal fun ProfileScreen(viewModel: ProfileViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ProfileContent(
        state = state,
        onIntent = viewModel::onIntent,
        showDebugTools = BuildConfig.DEBUG,
    )
}

/** Сам экран. Ничего не знает о ViewModel — только рисует state и сообщает о действиях. */
@Composable
internal fun ProfileContent(
    state: ProfileState,
    onIntent: (ProfileIntent) -> Unit,
    showDebugTools: Boolean,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(title = stringResource(R.string.profile_title), modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            UserCard(name = state.userName, email = state.userEmail)
            ThemeCard(
                selected = state.themeMode,
                onSelect = { onIntent(ProfileIntent.ChangeTheme(it)) },
            )
            DataSourcesCard()
            Button(
                onClick = { onIntent(ProfileIntent.Logout) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.profile_logout))
            }
            if (showDebugTools) {
                OutlinedButton(
                    onClick = { onIntent(ProfileIntent.TestCrash) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.profile_test_crash))
                }
            }
        }
    }
}

@Composable
private fun UserCard(name: String, email: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PersonAvatar(imageUrl = null, name = name, size = 56.dp)
            Column(modifier = Modifier.padding(start = 16.dp)) {
                Text(text = name, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = email,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ThemeCard(
    selected: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .padding(vertical = 8.dp)
                .selectableGroup(),
        ) {
            Text(
                text = stringResource(R.string.profile_theme_section),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            ThemeMode.entries.forEach { mode ->
                ThemeOption(
                    textRes = mode.labelRes(),
                    selected = mode == selected,
                    onClick = { onSelect(mode) },
                )
            }
        }
    }
}

@Composable
private fun ThemeOption(
    @StringRes textRes: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(
            text = stringResource(textRes),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(start = 12.dp),
        )
    }
}

@Composable
private fun DataSourcesCard() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.profile_sources_section),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(stringResource(R.string.profile_source_jolpica), style = MaterialTheme.typography.bodyMedium)
            Text(stringResource(R.string.profile_source_wikipedia), style = MaterialTheme.typography.bodyMedium)
            Text(stringResource(R.string.profile_source_openf1), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@StringRes
private fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.profile_theme_system
    ThemeMode.LIGHT -> R.string.profile_theme_light
    ThemeMode.DARK -> R.string.profile_theme_dark
}

@Preview(showBackground = true)
@Composable
private fun ProfileContentPreview() {
    OverdriveTheme {
        ProfileContent(
            state = ProfileState(userName = "Галина", userEmail = "galina@mail.ru", themeMode = ThemeMode.DARK),
            onIntent = {},
            showDebugTools = true,
        )
    }
}
