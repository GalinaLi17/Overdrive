package ru.itis.overdrive.core.domain.model

/** Статистика карьеры — общая для пилота и команды. */
data class CareerStats(
    val titles: Int,
    val wins: Int,
    val races: Int,
    val firstSeason: Int?,
    val lastSeason: Int?,
)

/** Карточка пилота. */
data class DriverDetails(
    val driver: Driver,
    val stats: CareerStats,
    val photoUrl: String?,
    val bio: String?,
)

/** Карточка команды. */
data class ConstructorDetails(
    val constructor: Constructor,
    val stats: CareerStats,
    val imageUrl: String?,
    val bio: String?,
)
