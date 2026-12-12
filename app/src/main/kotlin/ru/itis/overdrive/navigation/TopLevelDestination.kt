package ru.itis.overdrive.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import ru.itis.overdrive.R
import ru.itis.overdrive.feature.favorites.api.FavoritesKey
import ru.itis.overdrive.feature.history.api.HistoryKey
import ru.itis.overdrive.feature.profile.api.ProfileKey
import ru.itis.overdrive.feature.season.api.SeasonKey

/** Вкладки нижней панели (на широких экранах — боковой). */
enum class TopLevelDestination(
    val key: NavKey,
    val icon: ImageVector,
    @param:StringRes val labelRes: Int,
) {
    SEASON(SeasonKey, Icons.Filled.DateRange, R.string.nav_season),
    HISTORY(HistoryKey, Icons.AutoMirrored.Filled.List, R.string.nav_history),
    HALL_OF_FAME(FavoritesKey, Icons.Filled.Star, R.string.nav_hall_of_fame),
    PROFILE(ProfileKey, Icons.Filled.Person, R.string.nav_profile),
}
