package ru.itis.overdrive.core.domain.usecase.favorites

import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import ru.itis.overdrive.core.domain.fake.FakeAuthRepository
import ru.itis.overdrive.core.domain.fake.FakeFavoritesRepository
import ru.itis.overdrive.core.domain.model.FavoriteItem
import ru.itis.overdrive.core.domain.model.FavoriteType

class ObserveFavoritesUseCaseTest {

    private val auth = FakeAuthRepository()
    private val favorites = FakeFavoritesRepository()
    private val observe = ObserveFavoritesUseCase(auth, favorites)
    private val ferrari = FavoriteItem(FavoriteType.CONSTRUCTOR, "ferrari", "Ferrari", null)

    @Test
    fun `favorites belong to current user only`() = runTest {
        val galina = auth.register("Galina", "galina@mail.ru", "123456")
        favorites.add(galina.id, ferrari)

        observe().test {
            assertEquals(listOf(ferrari), awaitItem())
            auth.register("Other", "other@mail.ru", "123456") // вошёл другой пользователь
            assertEquals(emptyList<FavoriteItem>(), awaitItem())
        }
    }

    @Test
    fun `no user means empty list`() = runTest {
        observe().test {
            assertEquals(emptyList<FavoriteItem>(), awaitItem())
        }
    }
}
