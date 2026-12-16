package ru.itis.overdrive.core.domain.model

enum class FavoriteType { DRIVER, CONSTRUCTOR }

/** Элемент «Зала славы». Имя и фото сохраняются, чтобы показывать без интернета. */
data class FavoriteItem(
    val type: FavoriteType,
    val id: String,
    val name: String,
    val imageUrl: String?,
)
