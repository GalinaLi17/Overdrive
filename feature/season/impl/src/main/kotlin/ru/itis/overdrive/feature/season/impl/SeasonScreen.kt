package ru.itis.overdrive.feature.season.impl

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ru.itis.overdrive.core.designsystem.components.EmptyState
import ru.itis.overdrive.core.designsystem.components.ScreenScaffold

@Composable
internal fun SeasonScreen() {
    // Создаём ViewModel: в её init уходит событие screen_view.
    hiltViewModel<SeasonViewModel>()

    ScreenScaffold(title = stringResource(R.string.season_title)) { innerPadding ->
        EmptyState(
            title = stringResource(R.string.season_title),
            subtitle = stringResource(R.string.season_placeholder),
            modifier = Modifier.padding(innerPadding),
        )
    }
}
