package ru.itis.overdrive.core.domain.model

import java.time.Instant

/** Этап чемпионата (Гран-при). */
data class Race(
    val season: Int,
    val round: Int,
    val name: String,
    val circuitName: String,
    val locality: String,
    val country: String,
    /** Время старта гонки (UTC). Если время неизвестно — полночь дня гонки по UTC. */
    val startsAt: Instant,
    /** Победитель — только у прошедших этапов. */
    val winner: Driver? = null,
)
