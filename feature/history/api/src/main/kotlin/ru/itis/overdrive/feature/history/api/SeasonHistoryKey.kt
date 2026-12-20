package ru.itis.overdrive.feature.history.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// итоговые таблицы прошлого сезона, открываются из архива
@Serializable
data class SeasonHistoryKey(val season: Int) : NavKey
