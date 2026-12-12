package ru.itis.overdrive.core.navigation

import androidx.navigation3.runtime.NavKey
import org.junit.Assert.assertEquals
import org.junit.Test

class NavigatorTest {

    private data object First : NavKey
    private data object Second : NavKey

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
    fun `resetTo replaces whole stack`() {
        val navigator = Navigator()
        navigator.resetTo(First)
        navigator.navigate(Second)

        navigator.resetTo(Second)

        assertEquals(listOf(Second), navigator.backStack.toList())
    }
}
