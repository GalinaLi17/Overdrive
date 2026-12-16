package ru.itis.overdrive.core.domain.model

/** Команда (в терминах Формулы-1 — «конструктор»). */
data class Constructor(
    val id: String,
    val name: String,
    val nationality: String,
    val wikiUrl: String? = null,
)
