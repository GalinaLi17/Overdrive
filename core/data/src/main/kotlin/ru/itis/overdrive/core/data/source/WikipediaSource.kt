package ru.itis.overdrive.core.data.source

import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.common.result.map
import ru.itis.overdrive.core.data.cache.NetworkCache
import ru.itis.overdrive.core.domain.model.WikiSummary
import ru.itis.overdrive.core.network.api.WikipediaApi
import ru.itis.overdrive.core.network.dto.WikiSummaryDto
import java.net.URLDecoder
import javax.inject.Inject
import kotlin.time.Duration.Companion.days

/** Краткие статьи Википедии по ссылке из Jolpica (поле url у пилота/команды). */
internal class WikipediaSource @Inject constructor(
    private val api: WikipediaApi,
    private val cache: NetworkCache,
) {

    suspend fun summary(wikiUrl: String): AppResult<WikiSummary> {
        val title = titleFrom(wikiUrl) ?: return AppResult.Failure(AppError.NotFound)
        return cache.load("wiki_$title", WIKI_TTL, WikiSummaryDto.serializer()) { api.summary(title) }
            .map { dto ->
                WikiSummary(
                    extract = dto.extract,
                    imageUrl = dto.thumbnail?.source,
                    pageUrl = dto.contentUrls?.desktop?.page ?: wikiUrl,
                )
            }
    }

    /** "http://en.wikipedia.org/wiki/Kimi_R%C3%A4ikk%C3%B6nen" -> "Kimi_Räikkönen" */
    private fun titleFrom(wikiUrl: String): String? =
        wikiUrl.substringAfter("/wiki/", missingDelimiterValue = "")
            .takeIf { it.isNotBlank() }
            ?.let { URLDecoder.decode(it, Charsets.UTF_8.name()) }

    private companion object {
        val WIKI_TTL = 7.days
    }
}
