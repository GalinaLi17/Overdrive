package ru.itis.overdrive.core.network.interceptor

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Добавляет заголовок User-Agent ко всем запросам.
 * Википедия (и её сервер картинок) отклоняет запросы без понятного User-Agent.
 */
internal class UserAgentInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response =
        chain.proceed(
            chain.request().newBuilder()
                .header("User-Agent", USER_AGENT)
                .build(),
        )

    private companion object {
        const val USER_AGENT = "Overdrive/0.1 (Android student project; https://github.com/GalinaLi17/Overdrive)"
    }
}
