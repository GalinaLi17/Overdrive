package ru.itis.overdrive.core.data.di

import javax.inject.Qualifier

/** Поток для тяжёлых вычислений (хэширование паролей). */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DefaultDispatcher
