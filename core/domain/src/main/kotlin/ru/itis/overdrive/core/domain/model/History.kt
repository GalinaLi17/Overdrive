package ru.itis.overdrive.core.domain.model

data class DriverChampion(val season: Int, val driver: Driver)

data class ConstructorChampion(val season: Int, val constructor: Constructor)

data class SeasonSummary(
    val season: Int,
    val driverChampion: Driver?,
    // null для 1950–1957, кубка ещё не было
    val constructorChampion: Constructor?,
)

data class WikiSummary(
    val extract: String,
    val imageUrl: String?,
    val pageUrl: String?,
)

data class Legend(
    val driver: Driver,
    val titleYears: List<Int>,
    val bio: String?,
    val photoUrl: String?,
)

data class SearchResults(
    val drivers: List<Driver>,
    val constructors: List<Constructor>,
) {
    val isEmpty: Boolean get() = drivers.isEmpty() && constructors.isEmpty()

    companion object {
        val EMPTY = SearchResults(emptyList(), emptyList())
    }
}
