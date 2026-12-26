package ru.itis.overdrive.core.analytics

// измеряю длительность загрузки данных, не привязывая viewmodel к Firebase SDK
interface PerformanceTracker {

    suspend fun trace(name: String, block: suspend () -> Unit)
}
