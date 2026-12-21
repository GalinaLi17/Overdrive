package ru.itis.overdrive.feature.favorites.impl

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
import org.junit.Before
import org.junit.Test
import ru.itis.overdrive.core.analytics.AnalyticsTracker
import ru.itis.overdrive.core.domain.model.FavoriteItem
import ru.itis.overdrive.core.domain.model.FavoriteType
import ru.itis.overdrive.core.domain.model.User
import ru.itis.overdrive.core.domain.repository.AuthRepository
import ru.itis.overdrive.core.domain.repository.FavoritesRepository
import ru.itis.overdrive.core.domain.usecase.favorites.ObserveFavoritesUseCase
import ru.itis.overdrive.core.domain.usecase.favorites.ToggleFavoriteUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesViewModelTest {

    private val senna = FavoriteItem(FavoriteType.DRIVER, "senna", "Ayrton Senna", null)
    private val ferrari = FavoriteItem(FavoriteType.CONSTRUCTOR, "ferrari", "Ferrari", null)
    private val auth = LoggedInAuth()
    private val favorites = InMemoryFavorites(listOf(senna, ferrari))

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun createViewModel() = FavoritesViewModel(
        observeFavorites = ObserveFavoritesUseCase(auth, favorites),
        toggleFavorite = ToggleFavoriteUseCase(auth, favorites),
        analytics = NoOpAnalytics,
    )

    @Test
    fun `shows favorites of current user`() {
        val viewModel = createViewModel()

        assertFalse(viewModel.state.value.isLoading)
        assertEquals(listOf(senna, ferrari), viewModel.state.value.items)
    }

    @Test
    fun `filter keeps only selected type`() {
        val viewModel = createViewModel()

        viewModel.onIntent(FavoritesIntent.SelectFilter(FavoritesFilter.CONSTRUCTORS))

        assertEquals(listOf(ferrari), viewModel.state.value.visibleItems)
    }

    @Test
    fun `remove shows message and undo returns item`() = runTest {
        val viewModel = createViewModel()

        viewModel.effects.test {
            viewModel.onIntent(FavoritesIntent.Remove(senna))
            assertEquals(FavoritesEffect.ShowRemoved(senna), awaitItem())
            assertEquals(listOf(ferrari), viewModel.state.value.items)

            viewModel.onIntent(FavoritesIntent.Undo(senna))
            assertEquals(setOf(senna, ferrari), viewModel.state.value.items.toSet())
        }
    }

    @Test
    fun `click on driver opens driver card`() = runTest {
        val viewModel = createViewModel()

        viewModel.effects.test {
            viewModel.onIntent(FavoritesIntent.ItemClicked(senna))
            assertEquals(FavoritesEffect.OpenDriver("senna"), awaitItem())
        }
    }

    private class LoggedInAuth : AuthRepository {
        private val user = MutableStateFlow<User?>(User(1, "Галина", "galina@mail.ru"))
        override fun observeCurrentUser(): Flow<User?> = user
        override suspend fun isEmailTaken(email: String) = false
        override suspend fun register(name: String, email: String, password: String) = error("not used")
        override suspend fun login(email: String, password: String): User? = null
        override suspend fun logout() = Unit
    }

    private class InMemoryFavorites(initial: List<FavoriteItem>) : FavoritesRepository {
        private val items = MutableStateFlow(initial)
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

    private object NoOpAnalytics : AnalyticsTracker {
        override fun logScreenView(screenName: String) = Unit
        override fun logEvent(name: String, params: Map<String, String>) = Unit
    }
}
