package ru.itis.overdrive.core.analytics

/**
 * Обёртка над аналитикой. ViewModel зависят от этого интерфейса,
 * а не от Firebase напрямую, поэтому в юнит-тестах его легко подменить.
 */
interface AnalyticsTracker {

    /** Событие "открыт экран". Вызываем в init каждой ViewModel. */
    fun logScreenView(screenName: String)

    /** Произвольное событие с параметрами. */
    fun logEvent(name: String, params: Map<String, String> = emptyMap())
}
