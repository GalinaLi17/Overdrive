package ru.itis.overdrive.core.network.api

import retrofit2.http.GET
import retrofit2.http.Query
import ru.itis.overdrive.core.network.dto.OpenF1DriverDto

/** OpenF1 — фото текущих пилотов и цвета команд. */
interface OpenF1Api {

    @GET("drivers")
    suspend fun drivers(@Query("session_key") sessionKey: String = "latest"): List<OpenF1DriverDto>

    companion object {
        const val BASE_URL = "https://api.openf1.org/v1/"
    }
}
