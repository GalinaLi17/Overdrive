package ru.itis.overdrive.core.navigation

import androidx.navigation3.runtime.NavKey
import org.junit.Assert.assertEquals
import org.junit.Test

class NavigatorTest {

    private data object First : NavKey
    private data object Second : NavKey
    private data object Third : NavKey
    private data object Fourth : NavKey

    @Test
    fun `navigate adds screen on top`() {
        val navigator = Navigator()
        navigator.resetTo(First)

        navigator.navigate(Second)

        assertEquals(listOf(First, Second), navigator.backStack.toList())
        assertEquals(Second, navigator.currentKey)
    }

    @Test
    fun `goBack never removes the last screen`() {
        val navigator = Navigator()
        navigator.resetTo(First)

        navigator.goBack()

        assertEquals(listOf(First), navigator.backStack.toList())
    }

    @Test
    fun `back from another root returns to fallback`() {
        val navigator = Navigator()
        navigator.resetTo(Second)

        navigator.goBack(fallback = First)

        assertEquals(listOf(First), navigator.backStack.toList())
    }

    @Test
    fun `back closes nested screen before returning to fallback`() {
        val navigator = Navigator()
        navigator.resetTo(Second)
        navigator.navigate(Third)

        navigator.goBack(fallback = First)

        assertEquals(listOf(Second), navigator.backStack.toList())
        navigator.goBack(fallback = First)
        assertEquals(listOf(First), navigator.backStack.toList())
    }

    @Test
    fun `back on fallback does not duplicate root`() {
        val navigator = Navigator()
        navigator.resetTo(First)

        navigator.goBack(fallback = First)

        assertEquals(listOf(First), navigator.backStack.toList())
    }

    @Test
    fun `resetTo replaces whole stack`() {
        val navigator = Navigator()
        navigator.resetTo(First)
        navigator.navigate(Second)

        navigator.resetTo(Second)

        assertEquals(listOf(Second), navigator.backStack.toList())
    }

    @Test
    fun `new list selection replaces old detail and nested screen`() {
        val navigator = Navigator()
        navigator.resetTo(First)
        navigator.navigateFromRoot(First, Second)
        navigator.navigate(Third)

        navigator.navigateFromRoot(First, Fourth)

        assertEquals(listOf(First, Fourth), navigator.backStack.toList())
        navigator.goBack()
        assertEquals(First, navigator.currentKey)
    }

    @Test
    fun `same detail selection does not duplicate key`() {
        val navigator = Navigator()
        navigator.resetTo(First)
        navigator.navigateFromRoot(First, Second)
        navigator.navigateFromRoot(First, Second)
        navigator.navigate(Second)

        assertEquals(listOf(First, Second), navigator.backStack.toList())
    }

    @Test
    fun `late event from another tab does not change current stack`() {
        val navigator = Navigator()
        navigator.resetTo(Third)

        navigator.navigateFromRoot(First, Second)

        assertEquals(listOf(Third), navigator.backStack.toList())
    }
}
