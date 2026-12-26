package ru.itis.overdrive.feature.season.impl

import ru.itis.overdrive.core.analytics.AnalyticsTracker
import ru.itis.overdrive.core.analytics.PerformanceTracker
import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.model.Constructor
import ru.itis.overdrive.core.domain.model.ConstructorStanding
import ru.itis.overdrive.core.domain.model.Driver
import ru.itis.overdrive.core.domain.model.DriverStanding
import ru.itis.overdrive.core.domain.model.Race
import ru.itis.overdrive.core.domain.model.RaceResult
import ru.itis.overdrive.core.domain.model.RaceResults
import ru.itis.overdrive.core.domain.repository.SeasonRepository
import java.time.Instant

internal class RecordingAnalytics : AnalyticsTracker {
    val screens = mutableListOf<String>()

    override fun logScreenView(screenName: String) {
        screens += screenName
    }

    override fun logEvent(name: String, params: Map<String, String>) = Unit
}

internal class RecordingPerformance : PerformanceTracker {
    val completed = mutableListOf<String>()

    override suspend fun trace(name: String, block: suspend () -> Unit) {
        block()
        completed += name
    }
}

internal class FakeSeasonRepository : SeasonRepository {
    var schedule: AppResult<List<Race>> = AppResult.Success(emptyList())
    var drivers: AppResult<List<DriverStanding>> = AppResult.Success(emptyList())
    var constructors: AppResult<List<ConstructorStanding>> = AppResult.Success(emptyList())
    var results: AppResult<RaceResults> = AppResult.Failure(AppError.NotFound)
    var lastScheduleForceRefresh = false
    var requestedRace: Pair<Int, Int>? = null

    override suspend fun getSchedule(season: Int?, forceRefresh: Boolean): AppResult<List<Race>> {
        lastScheduleForceRefresh = forceRefresh
        return schedule
    }

    override suspend fun getDriverStandings(season: Int?, forceRefresh: Boolean) = drivers

    override suspend fun getConstructorStandings(season: Int?, forceRefresh: Boolean) = constructors

    override suspend fun getRaceResults(season: Int, round: Int): AppResult<RaceResults> {
        requestedRace = season to round
        return results
    }
}

internal object SeasonTestData {
    val pastRace = race(1, "2026-03-08T12:00:00Z")
    val nextRace = race(2, "2026-03-22T12:00:00Z")
    val driver = Driver(id = "driver", givenName = "Test", familyName = "Driver", nationality = "Test")
    val team = Constructor(id = "team", name = "Team", nationality = "Test")
    val result = RaceResult(
        position = 1,
        driver = driver,
        constructor = team,
        points = 25.0,
        time = null,
        status = "OK",
    )
    val otherResult = result.copy(position = 2, driver = driver.copy(id = "second"), points = 18.0)

    private fun race(round: Int, startsAt: String) = Race(
        season = 2026,
        round = round,
        name = "GP $round",
        circuitName = "Circuit",
        locality = "City",
        country = "Country",
        startsAt = Instant.parse(startsAt),
    )
}
