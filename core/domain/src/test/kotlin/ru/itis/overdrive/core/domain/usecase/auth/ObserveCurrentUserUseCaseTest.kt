package ru.itis.overdrive.core.domain.usecase.auth

import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import ru.itis.overdrive.core.domain.fake.FakeAuthRepository

class ObserveCurrentUserUseCaseTest {

    @Test
    fun `emits null, then user after login, then null after logout`() = runTest {
        val repository = FakeAuthRepository()
        val observe = ObserveCurrentUserUseCase(repository)

        observe().test {
            assertNull(awaitItem())
            repository.register("Galina", "galina@mail.ru", "123456")
            assertEquals("Galina", awaitItem()?.name)
            repository.logout()
            assertNull(awaitItem())
        }
    }
}
