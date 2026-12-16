package ru.itis.overdrive.core.network.api

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import ru.itis.overdrive.core.network.dto.JolpicaResponse

// season — год или "current".
// !!! standings работают только с указанным сезоном, без года jolpica отдаёт ошибку
interface JolpicaApi {

    @GET("{season}.json")
    suspend fun schedule(@Path("season") season: String, @Query("limit") limit: Int = MAX_LIMIT): JolpicaResponse

    @GET("{season}/results/1.json")
    suspend fun seasonWinners(@Path("season") season: String, @Query("limit") limit: Int = MAX_LIMIT): JolpicaResponse

    @GET("{season}/driverStandings.json")
    suspend fun driverStandings(@Path("season") season: String, @Query("limit") limit: Int = MAX_LIMIT): JolpicaResponse

    @GET("{season}/constructorStandings.json")
    suspend fun constructorStandings(
        @Path("season") season: String,
        @Query("limit") limit: Int = MAX_LIMIT,
    ): JolpicaResponse

    @GET("{season}/driverStandings/1.json")
    suspend fun driverChampion(@Path("season") season: Int): JolpicaResponse

    @GET("{season}/constructorStandings/1.json")
    suspend fun constructorChampion(@Path("season") season: Int): JolpicaResponse

    @GET("{season}/{round}/results.json")
    suspend fun raceResults(
        @Path("season") season: Int,
        @Path("round") round: Int,
        @Query("limit") limit: Int = MAX_LIMIT,
    ): JolpicaResponse

    @GET("seasons.json")
    suspend fun seasons(@Query("limit") limit: Int = MAX_LIMIT): JolpicaResponse

    @GET("drivers.json")
    suspend fun drivers(@Query("limit") limit: Int = MAX_LIMIT, @Query("offset") offset: Int): JolpicaResponse

    @GET("constructors.json")
    suspend fun constructors(@Query("limit") limit: Int = MAX_LIMIT, @Query("offset") offset: Int): JolpicaResponse

    companion object {
        const val BASE_URL = "https://api.jolpi.ca/ergast/f1/"
        const val CURRENT = "current"

        // больше 100 записей за раз jolpica не отдаёт
        const val MAX_LIMIT = 100
    }
}
