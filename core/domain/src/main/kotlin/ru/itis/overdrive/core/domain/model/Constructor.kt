package ru.itis.overdrive.core.domain.model

data class Constructor(
    val id: String,
    val name: String,
    val nationality: String,
    val wikiUrl: String? = null,
)
