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

/** Объединяет два результата: успех, только если успешны оба; иначе — первая ошибка. */
inline fun <A, B, R> AppResult<A>.zip(other: AppResult<B>, transform: (A, B) -> R): AppResult<R> = when (this) {
    is AppResult.Failure -> this
    is AppResult.Success -> when (other) {
        is AppResult.Failure -> other
        is AppResult.Success -> AppResult.Success(transform(data, other.data))
    }
}

/** Как map, но преобразование само может вернуть ошибку. */
inline fun <T, R> AppResult<T>.flatMap(transform: (T) -> AppResult<R>): AppResult<R> = when (this) {
    is AppResult.Success -> transform(data)
    is AppResult.Failure -> this
}
