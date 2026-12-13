package ru.itis.overdrive.core.domain.usecase.favorites

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.itis.overdrive.core.common.result.AppResult
import ru.itis.overdrive.core.domain.fake.FakeAuthRepository
import ru.itis.overdrive.core.domain.fake.FakeFavoritesRepository
import ru.itis.overdrive.core.domain.model.FavoriteItem
import ru.itis.overdrive.core.domain.model.FavoriteType

class ToggleFavoriteUseCaseTest {

    private val auth = FakeAuthRepository()
    private val favorites = FakeFavoritesRepository()
    private val toggle = ToggleFavoriteUseCase(auth, favorites)
    private val senna = FavoriteItem(FavoriteType.DRIVER, "senna", "Ayrton Senna", null)

    @Test
    fun `first toggle adds, second removes`() = runTest {
        val user = auth.register("Galina", "galina@mail.ru", "123456")

        assertEquals(AppResult.Success(true), toggle(senna))
        assertEquals(listOf(senna), favorites.observeFavorites(user.id).first())

        assertEquals(AppResult.Success(false), toggle(senna))
        assertTrue(favorites.observeFavorites(user.id).first().isEmpty())
    }

    @Test
    fun `without user returns failure`() = runTest {
        assertTrue(toggle(senna) is AppResult.Failure)
    }
}
