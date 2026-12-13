package ru.itis.overdrive.core.network.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import ru.itis.overdrive.core.network.api.JolpicaApi
import ru.itis.overdrive.core.network.api.JolpicaStatsApi
import ru.itis.overdrive.core.network.api.OpenF1Api
import ru.itis.overdrive.core.network.api.WikipediaApi
import ru.itis.overdrive.core.network.interceptor.PerformanceInterceptor
import ru.itis.overdrive.core.network.interceptor.RateLimitInterceptor
import ru.itis.overdrive.core.network.interceptor.UserAgentInterceptor
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val TIMEOUT_SECONDS = 20L

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true // в ответах много полей, которые нам не нужны
        explicitNulls = false
        coerceInputValues = true
    }

    /** Один клиент на всё приложение — и для API, и для картинок (Coil). */
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .addInterceptor(UserAgentInterceptor())
        .addInterceptor(RateLimitInterceptor())
        .addInterceptor(PerformanceInterceptor())
        .build()

    @Provides
    @Singleton
    fun provideJolpicaApi(client: OkHttpClient, json: Json): JolpicaApi =
        retrofit(JolpicaApi.BASE_URL, client, json).create(JolpicaApi::class.java)

    @Provides
    @Singleton
    fun provideJolpicaStatsApi(client: OkHttpClient, json: Json): JolpicaStatsApi =
        retrofit(JolpicaApi.BASE_URL, client, json).create(JolpicaStatsApi::class.java)

    @Provides
    @Singleton
    fun provideWikipediaApi(client: OkHttpClient, json: Json): WikipediaApi =
        retrofit(WikipediaApi.BASE_URL, client, json).create(WikipediaApi::class.java)

    @Provides
    @Singleton
    fun provideOpenF1Api(client: OkHttpClient, json: Json): OpenF1Api =
        retrofit(OpenF1Api.BASE_URL, client, json).create(OpenF1Api::class.java)

    private fun retrofit(baseUrl: String, client: OkHttpClient, json: Json): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
}
