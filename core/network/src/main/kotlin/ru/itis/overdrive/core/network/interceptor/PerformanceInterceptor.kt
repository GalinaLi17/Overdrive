package ru.itis.overdrive.core.network.interceptor

import com.google.firebase.perf.FirebasePerformance
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Замеряет каждый сетевой запрос в Firebase Performance (время, код ответа, размер).
 * Обычно это делает Gradle-плагин Performance, но он плохо совместим с AGP 9,
 * поэтому делаем то же самое вручную.
 */
internal class PerformanceInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val metric = FirebasePerformance.getInstance().newHttpMetric(request.url.toString(), request.method)
        metric.start()
        try {
            val response = chain.proceed(request)
            metric.setHttpResponseCode(response.code)
            response.body.contentLength().takeIf { it >= 0 }?.let(metric::setResponsePayloadSize)
            response.header("Content-Type")?.let(metric::setResponseContentType)
            return response
        } finally {
            metric.stop()
        }
    }
}
