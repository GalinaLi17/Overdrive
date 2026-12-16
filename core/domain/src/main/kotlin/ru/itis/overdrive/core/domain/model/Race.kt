package ru.itis.overdrive.core.domain.model

import java.time.Instant

data class Race(
    val season: Int,
    val round: Int,
    val name: String,
    val circuitName: String,
    val locality: String,
    val country: String,
    // utc, если времени нет — полночь
    val startsAt: Instant,
    // только у прошедших
    val winner: Driver? = null,
)
