package ru.itis.overdrive.core.domain.usecase.season

import ru.itis.overdrive.core.domain.model.NextRaceInfo
import ru.itis.overdrive.core.domain.model.Race
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/**
 * Ищет ближайшую ещё не стартовавшую гонку и считает, сколько дней до неё
 * (по календарным дням в часовом поясе пользователя).
 * Время передаётся снаружи ([now]) — так use case легко проверить тестами.
 */
class GetNextRaceUseCase @Inject constructor() {

    operator fun invoke(
        schedule: List<Race>,
        now: Instant,
        zone: ZoneId,
    ): NextRaceInfo {
        val next = schedule
            .filter { it.startsAt.isAfter(now) }
            .minByOrNull { it.startsAt }

        return when {
            schedule.isEmpty() -> NextRaceInfo.NoRaces
            next == null -> NextRaceInfo.SeasonFinished
            else -> NextRaceInfo.Upcoming(
                race = next,
                daysLeft = ChronoUnit.DAYS.between(
                    now.atZone(zone).toLocalDate(),
                    next.startsAt.atZone(zone).toLocalDate(),
                ),
            )
        }
    }
}
