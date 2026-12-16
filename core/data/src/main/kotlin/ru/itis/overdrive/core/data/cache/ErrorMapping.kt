package ru.itis.overdrive.core.data.cache

import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.core.common.result.AppResult
import java.io.IOException

private const val HTTP_NOT_FOUND = 404
private const val HTTP_TOO_MANY_REQUESTS = 429

/** Переводит техническое исключение в понятную ошибку приложения. */
internal fun Throwable.toAppError(): AppError = when (this) {
    is IOException -> AppError.NoInternet
    is HttpException -> when (code()) {
        HTTP_NOT_FOUND -> AppError.NotFound
        HTTP_TOO_MANY_REQUESTS -> AppError.RateLimited
        else -> AppError.Unknown("HTTP ${code()}")
    }
    else -> AppError.Unknown(message)
}

/** Выполняет сетевой запрос и превращает типичные исключения в [AppResult.Failure]. */
internal suspend fun <T> networkCall(block: suspend () -> T): AppResult<T> =
    try {
        AppResult.Success(block())
    } catch (e: IOException) {
        AppResult.Failure(e.toAppError())
    } catch (e: HttpException) {
        AppResult.Failure(e.toAppError())
    } catch (e: SerializationException) {
        AppResult.Failure(e.toAppError())
    }
