package ru.itis.overdrive.core.analytics

import com.google.firebase.perf.FirebasePerformance
import javax.inject.Inject

internal class FirebasePerformanceTracker @Inject constructor() : PerformanceTracker {

    override suspend fun trace(name: String, block: suspend () -> Unit) {
        val trace = FirebasePerformance.getInstance().newTrace(name)
        trace.start()
        try {
            block()
        } finally {
            // останавливаю замер даже при ошибке или отмене корутины
            trace.stop()
        }
    }
}
