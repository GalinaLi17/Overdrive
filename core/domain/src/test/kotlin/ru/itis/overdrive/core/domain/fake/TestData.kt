package ru.itis.overdrive.core.domain.fake

import ru.itis.overdrive.core.domain.model.Constructor
import ru.itis.overdrive.core.domain.model.ConstructorStanding
import ru.itis.overdrive.core.domain.model.Driver
import ru.itis.overdrive.core.domain.model.DriverStanding
import ru.itis.overdrive.core.domain.model.Race
import java.time.Instant

/** Готовые тестовые данные, чтобы не повторять их в каждом тесте. */
object TestData {

    fun driver(id: String, given: String = "Given", family: String = id.replaceFirstChar { it.uppercase() }) = Driver(
        id = id,
        givenName = given,
        familyName = family,
        nationality = "Test",
        wikiUrl = "https://en.wikipedia.org/wiki/$id",
    )

    fun constructor(id: String, name: String = id) = Constructor(id = id, name = name, nationality = "Test")

    fun race(round: Int, startsAt: String, season: Int = 2026) = Race(
        season = season,
        round = round,
        name = "Grand Prix $round",
        circuitName = "Circuit $round",
        locality = "City",
        country = "Country",
        startsAt = Instant.parse(startsAt),
    )

    fun driverStanding(position: Int, points: Double, id: String = "driver$position") = DriverStanding(
        position = position,
        points = points,
        wins = 0,
        driver = driver(id),
        constructor = constructor("team"),
    )

    fun constructorStanding(position: Int, points: Double) = ConstructorStanding(
        position = position,
        points = points,
        wins = 0,
        constructor = constructor("team$position"),
    )
}
