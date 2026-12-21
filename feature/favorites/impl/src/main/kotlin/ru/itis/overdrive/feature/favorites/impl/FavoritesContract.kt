package ru.itis.overdrive.feature.favorites.impl

import ru.itis.overdrive.core.domain.model.FavoriteItem
import ru.itis.overdrive.core.domain.model.FavoriteType
import ru.itis.overdrive.core.mvi.UiEffect
import ru.itis.overdrive.core.mvi.UiIntent
import ru.itis.overdrive.core.mvi.UiState

enum class FavoritesFilter { ALL, DRIVERS, CONSTRUCTORS }

data class FavoritesState(
    val isLoading: Boolean = true,
    val items: List<FavoriteItem> = emptyList(),
    val filter: FavoritesFilter = FavoritesFilter.ALL,
) : UiState {
    val visibleItems: List<FavoriteItem>
        get() = when (filter) {
            FavoritesFilter.ALL -> items
            FavoritesFilter.DRIVERS -> items.filter { it.type == FavoriteType.DRIVER }
            FavoritesFilter.CONSTRUCTORS -> items.filter { it.type == FavoriteType.CONSTRUCTOR }
        }
}

sealed interface FavoritesIntent : UiIntent {
    data class SelectFilter(val filter: FavoritesFilter) : FavoritesIntent
    data class ItemClicked(val item: FavoriteItem) : FavoritesIntent
    data class Remove(val item: FavoriteItem) : FavoritesIntent
    data class Undo(val item: FavoriteItem) : FavoritesIntent
}

sealed interface FavoritesEffect : UiEffect {
    data class OpenDriver(val driverId: String) : FavoritesEffect
    data class OpenConstructor(val constructorId: String) : FavoritesEffect
    data class ShowRemoved(val item: FavoriteItem) : FavoritesEffect
}
