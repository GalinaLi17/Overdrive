package ru.itis.overdrive.core.network.interceptor

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Бережёт лимиты Jolpica (около 4 запросов в секунду):
 * 1) между запросами к api.jolpi.ca выдерживает паузу;
 * 2) если сервер ответил 429 (слишком много запросов) — ждёт и повторяет.
 *
 * Запросы к другим сайтам (Википедия, OpenF1, картинки) не задерживаются.
 */
internal class RateLimitInterceptor : Interceptor {

    private val lock = Any()
    private var lastRequestAt = 0L

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.url.host != JOLPICA_HOST) return chain.proceed(request)

        var attempt = 0
        var response = proceedThrottled(chain)
        while (response.code == HTTP_TOO_MANY_REQUESTS && attempt < MAX_RETRIES) {
            val waitSeconds = response.header("Retry-After")?.toLongOrNull()?.coerceAtMost(MAX_WAIT_SECONDS)
                ?: DEFAULT_WAIT_SECONDS
            response.close()
            Thread.sleep(waitSeconds * MILLIS_IN_SECOND)
            attempt++
            response = proceedThrottled(chain)
        }
        return response
    }

    private fun proceedThrottled(chain: Interceptor.Chain): Response {
        synchronized(lock) {
            val wait = lastRequestAt + MIN_INTERVAL_MS - System.currentTimeMillis()
            if (wait > 0) Thread.sleep(wait)
            lastRequestAt = System.currentTimeMillis()
        }
        return chain.proceed(chain.request())
    }

    private companion object {
        const val JOLPICA_HOST = "api.jolpi.ca"
        const val HTTP_TOO_MANY_REQUESTS = 429
        const val MIN_INTERVAL_MS = 300L
        const val MAX_RETRIES = 2
        const val DEFAULT_WAIT_SECONDS = 2L
        const val MAX_WAIT_SECONDS = 5L
        const val MILLIS_IN_SECOND = 1000L
    }
}
