package ru.itis.overdrive.feature.profile.impl

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import ru.itis.overdrive.core.analytics.AnalyticsTracker
import ru.itis.overdrive.core.domain.model.ThemeMode
import ru.itis.overdrive.core.domain.model.User
import ru.itis.overdrive.core.domain.repository.AuthRepository
import ru.itis.overdrive.core.domain.repository.SettingsRepository
import ru.itis.overdrive.core.domain.usecase.auth.LogoutUseCase
import ru.itis.overdrive.core.domain.usecase.auth.ObserveCurrentUserUseCase
import ru.itis.overdrive.core.domain.usecase.settings.GetThemeModeUseCase
import ru.itis.overdrive.core.domain.usecase.settings.SetThemeModeUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    private val repository = InMemorySettingsRepository()
    private val auth = SingleUserAuthRepository()
    private val analytics = RecordingAnalytics()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() = ProfileViewModel(
        getThemeMode = GetThemeModeUseCase(repository),
        setThemeMode = SetThemeModeUseCase(repository),
        observeCurrentUser = ObserveCurrentUserUseCase(auth),
        logout = LogoutUseCase(auth),
        analytics = analytics,
    )

    @Test
    fun `sends screen view on start`() {
        createViewModel()

        assertEquals(listOf("profile"), analytics.screens)
    }

    @Test
    fun `state shows saved theme`() {
        repository.themeMode.value = ThemeMode.DARK

        val viewModel = createViewModel()

        assertEquals(ThemeMode.DARK, viewModel.state.value.themeMode)
    }

    @Test
    fun `change theme intent saves theme and updates state`() {
        val viewModel = createViewModel()

        viewModel.onIntent(ProfileIntent.ChangeTheme(ThemeMode.LIGHT))

        assertEquals(ThemeMode.LIGHT, repository.themeMode.value)
        assertEquals(ThemeMode.LIGHT, viewModel.state.value.themeMode)
    }

    @Test
    fun `shows current user and logs out`() {
        val viewModel = createViewModel()

        assertEquals("Галина", viewModel.state.value.userName)
        assertEquals("galina@mail.ru", viewModel.state.value.userEmail)

        viewModel.onIntent(ProfileIntent.Logout)

        assertEquals(null, auth.currentUser.value)
        assertEquals("", viewModel.state.value.userName)
    }

    private class SingleUserAuthRepository : AuthRepository {
        val currentUser = MutableStateFlow<User?>(User(1, "Галина", "galina@mail.ru"))
        override fun observeCurrentUser(): Flow<User?> = currentUser
        override suspend fun isEmailTaken(email: String) = false
        override suspend fun register(name: String, email: String, password: String) = error("not used")
        override suspend fun login(email: String, password: String): User? = null
        override suspend fun logout() {
            currentUser.value = null
        }
    }

    private class InMemorySettingsRepository : SettingsRepository {
        val themeMode = MutableStateFlow(ThemeMode.SYSTEM)
        override fun observeThemeMode(): Flow<ThemeMode> = themeMode
        override suspend fun setThemeMode(mode: ThemeMode) {
            themeMode.value = mode
        }
    }

    private class RecordingAnalytics : AnalyticsTracker {
        val screens = mutableListOf<String>()
        override fun logScreenView(screenName: String) {
            screens += screenName
        }
        override fun logEvent(name: String, params: Map<String, String>) = Unit
    }
}
