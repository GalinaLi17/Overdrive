package ru.itis.overdrive.core.domain.model

data class RaceResult(
    val position: Int,
    val driver: Driver,
    val constructor: Constructor,
    val points: Double,
    val time: String?,
    val status: String,
)

data class RaceResults(
    val race: Race,
    val results: List<RaceResult>,
)
