package ru.itis.overdrive.core.domain.model

data class DriverStanding(
    val position: Int,
    val points: Double,
    val wins: Int,
    val driver: Driver,
    val constructor: Constructor?,
    // фото и цвет (0xAARRGGBB) есть только у текущего сезона
    val photoUrl: String? = null,
    val teamColor: Long? = null,
)

data class ConstructorStanding(
    val position: Int,
    val points: Double,
    val wins: Int,
    val constructor: Constructor,
    val teamColor: Long? = null,
)

data class SeasonLeaders(
    val driverLeader: DriverStanding?,
    val gapToSecond: Double?,
    val constructorLeader: ConstructorStanding?,
)
