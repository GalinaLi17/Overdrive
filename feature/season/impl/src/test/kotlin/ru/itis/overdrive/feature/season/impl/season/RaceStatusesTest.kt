package ru.itis.overdrive.feature.season.impl.season

import org.junit.Assert.assertEquals
import org.junit.Test
import ru.itis.overdrive.core.domain.model.NextRaceInfo
import ru.itis.overdrive.core.domain.model.Race
import java.time.Instant

class RaceStatusesTest {

    private fun race(round: Int) = Race(
        season = 2026,
        round = round,
        name = "GP $round",
        circuitName = "Circuit",
        locality = "City",
        country = "Country",
        startsAt = Instant.parse("2026-03-08T04:00:00Z").plusSeconds(round * 604_800L),
    )

    private val races = listOf(race(3), race(1), race(2))

    @Test
    fun `races before next are past, after are upcoming`() {
        val items = buildRaceItems(races, NextRaceInfo.Upcoming(race(2), daysLeft = 3))

        assertEquals(listOf(1, 2, 3), items.map { it.race.round })
        assertEquals(listOf(RaceStatus.PAST, RaceStatus.NEXT, RaceStatus.UPCOMING), items.map { it.status })
    }

    @Test
    fun `finished season makes every race past`() {
        val items = buildRaceItems(races, NextRaceInfo.SeasonFinished)

        assertEquals(List(3) { RaceStatus.PAST }, items.map { it.status })
    }
}
