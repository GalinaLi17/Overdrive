package ru.itis.overdrive.core.analytics

interface AnalyticsTracker {

    fun logScreenView(screenName: String)

    fun logEvent(name: String, params: Map<String, String> = emptyMap())
}
