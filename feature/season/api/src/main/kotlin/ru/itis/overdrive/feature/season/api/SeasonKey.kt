package ru.itis.overdrive.feature.season.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Навигационный ключ вкладки «Сезон». Другие модули открывают экран только через него. */
@Serializable
data object SeasonKey : NavKey
