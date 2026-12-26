package ru.itis.overdrive.feature.details.impl.driver

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import ru.itis.overdrive.core.analytics.AnalyticsTracker
import ru.itis.overdrive.core.analytics.PerformanceTracker
import ru.itis.overdrive.core.common.result.AppError
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.model.CareerStats
import ru.itis.overdrive.core.domain.model.ConstructorDetails
import ru.itis.overdrive.core.domain.model.Driver
import ru.itis.overdrive.core.domain.model.DriverDetails
import ru.itis.overdrive.core.domain.model.FavoriteItem
import ru.itis.overdrive.core.domain.model.FavoriteType
import ru.itis.overdrive.core.domain.model.User
import ru.itis.overdrive.core.domain.repository.AuthRepository
import ru.itis.overdrive.core.domain.repository.DetailsRepository
import ru.itis.overdrive.core.domain.repository.FavoritesRepository
import ru.itis.overdrive.core.domain.usecase.details.GetDriverDetailsUseCase
import ru.itis.overdrive.core.domain.usecase.favorites.IsFavoriteUseCase
import ru.itis.overdrive.core.domain.usecase.favorites.ToggleFavoriteUseCase
import ru.itis.overdrive.feature.details.api.DriverDetailsKey

@OptIn(ExperimentalCoroutinesApi::class)
class DriverDetailsViewModelTest {

    private val senna = DriverDetails(
        driver = Driver(id = "senna", givenName = "Ayrton", familyName = "Senna", nationality = "Brazilian"),
        stats = CareerStats(titles = 3, wins = 41, races = 161, firstSeason = 1984, lastSeason = 1994),
        photoUrl = null,
        bio = "Brazilian racing driver",
    )
    private val details = FakeDetails()
    private val auth = LoggedInAuth()
    private val favorites = InMemoryFavorites()

    private val performance = RecordingPerformance()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun createViewModel() = DriverDetailsViewModel(
        key = DriverDetailsKey("senna"),
        getDriverDetails = GetDriverDetailsUseCase(details),
        toggleFavorite = ToggleFavoriteUseCase(auth, favorites),
        isFavorite = IsFavoriteUseCase(auth, favorites),
        analytics = NoOpAnalytics,
        performance = performance,
    )

    @Test
    fun `loads driver details`() {
        details.result = AppResult.Success(senna)

        val viewModel = createViewModel()

        assertEquals(senna, viewModel.state.value.details)
        assertFalse(viewModel.state.value.isLoading)
        assertEquals(listOf("driver_details_load"), performance.completed)
    }

    @Test
    fun `shows error and recovers on retry`() {
        details.result = AppResult.Failure(AppError.NoInternet)
        val viewModel = createViewModel()
        assertEquals(AppError.NoInternet, viewModel.state.value.error)

        details.result = AppResult.Success(senna)
        viewModel.onIntent(DriverDetailsIntent.Retry)

        assertEquals(null, viewModel.state.value.error)
        assertEquals(senna, viewModel.state.value.details)
        assertEquals(List(2) { "driver_details_load" }, performance.completed)
    }

    @Test
    fun `star toggles favorite and sends message`() = runTest {
        details.result = AppResult.Success(senna)
        val viewModel = createViewModel()

        viewModel.effects.test {
            viewModel.onIntent(DriverDetailsIntent.ToggleFavorite)
            assertEquals(DriverDetailsEffect.FavoriteChanged(added = true), awaitItem())
            assertTrue(viewModel.state.value.isFavorite)

            viewModel.onIntent(DriverDetailsIntent.ToggleFavorite)
            assertEquals(DriverDetailsEffect.FavoriteChanged(added = false), awaitItem())
            assertFalse(viewModel.state.value.isFavorite)
        }
    }

    private class FakeDetails : DetailsRepository {
        var result: AppResult<DriverDetails> = AppResult.Failure(AppError.NotFound)
        override suspend fun getDriverDetails(driverId: String) = result
        override suspend fun getConstructorDetails(constructorId: String): AppResult<ConstructorDetails> =
            AppResult.Failure(AppError.NotFound)
    }

    private class LoggedInAuth : AuthRepository {
        private val user = MutableStateFlow<User?>(User(1, "Галина", "galina@mail.ru"))
        override fun observeCurrentUser(): Flow<User?> = user
        override suspend fun isEmailTaken(email: String) = false
        override suspend fun register(name: String, email: String, password: String) = error("not used")
        override suspend fun login(email: String, password: String): User? = null
        override suspend fun logout() = Unit
    }

    private class InMemoryFavorites : FavoritesRepository {
        private val items = MutableStateFlow<List<FavoriteItem>>(emptyList())
        override fun observeFavorites(userId: Long): Flow<List<FavoriteItem>> = items
        override fun observeIsFavorite(userId: Long, type: FavoriteType, id: String): Flow<Boolean> =
            items.map { list -> list.any { it.type == type && it.id == id } }
        override suspend fun add(userId: Long, item: FavoriteItem) {
            items.value = items.value + item
        }
        override suspend fun remove(userId: Long, type: FavoriteType, id: String) {
            items.value = items.value.filterNot { it.type == type && it.id == id }
        }
    }

    private class RecordingPerformance : PerformanceTracker {
        val completed = mutableListOf<String>()

        override suspend fun trace(name: String, block: suspend () -> Unit) {
            block()
            completed += name
        }
    }

    private object NoOpAnalytics : AnalyticsTracker {
        override fun logScreenView(screenName: String) = Unit
        override fun logEvent(name: String, params: Map<String, String>) = Unit
    }
}
