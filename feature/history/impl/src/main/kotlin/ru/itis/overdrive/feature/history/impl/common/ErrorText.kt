package ru.itis.overdrive.feature.history.impl.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.feature.history.impl.R

@Composable
internal fun errorText(error: AppError): String = stringResource(
    when (error) {
        AppError.NoInternet -> R.string.history_error_no_internet
        AppError.RateLimited -> R.string.history_error_rate_limited
        AppError.NotFound -> R.string.history_error_not_found
        is AppError.Unknown -> R.string.history_error_unknown
    },
)
