package ru.itis.overdrive.core.data.cache

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.database.dao.CacheDao
import ru.itis.overdrive.core.database.entity.CacheEntryEntity
import java.time.Clock
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration

/**
 * Стратегия «сначала кэш»:
 * 1. Есть свежие данные в Room (моложе [maxAge]) и не просили обновить — отдаём их, сеть не трогаем.
 * 2. Иначе идём в сеть и сохраняем ответ в Room.
 * 3. Сеть не ответила — отдаём старые данные из кэша (офлайн-режим), а если их нет — ошибку.
 */
@Singleton
internal class NetworkCache @Inject constructor(
    private val cacheDao: CacheDao,
    private val json: Json,
    private val clock: Clock,
) {

    suspend fun <T> load(
        key: String,
        maxAge: Duration,
        serializer: KSerializer<T>,
        forceRefresh: Boolean = false,
        fetch: suspend () -> T,
    ): AppResult<T> {
        val cached = cacheDao.get(key)
        val cachedValue = cached?.let { decodeOrNull(it.json, serializer) }
        val isFresh = cached != null && clock.millis() - cached.updatedAt < maxAge.inWholeMilliseconds
        if (cachedValue != null && isFresh && !forceRefresh) return AppResult.Success(cachedValue)

        return when (val result = networkCall(fetch)) {
            is AppResult.Success -> {
                cacheDao.put(CacheEntryEntity(key, json.encodeToString(serializer, result.data), clock.millis()))
                result
            }
            is AppResult.Failure -> if (cachedValue != null) AppResult.Success(cachedValue) else result
        }
    }

    private fun <T> decodeOrNull(text: String, serializer: KSerializer<T>): T? =
        try {
            json.decodeFromString(serializer, text)
        } catch (ignored: SerializationException) {
            null // формат кэша устарел — просто загрузим заново
        }
}
