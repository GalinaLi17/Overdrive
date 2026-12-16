package ru.itis.overdrive.core.data.mapper

import ru.itis.overdrive.core.domain.model.Constructor
import ru.itis.overdrive.core.domain.model.ConstructorStanding
import ru.itis.overdrive.core.domain.model.Driver
import ru.itis.overdrive.core.domain.model.DriverStanding
import ru.itis.overdrive.core.domain.model.Race
import ru.itis.overdrive.core.domain.model.RaceResult
import ru.itis.overdrive.core.network.dto.ConstructorDto
import ru.itis.overdrive.core.network.dto.ConstructorStandingDto
import ru.itis.overdrive.core.network.dto.DriverDto
import ru.itis.overdrive.core.network.dto.DriverStandingDto
import ru.itis.overdrive.core.network.dto.JolpicaResponse
import ru.itis.overdrive.core.network.dto.RaceDto
import ru.itis.overdrive.core.network.dto.ResultDto
import ru.itis.overdrive.core.network.dto.StandingsListDto
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

/** Позиция для строк без места (дисквалификация и т.п.) — чтобы они уходили в конец. */
private const val UNKNOWN_POSITION = 999

internal fun DriverDto.toDomain() = Driver(
    id = driverId,
    givenName = givenName,
    familyName = familyName,
    nationality = nationality,
    code = code,
    number = permanentNumber,
    dateOfBirth = dateOfBirth?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
    wikiUrl = url,
)

internal fun ConstructorDto.toDomain() = Constructor(
    id = constructorId,
    name = name,
    nationality = nationality,
    wikiUrl = url,
)

internal fun RaceDto.toDomain(winner: Driver? = null) = Race(
    season = season.toInt(),
    round = round.toInt(),
    name = raceName,
    circuitName = circuit.circuitName,
    locality = circuit.location.locality,
    country = circuit.location.country,
    startsAt = parseStart(date, time),
    winner = winner,
)

/** Jolpica: date = "2026-03-08", time = "04:00:00Z" (времени может не быть у старых гонок). */
private fun parseStart(date: String, time: String?): Instant {
    val localTime = time?.removeSuffix("Z")?.let { runCatching { LocalTime.parse(it) }.getOrNull() }
        ?: LocalTime.MIDNIGHT
    return LocalDate.parse(date).atTime(localTime).toInstant(ZoneOffset.UTC)
}

internal fun DriverStandingDto.toDomain(photoUrl: String? = null, teamColor: Long? = null) = DriverStanding(
    position = position.toPosition(positionText),
    points = points.toDoubleOrNull() ?: 0.0,
    wins = wins.toIntOrNull() ?: 0,
    driver = driver.toDomain(),
    constructor = constructors.lastOrNull()?.toDomain(),
    photoUrl = photoUrl,
    teamColor = teamColor,
)

internal fun ConstructorStandingDto.toDomain(teamColor: Long? = null) = ConstructorStanding(
    position = position.toPosition(positionText),
    points = points.toDoubleOrNull() ?: 0.0,
    wins = wins.toIntOrNull() ?: 0,
    constructor = constructor.toDomain(),
    teamColor = teamColor,
)

internal fun ResultDto.toDomain() = RaceResult(
    position = position.toPosition(positionText),
    driver = driver.toDomain(),
    constructor = constructor.toDomain(),
    points = points.toDoubleOrNull() ?: 0.0,
    time = time?.time,
    status = status,
)

private fun String?.toPosition(positionText: String?): Int =
    this?.toIntOrNull() ?: positionText?.toIntOrNull() ?: UNKNOWN_POSITION

// --- Удобные «доставалки» из обёртки MRData ---

internal val JolpicaResponse.races: List<RaceDto>
    get() = mrData.raceTable?.races.orEmpty()

internal val JolpicaResponse.firstStandings: StandingsListDto?
    get() = mrData.standingsTable?.lists?.firstOrNull()

internal val JolpicaResponse.drivers: List<DriverDto>
    get() = mrData.driverTable?.drivers.orEmpty()

internal val JolpicaResponse.constructors: List<ConstructorDto>
    get() = mrData.constructorTable?.constructors.orEmpty()

internal val JolpicaResponse.seasonYears: List<Int>
    get() = mrData.seasonTable?.seasons.orEmpty().mapNotNull { it.season.toIntOrNull() }

internal val JolpicaResponse.total: Int
    get() = mrData.total.toIntOrNull() ?: 0
