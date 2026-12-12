package ru.itis.overdrive.core.domain.usecase.settings

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import ru.itis.overdrive.core.domain.fake.FakeSettingsRepository
import ru.itis.overdrive.core.domain.model.ThemeMode

class SetThemeModeUseCaseTest {

    @Test
    fun `saves selected theme mode`() = runTest {
        val repository = FakeSettingsRepository(initial = ThemeMode.SYSTEM)
        val useCase = SetThemeModeUseCase(repository)

        useCase(ThemeMode.DARK)

        assertEquals(ThemeMode.DARK, repository.observeThemeMode().first())
        assertEquals(1, repository.setCallsCount)
    }
}
