package ru.itis.overdrive.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WikiSummaryDto(
    val title: String = "",
    val extract: String = "",
    val thumbnail: WikiImageDto? = null,
    @SerialName("content_urls") val contentUrls: WikiContentUrlsDto? = null,
)

@Serializable
data class WikiImageDto(
    val source: String,
)

@Serializable
data class WikiContentUrlsDto(
    val desktop: WikiPageUrlDto? = null,
)

@Serializable
data class WikiPageUrlDto(
    val page: String,
)
