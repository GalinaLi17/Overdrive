package ru.itis.overdrive.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/*
 * DTO (Data Transfer Object) — точная копия JSON, который присылает Jolpica (формат Ergast).
 * Все числа в этом API приходят строками ("1", "437"), поэтому здесь String.
 * В модели domain их превращает маппер в core:data.
 */

/** Общая «обёртка» любого ответа Jolpica: {"MRData": {...}}. */
@Serializable
data class JolpicaResponse(
    @SerialName("MRData") val mrData: MrDataDto,
)

@Serializable
data class MrDataDto(
    val total: String = "0",
    @SerialName("RaceTable") val raceTable: RaceTableDto? = null,
    @SerialName("StandingsTable") val standingsTable: StandingsTableDto? = null,
    @SerialName("DriverTable") val driverTable: DriverTableDto? = null,
    @SerialName("ConstructorTable") val constructorTable: ConstructorTableDto? = null,
    @SerialName("SeasonTable") val seasonTable: SeasonTableDto? = null,
)

@Serializable
data class RaceTableDto(
    val season: String? = null,
    @SerialName("Races") val races: List<RaceDto> = emptyList(),
)

@Serializable
data class RaceDto(
    val season: String,
    val round: String,
    val raceName: String,
    @SerialName("Circuit") val circuit: CircuitDto,
    val date: String,
    val time: String? = null,
    @SerialName("Results") val results: List<ResultDto> = emptyList(),
)

@Serializable
data class CircuitDto(
    val circuitId: String,
    val circuitName: String,
    @SerialName("Location") val location: LocationDto = LocationDto(),
)

@Serializable
data class LocationDto(
    val locality: String = "",
    val country: String = "",
)

@Serializable
data class ResultDto(
    val position: String? = null,
    val positionText: String? = null,
    val points: String = "0",
    @SerialName("Driver") val driver: DriverDto,
    @SerialName("Constructor") val constructor: ConstructorDto,
    val status: String = "",
    @SerialName("Time") val time: TimeDto? = null,
)

@Serializable
data class TimeDto(
    val time: String? = null,
)

@Serializable
data class StandingsTableDto(
    val season: String? = null,
    @SerialName("StandingsLists") val lists: List<StandingsListDto> = emptyList(),
)

@Serializable
data class StandingsListDto(
    val season: String,
    val round: String? = null,
    @SerialName("DriverStandings") val driverStandings: List<DriverStandingDto> = emptyList(),
    @SerialName("ConstructorStandings") val constructorStandings: List<ConstructorStandingDto> = emptyList(),
)

@Serializable
data class DriverStandingDto(
    val position: String? = null,
    val positionText: String? = null,
    val points: String = "0",
    val wins: String = "0",
    @SerialName("Driver") val driver: DriverDto,
    @SerialName("Constructors") val constructors: List<ConstructorDto> = emptyList(),
)

@Serializable
data class ConstructorStandingDto(
    val position: String? = null,
    val positionText: String? = null,
    val points: String = "0",
    val wins: String = "0",
    @SerialName("Constructor") val constructor: ConstructorDto,
)

@Serializable
data class DriverDto(
    val driverId: String,
    val permanentNumber: String? = null,
    val code: String? = null,
    val url: String? = null,
    val givenName: String,
    val familyName: String,
    val dateOfBirth: String? = null,
    val nationality: String = "",
)

@Serializable
data class ConstructorDto(
    val constructorId: String,
    val url: String? = null,
    val name: String,
    val nationality: String = "",
)

@Serializable
data class DriverTableDto(
    @SerialName("Drivers") val drivers: List<DriverDto> = emptyList(),
)

@Serializable
data class ConstructorTableDto(
    @SerialName("Constructors") val constructors: List<ConstructorDto> = emptyList(),
)

@Serializable
data class SeasonTableDto(
    @SerialName("Seasons") val seasons: List<SeasonDto> = emptyList(),
)

@Serializable
data class SeasonDto(
    val season: String,
)
