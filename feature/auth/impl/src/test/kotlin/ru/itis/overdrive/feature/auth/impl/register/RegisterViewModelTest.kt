package ru.itis.overdrive.feature.auth.impl.register

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import ru.itis.overdrive.core.domain.model.AuthFailure
import ru.itis.overdrive.core.domain.usecase.auth.RegisterUseCase
import ru.itis.overdrive.feature.auth.impl.InMemoryAuthRepository
import ru.itis.overdrive.feature.auth.impl.RecordingAnalytics

@OptIn(ExperimentalCoroutinesApi::class)
class RegisterViewModelTest {

    private val repository = InMemoryAuthRepository()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun createViewModel() = RegisterViewModel(RegisterUseCase(repository), RecordingAnalytics())

    private fun RegisterViewModel.fill(password: String, repeat: String) {
        onIntent(RegisterIntent.NameChanged("Galina"))
        onIntent(RegisterIntent.EmailChanged("galina@mail.ru"))
        onIntent(RegisterIntent.PasswordChanged(password))
        onIntent(RegisterIntent.RepeatPasswordChanged(repeat))
    }

    @Test
    fun `mismatched passwords show error`() = runTest {
        val viewModel = createViewModel()
        viewModel.fill(password = "123456", repeat = "654321")

        viewModel.onIntent(RegisterIntent.Submit)

        assertEquals(AuthFailure.PASSWORDS_DO_NOT_MATCH, viewModel.state.value.error)
    }

    @Test
    fun `valid form registers and logs in`() = runTest {
        val viewModel = createViewModel()
        viewModel.fill(password = "123456", repeat = "123456")

        viewModel.onIntent(RegisterIntent.Submit)

        assertNull(viewModel.state.value.error)
        assertEquals("Galina", repository.currentUser.value?.name)
    }
}
