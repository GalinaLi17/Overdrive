package ru.itis.overdrive.core.designsystem.util

import kotlin.math.roundToLong

// 437.0 -> "437", 12.5 -> "12.5" (половинки очков бывают в спринтах и старых сезонах)
fun formatPoints(points: Double): String =
    if (points == points.roundToLong().toDouble()) {
        points.roundToLong().toString()
    } else {
        points.toString()
    }
