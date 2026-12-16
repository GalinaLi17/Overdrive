package ru.itis.overdrive

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.crossfade
import dagger.hilt.android.HiltAndroidApp
import okhttp3.OkHttpClient
import javax.inject.Inject

/**
 * Точка входа приложения. @HiltAndroidApp запускает DI-граф (Hilt).
 *
 * Здесь же настраивается Coil 3: картинки грузятся через тот же OkHttpClient,
 * что и API, — с заголовком User-Agent (без него Википедия не отдаёт фото).
 */
@HiltAndroidApp
class OverdriveApplication : Application(), SingletonImageLoader.Factory {

    @Inject
    lateinit var okHttpClient: OkHttpClient

    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components { add(OkHttpNetworkFetcherFactory(callFactory = { okHttpClient })) }
            .crossfade(true)
            .build()
}
