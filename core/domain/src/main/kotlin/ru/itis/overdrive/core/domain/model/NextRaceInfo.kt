package ru.itis.overdrive.core.domain.model

/** Что показывать в блоке «Следующая гонка». */
sealed interface NextRaceInfo {
    /** Впереди есть гонка. [daysLeft] — сколько полных дней до старта (0 = сегодня). */
    data class Upcoming(val race: Race, val daysLeft: Long) : NextRaceInfo

    /** Все этапы сезона прошли. */
    data object SeasonFinished : NextRaceInfo

    /** В календаре нет ни одной гонки. */
    data object NoRaces : NextRaceInfo
}
