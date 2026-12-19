package ru.itis.overdrive.feature.details.impl.driver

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
import ru.itis.overdrive.core.domain.model.DriverDetails
import ru.itis.overdrive.core.mvi.CollectEffects
import ru.itis.overdrive.feature.details.api.DriverDetailsKey
import ru.itis.overdrive.feature.details.impl.R
import ru.itis.overdrive.feature.details.impl.common.BioCard
import ru.itis.overdrive.feature.details.impl.common.DetailsHeader
import ru.itis.overdrive.feature.details.impl.common.FavoriteButton
import ru.itis.overdrive.feature.details.impl.common.StatsCard
import ru.itis.overdrive.feature.details.impl.common.errorText
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun DriverDetailsScreen(key: DriverDetailsKey, onBack: () -> Unit) {
    val viewModel = hiltViewModel<DriverDetailsViewModel, DriverDetailsViewModel.Factory>(
        creationCallback = { factory -> factory.create(key) },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current

    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is DriverDetailsEffect.OpenUrl -> uriHandler.openUri(effect.url)
            is DriverDetailsEffect.FavoriteChanged -> snackbarHostState.showSnackbar(
                context.getString(if (effect.added) R.string.details_added else R.string.details_removed),
            )
        }
    }

    DriverDetailsContent(
        state = state,
        onIntent = viewModel::onIntent,
        onBack = onBack,
        snackbarHostState = snackbarHostState,
    )
}

@Composable
internal fun DriverDetailsContent(
    state: DriverDetailsState,
    onIntent: (DriverDetailsIntent) -> Unit,
    onBack: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        title = state.details?.driver?.fullName ?: stringResource(R.string.details_driver_title),
        navigationIcon = { BackNavigationIcon(onBack) },
        actions = {
            if (state.details != null) {
                FavoriteButton(
                    isFavorite = state.isFavorite,
                    onClick = { onIntent(DriverDetailsIntent.ToggleFavorite) },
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
            details != null -> DriverDetailsBody(
                details = details,
                onReadMore = { onIntent(DriverDetailsIntent.OpenWikipedia) },
                modifier = contentModifier,
            )
            state.error != null -> ErrorState(
                message = errorText(state.error),
                onRetry = { onIntent(DriverDetailsIntent.Retry) },
                modifier = contentModifier,
            )
            else -> LoadingState(modifier = contentModifier)
        }
    }
}

@Composable
private fun DriverDetailsBody(details: DriverDetails, onReadMore: () -> Unit, modifier: Modifier = Modifier) {
    val driver = details.driver
    val birthFormatter = remember { DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("ru")) }
    val subtitle = buildList {
        add(driver.nationality)
        driver.dateOfBirth?.let { add(stringResource(R.string.details_born, birthFormatter.format(it))) }
        val number = listOfNotNull(driver.number?.let { "#$it" }, driver.code).joinToString(" · ")
        if (number.isNotEmpty()) add(number)
    }
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // на широком экране контент не растягиваю во всю ширину
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            DetailsHeader(imageUrl = details.photoUrl, title = driver.fullName, subtitleLines = subtitle)
            StatsCard(stats = details.stats)
            BioCard(bio = details.bio, onReadMore = driver.wikiUrl?.let { onReadMore })
        }
    }
}
