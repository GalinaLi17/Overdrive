package ru.itis.overdrive.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Кэш ответов API: ключ запроса -> JSON ответа + время загрузки.
 * Так все данные Jolpica/Wikipedia/OpenF1 доступны без интернета и не тратят лимиты API.
 */
@Entity(tableName = "cache")
data class CacheEntryEntity(
    @PrimaryKey val key: String,
    val json: String,
    val updatedAt: Long,
)
