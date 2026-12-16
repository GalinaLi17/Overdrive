package ru.itis.overdrive.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

// избранное привязано к пользователю, при его удалении чистится само (cascade)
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
    val type: String,
    val itemId: String,
    val name: String,
    val imageUrl: String?,
    val addedAt: Long,
)
