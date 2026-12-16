package ru.itis.overdrive.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Элемент «Зала славы». Ключ — (пользователь, тип, id): один пилот у пользователя только один раз.
 * При удалении пользователя его избранное удаляется автоматически (CASCADE).
 */
@Entity(
    tableName = "favorites",
    primaryKeys = ["userId", "type", "itemId"],
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("userId")],
)
data class FavoriteEntity(
    val userId: Long,
    /** "DRIVER" или "CONSTRUCTOR". */
    val type: String,
    val itemId: String,
    val name: String,
    val imageUrl: String?,
    val addedAt: Long,
)
