package ru.itis.overdrive.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Пилот из OpenF1: https://api.openf1.org/v1/drivers?session_key=latest */
@Serializable
data class OpenF1DriverDto(
    @SerialName("driver_number") val driverNumber: Int? = null,
    @SerialName("name_acronym") val nameAcronym: String? = null,
    @SerialName("full_name") val fullName: String? = null,
    @SerialName("team_name") val teamName: String? = null,
    @SerialName("team_colour") val teamColour: String? = null,
    @SerialName("headshot_url") val headshotUrl: String? = null,
)
