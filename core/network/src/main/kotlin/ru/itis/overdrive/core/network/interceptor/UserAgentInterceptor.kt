package ru.itis.overdrive.core.network.interceptor

import okhttp3.Interceptor
import okhttp3.Response

// без user-agent википедия отвечает 403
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
