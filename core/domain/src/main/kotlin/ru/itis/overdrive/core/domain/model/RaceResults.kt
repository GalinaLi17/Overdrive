package ru.itis.overdrive.core.domain.model

/** Результат одного пилота в гонке. */
data class RaceResult(
    val position: Int,
    val driver: Driver,
    val constructor: Constructor,
    val points: Double,
    /** Время победителя или отставание ("+5.123s"), либо null. */
    val time: String?,
    /** Статус: "Finished", "+1 Lap", "Engine" и т.п. */
    val status: String,
)

/** Итоги гонки целиком. */
data class RaceResults(
    val race: Race,
    val results: List<RaceResult>,
)
