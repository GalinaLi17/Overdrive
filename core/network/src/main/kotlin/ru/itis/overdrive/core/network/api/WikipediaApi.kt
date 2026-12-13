package ru.itis.overdrive.core.network.api

import retrofit2.http.GET
import retrofit2.http.Path
import ru.itis.overdrive.core.network.dto.WikiSummaryDto

/** Wikipedia REST API. Требует заголовок User-Agent (его добавляет UserAgentInterceptor). */
interface WikipediaApi {

    /** [title] — название статьи, например "Ayrton_Senna". */
    @GET("page/summary/{title}")
    suspend fun summary(@Path("title") title: String): WikiSummaryDto

    companion object {
        const val BASE_URL = "https://en.wikipedia.org/api/rest_v1/"
    }
}
