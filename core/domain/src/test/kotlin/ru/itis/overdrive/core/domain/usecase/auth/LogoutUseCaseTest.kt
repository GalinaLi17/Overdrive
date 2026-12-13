package ru.itis.overdrive.core.domain.usecase.auth

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertNull
import org.junit.Test
import ru.itis.overdrive.core.domain.fake.FakeAuthRepository

class LogoutUseCaseTest {

    @Test
    fun `logout clears current user`() = runTest {
        val repository = FakeAuthRepository()
        repository.register("Galina", "galina@mail.ru", "123456")

        LogoutUseCase(repository)()

        assertNull(repository.currentUser.value)
    }
}
