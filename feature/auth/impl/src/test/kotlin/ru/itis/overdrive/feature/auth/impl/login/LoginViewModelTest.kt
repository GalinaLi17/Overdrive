package ru.itis.overdrive.feature.auth.impl.login

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import ru.itis.overdrive.core.domain.model.AuthFailure
import ru.itis.overdrive.core.domain.usecase.auth.LoginUseCase
import ru.itis.overdrive.feature.auth.impl.InMemoryAuthRepository
import ru.itis.overdrive.feature.auth.impl.RecordingAnalytics

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val repository = InMemoryAuthRepository()
    private val analytics = RecordingAnalytics()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun createViewModel() = LoginViewModel(LoginUseCase(repository), analytics)

    @Test
    fun `sends screen view on start`() {
        createViewModel()

        assertEquals(listOf("login"), analytics.screens)
    }

    @Test
    fun `wrong credentials show error`() = runTest {
        repository.register("Galina", "galina@mail.ru", "123456")
        repository.logout()
        val viewModel = createViewModel()

        viewModel.onIntent(LoginIntent.EmailChanged("galina@mail.ru"))
        viewModel.onIntent(LoginIntent.PasswordChanged("wrong!"))
        viewModel.onIntent(LoginIntent.Submit)

        assertEquals(AuthFailure.WRONG_CREDENTIALS, viewModel.state.value.error)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `typing clears previous error`() = runTest {
        val viewModel = createViewModel()
        viewModel.onIntent(LoginIntent.Submit)

        viewModel.onIntent(LoginIntent.EmailChanged("g"))

        assertNull(viewModel.state.value.error)
    }

    @Test
    fun `correct credentials log in`() = runTest {
        repository.register("Galina", "galina@mail.ru", "123456")
        repository.logout()
        val viewModel = createViewModel()

        viewModel.onIntent(LoginIntent.EmailChanged("galina@mail.ru"))
        viewModel.onIntent(LoginIntent.PasswordChanged("123456"))
        viewModel.onIntent(LoginIntent.Submit)

        assertNull(viewModel.state.value.error)
        assertEquals("galina@mail.ru", repository.currentUser.value?.email)
    }
}
