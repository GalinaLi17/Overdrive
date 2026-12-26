package ru.itis.overdrive.core.analytics.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ru.itis.overdrive.core.analytics.AnalyticsTracker
import ru.itis.overdrive.core.analytics.FirebaseAnalyticsTracker
import ru.itis.overdrive.core.analytics.FirebasePerformanceTracker
import ru.itis.overdrive.core.analytics.PerformanceTracker
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class AnalyticsModule {

    @Binds
    @Singleton
    abstract fun bindAnalyticsTracker(impl: FirebaseAnalyticsTracker): AnalyticsTracker

    @Binds
    @Singleton
    abstract fun bindPerformanceTracker(impl: FirebasePerformanceTracker): PerformanceTracker
}
