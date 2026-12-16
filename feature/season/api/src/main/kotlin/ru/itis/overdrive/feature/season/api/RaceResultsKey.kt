package ru.itis.overdrive.feature.season.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// результаты конкретной гонки, открываются из календаря
@Serializable
data class RaceResultsKey(val season: Int, val round: Int) : NavKey
