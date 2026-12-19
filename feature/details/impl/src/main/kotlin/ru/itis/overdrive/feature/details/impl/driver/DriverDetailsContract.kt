package ru.itis.overdrive.feature.details.impl.driver

import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.core.domain.model.DriverDetails
import ru.itis.overdrive.core.mvi.UiEffect
import ru.itis.overdrive.core.mvi.UiIntent
import ru.itis.overdrive.core.mvi.UiState

data class DriverDetailsState(
    val isLoading: Boolean = true,
    val error: AppError? = null,
    val details: DriverDetails? = null,
    val isFavorite: Boolean = false,
) : UiState

sealed interface DriverDetailsIntent : UiIntent {
    data object Retry : DriverDetailsIntent
    data object ToggleFavorite : DriverDetailsIntent
    data object OpenWikipedia : DriverDetailsIntent
}

sealed interface DriverDetailsEffect : UiEffect {
    data class OpenUrl(val url: String) : DriverDetailsEffect
    data class FavoriteChanged(val added: Boolean) : DriverDetailsEffect
}
