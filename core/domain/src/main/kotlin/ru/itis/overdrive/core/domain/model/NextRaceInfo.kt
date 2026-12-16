package ru.itis.overdrive.core.domain.model

sealed interface NextRaceInfo {
    // daysLeft = 0 — гонка сегодня
    data class Upcoming(val race: Race, val daysLeft: Long) : NextRaceInfo

    data object SeasonFinished : NextRaceInfo

    data object NoRaces : NextRaceInfo
}
