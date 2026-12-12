package ru.itis.overdrive.feature.favorites.impl

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ru.itis.overdrive.core.designsystem.components.EmptyState
import ru.itis.overdrive.core.designsystem.components.ScreenScaffold

@Composable
internal fun FavoritesScreen() {
    // Создаём ViewModel: в её init уходит событие screen_view.
    hiltViewModel<FavoritesViewModel>()

    ScreenScaffold(title = stringResource(R.string.favorites_title)) { innerPadding ->
        EmptyState(
            title = stringResource(R.string.favorites_title),
            subtitle = stringResource(R.string.favorites_placeholder),
            modifier = Modifier.padding(innerPadding),
        )
    }
}
