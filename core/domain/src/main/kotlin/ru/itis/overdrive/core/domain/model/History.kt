package ru.itis.overdrive.core.domain.model

/** Чемпион мира в личном зачёте за конкретный год. */
data class DriverChampion(val season: Int, val driver: Driver)

/** Обладатель Кубка конструкторов за год (разыгрывается с 1958 года). */
data class ConstructorChampion(val season: Int, val constructor: Constructor)

/** Строка архива сезонов. */
data class SeasonSummary(
    val season: Int,
    val driverChampion: Driver?,
    /** null для 1950–1957: Кубка конструкторов ещё не было. */
    val constructorChampion: Constructor?,
)

/** Краткая статья из Википедии. */
data class WikiSummary(
    val extract: String,
    val imageUrl: String?,
    val pageUrl: String?,
)

/** «Легенда дня». */
data class Legend(
    val driver: Driver,
    val titleYears: List<Int>,
    val bio: String?,
    val photoUrl: String?,
)

/** Результаты поиска по пилотам и командам. */
data class SearchResults(
    val drivers: List<Driver>,
    val constructors: List<Constructor>,
) {
    val isEmpty: Boolean get() = drivers.isEmpty() && constructors.isEmpty()

    companion object {
        val EMPTY = SearchResults(emptyList(), emptyList())
    }
}
