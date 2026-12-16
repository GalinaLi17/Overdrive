package ru.itis.overdrive.feature.details.impl

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ru.itis.overdrive.core.designsystem.components.BackNavigationIcon
import ru.itis.overdrive.core.designsystem.components.EmptyState
import ru.itis.overdrive.core.designsystem.components.ScreenScaffold

// временная заглушка, нормальные карточки будут на этапе 6
@Composable
internal fun DetailsPlaceholderScreen(title: String, onBack: () -> Unit) {
    ScreenScaffold(
        title = title,
        navigationIcon = { BackNavigationIcon(onBack) },
    ) { innerPadding ->
        EmptyState(
            title = title,
            subtitle = stringResource(R.string.details_placeholder),
            modifier = Modifier.padding(innerPadding),
        )
    }
}
