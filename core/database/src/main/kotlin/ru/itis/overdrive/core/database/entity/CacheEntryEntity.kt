package ru.itis.overdrive.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// кэш ответов api: ключ запроса -> json + когда загрузили
@Entity(tableName = "cache")
data class CacheEntryEntity(
    @PrimaryKey val key: String,
    val json: String,
    val updatedAt: Long,
)
