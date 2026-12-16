package ru.itis.overdrive.core.domain.model

/** Строка личного зачёта. */
data class DriverStanding(
    val position: Int,
    val points: Double,
    val wins: Int,
    val driver: Driver,
    val constructor: Constructor?,
    /** Фото из OpenF1 (есть только у текущих пилотов). */
    val photoUrl: String? = null,
    /** Цвет команды в формате 0xAARRGGBB (есть только у текущих команд). */
    val teamColor: Long? = null,
)

/** Строка Кубка конструкторов. */
data class ConstructorStanding(
    val position: Int,
    val points: Double,
    val wins: Int,
    val constructor: Constructor,
    val teamColor: Long? = null,
)

/** Лидеры текущего сезона для верхнего блока экрана «Сезон». */
data class SeasonLeaders(
    val driverLeader: DriverStanding?,
    /** Отрыв лидера от второго места в очках. */
    val gapToSecond: Double?,
    val constructorLeader: ConstructorStanding?,
)
