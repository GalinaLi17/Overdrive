package ru.itis.overdrive

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/** Точка входа приложения. @HiltAndroidApp запускает DI-граф (Hilt). */
@HiltAndroidApp
class OverdriveApplication : Application()
