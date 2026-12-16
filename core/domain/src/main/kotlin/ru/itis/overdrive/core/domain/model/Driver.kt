package ru.itis.overdrive.core.domain.model

import java.time.LocalDate

/** Пилот Формулы-1. */
data class Driver(
    val id: String,
    val givenName: String,
    val familyName: String,
    val nationality: String,
    val code: String? = null,
    val number: String? = null,
    val dateOfBirth: LocalDate? = null,
    val wikiUrl: String? = null,
) {
    val fullName: String get() = "$givenName $familyName"
}
