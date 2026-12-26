package ru.itis.overdrive.core.navigation

import androidx.compose.runtime.mutableStateListOf
import androidx.navigation3.runtime.NavKey
import dagger.hilt.android.scopes.ActivityRetainedScoped
import javax.inject.Inject

// стек экранов. ActivityRetainedScoped — переживает поворот и сгиб фолда
@ActivityRetainedScoped
class Navigator @Inject constructor() {

    val backStack = mutableStateListOf<NavKey>()

    val currentKey: NavKey?
        get() = backStack.lastOrNull()

    fun navigate(key: NavKey) {
        if (currentKey != key) backStack.add(key)
    }

    // на широком экране список остаётся слева. Новый выбор заменяет старую карточку.
    fun navigateFromRoot(root: NavKey, key: NavKey) {
        if (backStack.firstOrNull() != root || currentKey == key) return
        while (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
        navigate(key)
    }

    // Первый экран не удаляю. Для корневой вкладки можно явно задать экран возврата.
    fun goBack(fallback: NavKey? = null) {
        when {
            backStack.size > 1 -> backStack.removeAt(backStack.lastIndex)
            fallback != null && currentKey != null && currentKey != fallback -> resetTo(fallback)
        }
    }

    fun resetTo(key: NavKey) {
        backStack.clear()
        backStack.add(key)
    }
}
