package ru.itis.overdrive.core.common.result

// вместо исключений между слоями: либо данные, либо ошибка
sealed interface AppResult<out T> {
    data class Success<out T>(val data: T) : AppResult<T>
    data class Failure(val error: AppError) : AppResult<Nothing>
}

inline fun <T, R> AppResult<T>.map(transform: (T) -> R): AppResult<R> = when (this) {
    is AppResult.Success -> AppResult.Success(transform(data))
    is AppResult.Failure -> this
}

fun <T> AppResult<T>.getOrNull(): T? = (this as? AppResult.Success)?.data

inline fun <A, B, R> AppResult<A>.zip(other: AppResult<B>, transform: (A, B) -> R): AppResult<R> = when (this) {
    is AppResult.Failure -> this
    is AppResult.Success -> when (other) {
        is AppResult.Failure -> other
        is AppResult.Success -> AppResult.Success(transform(data, other.data))
    }
}

inline fun <T, R> AppResult<T>.flatMap(transform: (T) -> AppResult<R>): AppResult<R> = when (this) {
    is AppResult.Success -> transform(data)
    is AppResult.Failure -> this
}
