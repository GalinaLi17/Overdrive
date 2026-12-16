package ru.itis.overdrive.feature.season.impl.season

import ru.itis.overdrive.core.domain.usecase.season.GetConstructorStandingsUseCase
import ru.itis.overdrive.core.domain.usecase.season.GetCurrentScheduleUseCase
import ru.itis.overdrive.core.domain.usecase.season.GetDriverStandingsUseCase
import ru.itis.overdrive.core.domain.usecase.season.GetNextRaceUseCase
import ru.itis.overdrive.core.domain.usecase.season.GetSeasonLeadersUseCase
import javax.inject.Inject

// все use case'ы экрана сезона в одном месте, иначе у viewmodel слишком длинный конструктор (detekt)
class SeasonUseCases @Inject constructor(
    val getSchedule: GetCurrentScheduleUseCase,
    val getLeaders: GetSeasonLeadersUseCase,
    val getDriverStandings: GetDriverStandingsUseCase,
    val getConstructorStandings: GetConstructorStandingsUseCase,
    val getNextRace: GetNextRaceUseCase,
)
