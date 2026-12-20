package ru.itis.overdrive.feature.details.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// карточки открываются из сезона, истории и избранного, поэтому ключи лежат в api

@Serializable
data class DriverDetailsKey(val driverId: String) : NavKey

@Serializable
data class ConstructorDetailsKey(val constructorId: String) : NavKey
