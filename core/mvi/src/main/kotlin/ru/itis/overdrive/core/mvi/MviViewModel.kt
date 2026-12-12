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

/**
 * Наша реализация MVI.
 *
 * Поток данных всегда в одну сторону:
 *   UI --(Intent)--> ViewModel --(новый State)--> UI
 *                         \--(Effect)--> UI (один раз)
 *
 * UI ничего не меняет сам: он только показывает [state] и отправляет намерения в [onIntent].
 */
abstract class MviViewModel<S : UiState, I : UiIntent, E : UiEffect>(
    initialState: S,
) : ViewModel() {

    private val mutableState = MutableStateFlow(initialState)

    /** Текущее состояние экрана. UI подписывается на него. */
    val state: StateFlow<S> = mutableState.asStateFlow()

    private val effectChannel = Channel<E>(Channel.BUFFERED)

    /** Одноразовые события. Каждое будет получено ровно один раз. */
    val effects: Flow<E> = effectChannel.receiveAsFlow()

    /** Сюда UI отправляет все действия пользователя. */
    abstract fun onIntent(intent: I)

    /** Текущее значение состояния — удобно читать внутри ViewModel. */
    protected val currentState: S
        get() = mutableState.value

    /** Меняет состояние: берёт старое и возвращает новое (обычно через copy). */
    protected fun setState(reducer: S.() -> S) {
        mutableState.update(reducer)
    }

    /** Отправляет одноразовое событие в UI. */
    protected fun sendEffect(effect: E) {
        viewModelScope.launch { effectChannel.send(effect) }
    }
}
