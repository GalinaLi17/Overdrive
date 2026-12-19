package ru.itis.overdrive.feature.details.impl.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.feature.details.impl.R

@Composable
internal fun errorText(error: AppError): String = stringResource(
    when (error) {
        AppError.NoInternet -> R.string.details_error_no_internet
        AppError.RateLimited -> R.string.details_error_rate_limited
        AppError.NotFound -> R.string.details_error_not_found
        is AppError.Unknown -> R.string.details_error_unknown
    },
)

// в jolpica ссылки на википедию бывают http, открываю всегда по https
internal fun String.toHttps(): String = replaceFirst("http://", "https://")
