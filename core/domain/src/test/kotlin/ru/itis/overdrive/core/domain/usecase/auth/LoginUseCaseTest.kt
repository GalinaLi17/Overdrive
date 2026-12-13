package ru.itis.overdrive.core.domain.usecase.auth

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.itis.overdrive.core.domain.fake.FakeAuthRepository
import ru.itis.overdrive.core.domain.model.AuthFailure
import ru.itis.overdrive.core.domain.model.AuthResult

class LoginUseCaseTest {

    private val repository = FakeAuthRepository()
    private val login = LoginUseCase(repository)

    @Test
    fun `invalid email is rejected`() = runTest {
        assertEquals(AuthResult.Failure(AuthFailure.INVALID_EMAIL), login("not-an-email", "123456"))
    }

    @Test
    fun `wrong password is rejected`() = runTest {
        repository.register("Galina", "galina@mail.ru", "secret1")
        repository.logout()

        assertEquals(AuthResult.Failure(AuthFailure.WRONG_CREDENTIALS), login("galina@mail.ru", "wrong"))
    }

    @Test
    fun `correct credentials log in, email case and spaces ignored`() = runTest {
        repository.register("Galina", "galina@mail.ru", "secret1")
        repository.logout()

        val result = login("  Galina@Mail.RU ", "secret1")

        assertTrue(result is AuthResult.Success)
        assertEquals("galina@mail.ru", repository.currentUser.value?.email)
    }
}
