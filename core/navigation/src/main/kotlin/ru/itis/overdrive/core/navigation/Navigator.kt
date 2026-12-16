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
        backStack.add(key)
    }

    // самый первый экран не удаляю
    fun goBack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    fun resetTo(key: NavKey) {
        backStack.clear()
        backStack.add(key)
    }
}
