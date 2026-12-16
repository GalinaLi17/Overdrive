package ru.itis.overdrive.feature.season.impl.season

import ru.itis.overdrive.core.domain.model.NextRaceInfo
import ru.itis.overdrive.core.domain.model.Race

// статус каждого этапа считаю от следующей гонки: всё до неё прошло, всё после — впереди
internal fun buildRaceItems(races: List<Race>, nextRace: NextRaceInfo): List<RaceItem> {
    val nextRound = (nextRace as? NextRaceInfo.Upcoming)?.race?.round
    return races.sortedBy { it.round }.map { race ->
        val status = when {
            nextRound == null -> RaceStatus.PAST
            race.round < nextRound -> RaceStatus.PAST
            race.round == nextRound -> RaceStatus.NEXT
            else -> RaceStatus.UPCOMING
        }
        RaceItem(race, status)
    }
}
