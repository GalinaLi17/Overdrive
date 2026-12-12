package ru.itis.overdrive.core.mvi

import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MviViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private data class CounterState(val count: Int = 0) : UiState

    private sealed interface CounterIntent : UiIntent {
        data object Increment : CounterIntent
        data object Finish : CounterIntent
    }

    private sealed interface CounterEffect : UiEffect {
        data object Finished : CounterEffect
    }

    private class CounterViewModel : MviViewModel<CounterState, CounterIntent, CounterEffect>(CounterState()) {
        override fun onIntent(intent: CounterIntent) {
            when (intent) {
                CounterIntent.Increment -> setState { copy(count = count + 1) }
                CounterIntent.Finish -> sendEffect(CounterEffect.Finished)
            }
        }
    }

    @Test
    fun `intent changes state`() {
        val viewModel = CounterViewModel()

        viewModel.onIntent(CounterIntent.Increment)
        viewModel.onIntent(CounterIntent.Increment)

        assertEquals(2, viewModel.state.value.count)
    }

    @Test
    fun `effect is delivered once`() = runTest {
        val viewModel = CounterViewModel()

        viewModel.effects.test {
            viewModel.onIntent(CounterIntent.Finish)
            assertEquals(CounterEffect.Finished, awaitItem())
            expectNoEvents()
        }
    }
}
