package ru.itis.overdrive.core.common.result

/**
 * Результат операции: либо данные [Success], либо ошибка [Failure].
 * Используется вместо исключений между слоями data -> domain -> presentation.
 */
sealed interface AppResult<out T> {
    data class Success<out T>(val data: T) : AppResult<T>
    data class Failure(val error: AppError) : AppResult<Nothing>
}

/** Преобразует данные внутри успешного результата, ошибку оставляет как есть. */
inline fun <T, R> AppResult<T>.map(transform: (T) -> R): AppResult<R> = when (this) {
    is AppResult.Success -> AppResult.Success(transform(data))
    is AppResult.Failure -> this
}

/** Данные или null, если была ошибка. */
fun <T> AppResult<T>.getOrNull(): T? = (this as? AppResult.Success)?.data
