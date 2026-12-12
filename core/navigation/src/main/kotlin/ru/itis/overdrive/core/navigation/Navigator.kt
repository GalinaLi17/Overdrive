package ru.itis.overdrive.core.navigation

import androidx.compose.runtime.mutableStateListOf
import androidx.navigation3.runtime.NavKey
import dagger.hilt.android.scopes.ActivityRetainedScoped
import javax.inject.Inject

/**
 * Хранит стек экранов (back stack) и умеет по нему ходить.
 *
 * @ActivityRetainedScoped — живёт, пока жива Activity, и переживает поворот экрана
 * и сгиб/разгиб складного телефона. Поэтому позиция в навигации не теряется.
 */
@ActivityRetainedScoped
class Navigator @Inject constructor() {

    /** Стек экранов: последний элемент — тот, что сейчас на экране. */
    val backStack = mutableStateListOf<NavKey>()

    /** Ключ текущего экрана или null, если стек пуст. */
    val currentKey: NavKey?
        get() = backStack.lastOrNull()

    /** Открыть новый экран поверх текущего. */
    fun navigate(key: NavKey) {
        backStack.add(key)
    }

    /** Вернуться на предыдущий экран. Первый экран стека не удаляем. */
    fun goBack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    /** Начать навигацию заново с указанного экрана (вход, выход, смена вкладки). */
    fun resetTo(key: NavKey) {
        backStack.clear()
        backStack.add(key)
    }
}
