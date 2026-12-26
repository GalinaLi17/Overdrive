package ru.itis.overdrive.feature.details.impl.constructor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.itis.overdrive.core.designsystem.components.BackNavigationIcon
import ru.itis.overdrive.core.designsystem.components.ErrorState
import ru.itis.overdrive.core.designsystem.components.LoadingState
import ru.itis.overdrive.core.designsystem.components.ScreenScaffold
import ru.itis.overdrive.core.domain.model.ConstructorDetails
import ru.itis.overdrive.core.mvi.CollectEffects
import ru.itis.overdrive.feature.details.api.ConstructorDetailsKey
import ru.itis.overdrive.feature.details.impl.R
import ru.itis.overdrive.feature.details.impl.common.BioCard
import ru.itis.overdrive.feature.details.impl.common.DetailsHeader
import ru.itis.overdrive.feature.details.impl.common.FavoriteButton
import ru.itis.overdrive.feature.details.impl.common.StatsCard
import ru.itis.overdrive.feature.details.impl.common.errorText

@Composable
internal fun ConstructorDetailsScreen(key: ConstructorDetailsKey, onBack: () -> Unit) {
    val viewModel = hiltViewModel<ConstructorDetailsViewModel, ConstructorDetailsViewModel.Factory>(
        creationCallback = { factory -> factory.create(key) },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current

    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is ConstructorDetailsEffect.OpenUrl -> uriHandler.openUri(effect.url)
            is ConstructorDetailsEffect.FavoriteChanged -> snackbarHostState.showSnackbar(
                context.getString(if (effect.added) R.string.details_added else R.string.details_removed),
            )
        }
    }

    ConstructorDetailsContent(
        state = state,
        onIntent = viewModel::onIntent,
        onBack = onBack,
        snackbarHostState = snackbarHostState,
    )
}

@Composable
internal fun ConstructorDetailsContent(
    state: ConstructorDetailsState,
    onIntent: (ConstructorDetailsIntent) -> Unit,
    onBack: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        title = state.details?.constructor?.name ?: stringResource(R.string.details_constructor_title),
        navigationIcon = { BackNavigationIcon(onBack) },
        actions = {
            if (state.details != null) {
                FavoriteButton(
                    isFavorite = state.isFavorite,
                    onClick = { onIntent(ConstructorDetailsIntent.ToggleFavorite) },
                )
            }
        },
        snackbarHostState = snackbarHostState,
        modifier = modifier,
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        val details = state.details
        when {
            details != null -> ConstructorDetailsBody(
                details = details,
                onReadMore = { onIntent(ConstructorDetailsIntent.OpenWikipedia) },
                modifier = contentModifier,
            )
            state.error != null -> ErrorState(
                message = errorText(state.error),
                onRetry = { onIntent(ConstructorDetailsIntent.Retry) },
                modifier = contentModifier,
            )
            else -> LoadingState(modifier = contentModifier)
        }
    }
}

@Composable
private fun ConstructorDetailsBody(details: ConstructorDetails, onReadMore: () -> Unit, modifier: Modifier = Modifier) {
    val constructor = details.constructor
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            DetailsHeader(
                imageUrl = details.imageUrl,
                title = constructor.name,
                subtitleLines = listOf(constructor.nationality),
                isTeam = true,
            )
            StatsCard(stats = details.stats)
            BioCard(bio = details.bio, onReadMore = constructor.wikiUrl?.let { onReadMore })
        }
    }
}
