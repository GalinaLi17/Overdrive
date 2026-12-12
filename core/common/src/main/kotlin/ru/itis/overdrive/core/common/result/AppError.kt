package ru.itis.overdrive.core.common.result

/** Типизированные ошибки приложения. Экраны по ним решают, какой текст показать. */
sealed interface AppError {
    /** Нет интернета и нет данных в кэше. */
    data object NoInternet : AppError

    /** API ответило "слишком много запросов" (HTTP 429). */
    data object RateLimited : AppError

    /** Запрошенные данные не найдены. */
    data object NotFound : AppError

    /** Любая другая ошибка. */
    data class Unknown(val message: String? = null) : AppError
}
