package ru.itis.overdrive.core.domain.usecase.favorites

import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.itis.overdrive.core.domain.fake.FakeAuthRepository
import ru.itis.overdrive.core.domain.fake.FakeFavoritesRepository
import ru.itis.overdrive.core.domain.model.FavoriteItem
import ru.itis.overdrive.core.domain.model.FavoriteType

class IsFavoriteUseCaseTest {

    @Test
    fun `reacts to adding and removing`() = runTest {
        val auth = FakeAuthRepository()
        val favorites = FakeFavoritesRepository()
        val user = auth.register("Galina", "galina@mail.ru", "123456")
        val isFavorite = IsFavoriteUseCase(auth, favorites)

        isFavorite(FavoriteType.DRIVER, "senna").test {
            assertFalse(awaitItem())
            favorites.add(user.id, FavoriteItem(FavoriteType.DRIVER, "senna", "Ayrton Senna", null))
            assertTrue(awaitItem())
            favorites.remove(user.id, FavoriteType.DRIVER, "senna")
            assertFalse(awaitItem())
        }
    }
}
