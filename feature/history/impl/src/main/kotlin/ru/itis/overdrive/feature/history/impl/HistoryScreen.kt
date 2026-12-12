package ru.itis.overdrive.feature.history.impl

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ru.itis.overdrive.core.designsystem.components.EmptyState
import ru.itis.overdrive.core.designsystem.components.ScreenScaffold

@Composable
internal fun HistoryScreen() {
    // Создаём ViewModel: в её init уходит событие screen_view.
    hiltViewModel<HistoryViewModel>()

    ScreenScaffold(title = stringResource(R.string.history_title)) { innerPadding ->
        EmptyState(
            title = stringResource(R.string.history_title),
            subtitle = stringResource(R.string.history_placeholder),
            modifier = Modifier.padding(innerPadding),
        )
    }
}
