package ru.itis.overdrive.core.domain.usecase.settings

import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import ru.itis.overdrive.core.domain.fake.FakeSettingsRepository
import ru.itis.overdrive.core.domain.model.ThemeMode

class GetThemeModeUseCaseTest {

    @Test
    fun `emits saved theme mode`() = runTest {
        val repository = FakeSettingsRepository(initial = ThemeMode.DARK)
        val useCase = GetThemeModeUseCase(repository)

        useCase().test {
            assertEquals(ThemeMode.DARK, awaitItem())
        }
    }

    @Test
    fun `emits new value when theme changes`() = runTest {
        val repository = FakeSettingsRepository(initial = ThemeMode.SYSTEM)
        val useCase = GetThemeModeUseCase(repository)

        useCase().test {
            assertEquals(ThemeMode.SYSTEM, awaitItem())
            repository.setThemeMode(ThemeMode.LIGHT)
            assertEquals(ThemeMode.LIGHT, awaitItem())
        }
    }
}
