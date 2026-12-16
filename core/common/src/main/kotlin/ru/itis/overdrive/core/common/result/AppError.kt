package ru.itis.overdrive.core.common.result

// по типу ошибки экран решает, какой текст показать
sealed interface AppError {
    data object NoInternet : AppError

    data object RateLimited : AppError

    data object NotFound : AppError

    data class Unknown(val message: String? = null) : AppError
}
