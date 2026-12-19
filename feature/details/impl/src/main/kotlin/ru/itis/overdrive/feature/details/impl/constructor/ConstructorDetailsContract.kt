package ru.itis.overdrive.feature.details.impl.constructor

import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.core.domain.model.ConstructorDetails
import ru.itis.overdrive.core.mvi.UiEffect
import ru.itis.overdrive.core.mvi.UiIntent
import ru.itis.overdrive.core.mvi.UiState

data class ConstructorDetailsState(
    val isLoading: Boolean = true,
    val error: AppError? = null,
    val details: ConstructorDetails? = null,
    val isFavorite: Boolean = false,
) : UiState

sealed interface ConstructorDetailsIntent : UiIntent {
    data object Retry : ConstructorDetailsIntent
    data object ToggleFavorite : ConstructorDetailsIntent
    data object OpenWikipedia : ConstructorDetailsIntent
}

sealed interface ConstructorDetailsEffect : UiEffect {
    data class OpenUrl(val url: String) : ConstructorDetailsEffect
    data class FavoriteChanged(val added: Boolean) : ConstructorDetailsEffect
}
