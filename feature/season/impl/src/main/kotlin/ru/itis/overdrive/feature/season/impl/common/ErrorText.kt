package ru.itis.overdrive.feature.season.impl.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.feature.season.impl.R

@Composable
internal fun errorText(error: AppError): String = stringResource(
    when (error) {
        AppError.NoInternet -> R.string.season_error_no_internet
        AppError.RateLimited -> R.string.season_error_rate_limited
        AppError.NotFound -> R.string.season_error_not_found
        is AppError.Unknown -> R.string.season_error_unknown
    },
)
