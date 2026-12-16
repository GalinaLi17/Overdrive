package ru.itis.overdrive.core.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// своя простая реализация MVI:
// UI -> Intent -> ViewModel -> новый State -> UI, Effect — разовые события (переходы и т.п.)
abstract class MviViewModel<S : UiState, I : UiIntent, E : UiEffect>(
    initialState: S,
) : ViewModel() {

    private val mutableState = MutableStateFlow(initialState)

    val state: StateFlow<S> = mutableState.asStateFlow()

    private val effectChannel = Channel<E>(Channel.BUFFERED)

    val effects: Flow<E> = effectChannel.receiveAsFlow()

    abstract fun onIntent(intent: I)

    protected val currentState: S
        get() = mutableState.value

    // state меняется только тут, через copy
    protected fun setState(reducer: S.() -> S) {
        mutableState.update(reducer)
    }

    protected fun sendEffect(effect: E) {
        viewModelScope.launch { effectChannel.send(effect) }
    }
}
