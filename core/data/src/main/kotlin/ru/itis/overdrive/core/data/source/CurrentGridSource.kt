package ru.itis.overdrive.core.data.source

import kotlinx.serialization.builtins.ListSerializer
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.common.result.map
import ru.itis.overdrive.core.data.cache.NetworkCache
import ru.itis.overdrive.core.domain.model.Driver
import ru.itis.overdrive.core.network.api.OpenF1Api
import ru.itis.overdrive.core.network.dto.OpenF1DriverDto
import javax.inject.Inject
import kotlin.time.Duration.Companion.hours

/** Текущая «сетка» пилотов из OpenF1: фото и цвета команд. */
internal class CurrentGridSource @Inject constructor(
    private val api: OpenF1Api,
    private val cache: NetworkCache,
) {
    suspend fun load(): AppResult<CurrentGrid> =
        cache.load("openf1_drivers", GRID_TTL, ListSerializer(OpenF1DriverDto.serializer())) { api.drivers() }
            .map(::CurrentGrid)

    private companion object {
        val GRID_TTL = 12.hours
    }
}

/**
 * Сопоставление пилотов Jolpica и OpenF1: сначала по трёхбуквенному коду (VER, HAM),
 * если не совпало — по номеру.
 */
internal class CurrentGrid(private val drivers: List<OpenF1DriverDto>) {

    fun find(driver: Driver): OpenF1DriverDto? =
        drivers.firstOrNull { it.nameAcronym != null && it.nameAcronym.equals(driver.code, ignoreCase = true) }
            ?: drivers.firstOrNull { it.driverNumber != null && it.driverNumber.toString() == driver.number }

    fun photoUrl(driver: Driver): String? = find(driver)?.headshotUrl

    fun teamColor(driver: Driver): Long? = find(driver)?.teamColour?.let(::parseColor)

    private fun parseColor(hex: String): Long? =
        hex.removePrefix("#").toLongOrNull(radix = 16)?.let { OPAQUE or it }

    private companion object {
        const val OPAQUE = 0xFF000000L
    }
}
