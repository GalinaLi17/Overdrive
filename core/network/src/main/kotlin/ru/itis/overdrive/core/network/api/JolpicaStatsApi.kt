package ru.itis.overdrive.core.network.api

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import ru.itis.overdrive.core.network.dto.JolpicaResponse

/**
 * Jolpica: статистика карьеры пилотов и команд для карточек.
 * Большинство запросов нужны только ради MRData.total, поэтому limit = 1.
 */
interface JolpicaStatsApi {

    // --- Статистика пилота: берём только MRData.total, поэтому limit = 1 ---

    @GET("drivers/{id}.json")
    suspend fun driver(@Path("id") id: String): JolpicaResponse

    @GET("drivers/{id}/races.json")
    suspend fun driverRaces(@Path("id") id: String, @Query("limit") limit: Int = 1): JolpicaResponse

    @GET("drivers/{id}/results/1.json")
    suspend fun driverWins(@Path("id") id: String, @Query("limit") limit: Int = 1): JolpicaResponse

    @GET("drivers/{id}/seasons.json")
    suspend fun driverSeasons(
        @Path("id") id: String,
        @Query("limit") limit: Int = JolpicaApi.MAX_LIMIT,
    ): JolpicaResponse

    // --- Статистика команды ---

    @GET("constructors/{id}.json")
    suspend fun constructor(@Path("id") id: String): JolpicaResponse

    @GET("constructors/{id}/races.json")
    suspend fun constructorRaces(@Path("id") id: String, @Query("limit") limit: Int = 1): JolpicaResponse

    @GET("constructors/{id}/results/1.json")
    suspend fun constructorWins(@Path("id") id: String, @Query("limit") limit: Int = 1): JolpicaResponse

    @GET("constructors/{id}/seasons.json")
    suspend fun constructorSeasons(
        @Path("id") id: String,
        @Query("limit") limit: Int = JolpicaApi.MAX_LIMIT,
    ): JolpicaResponse
}
