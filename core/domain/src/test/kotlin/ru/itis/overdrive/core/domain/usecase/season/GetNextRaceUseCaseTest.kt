package ru.itis.overdrive.core.domain.usecase.season

import org.junit.Assert.assertEquals
import org.junit.Test
import ru.itis.overdrive.core.domain.fake.TestData
import ru.itis.overdrive.core.domain.model.NextRaceInfo
import java.time.Instant
import java.time.ZoneId

class GetNextRaceUseCaseTest {

    private val getNextRace = GetNextRaceUseCase()
    private val moscow = ZoneId.of("Europe/Moscow")
    private val schedule = listOf(
        TestData.race(1, "2026-03-08T04:00:00Z"),
        TestData.race(2, "2026-03-15T07:00:00Z"),
        TestData.race(3, "2026-03-29T05:00:00Z"),
    )

    @Test
    fun `empty schedule means no races`() {
        assertEquals(NextRaceInfo.NoRaces, getNextRace(emptyList(), Instant.parse("2026-03-01T00:00:00Z"), moscow))
    }

    @Test
    fun `returns nearest future race and days left`() {
        val result = getNextRace(schedule, Instant.parse("2026-03-10T12:00:00Z"), moscow)

        assertEquals(NextRaceInfo.Upcoming(race = schedule[1], daysLeft = 5), result)
    }

    @Test
    fun `race later today gives zero days`() {
        val result = getNextRace(schedule, Instant.parse("2026-03-15T03:00:00Z"), moscow)

        assertEquals(0L, (result as NextRaceInfo.Upcoming).daysLeft)
    }

    @Test
    fun `started race is not next anymore`() {
        val result = getNextRace(schedule, Instant.parse("2026-03-15T07:30:00Z"), moscow)

        assertEquals(schedule[2], (result as NextRaceInfo.Upcoming).race)
    }

    @Test
    fun `all races passed means season finished`() {
        val result = getNextRace(schedule, Instant.parse("2026-12-12T00:00:00Z"), moscow)

        assertEquals(NextRaceInfo.SeasonFinished, result)
    }
}
