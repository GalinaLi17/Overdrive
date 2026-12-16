package ru.itis.overdrive.core.domain.usecase.auth

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.itis.overdrive.core.domain.fake.FakeAuthRepository
import ru.itis.overdrive.core.domain.model.AuthFailure
import ru.itis.overdrive.core.domain.model.AuthResult

class RegisterUseCaseTest {

    private val repository = FakeAuthRepository()
    private val register = RegisterUseCase(repository)

    private suspend fun failureOf(name: String, email: String, password: String, repeat: String = password) =
        (register(name, email, password, repeat) as AuthResult.Failure).reason

    @Test
    fun `empty name is rejected`() = runTest {
        assertEquals(AuthFailure.EMPTY_NAME, failureOf("  ", "a@b.ru", "123456"))
    }

    @Test
    fun `invalid email is rejected`() = runTest {
        assertEquals(AuthFailure.INVALID_EMAIL, failureOf("Galina", "a@b", "123456"))
    }

    @Test
    fun `password shorter than 6 is rejected`() = runTest {
        assertEquals(AuthFailure.SHORT_PASSWORD, failureOf("Galina", "a@b.ru", "12345"))
    }

    @Test
    fun `different passwords are rejected`() = runTest {
        assertEquals(AuthFailure.PASSWORDS_DO_NOT_MATCH, failureOf("Galina", "a@b.ru", "123456", "654321"))
    }

    @Test
    fun `taken email is rejected`() = runTest {
        repository.register("Other", "a@b.ru", "123456")

        assertEquals(AuthFailure.EMAIL_TAKEN, failureOf("Galina", "A@B.ru", "123456"))
    }

    @Test
    fun `valid data creates user and logs in`() = runTest {
        val result = register(" Galina ", "galina@mail.ru", "123456", "123456")

        assertTrue(result is AuthResult.Success)
        assertEquals("Galina", (result as AuthResult.Success).user.name)
        assertEquals(result.user, repository.currentUser.value)
    }
}
