package ru.itis.overdrive.core.designsystem.components

import org.junit.Assert.assertEquals
import org.junit.Test

class InitialsTest {

    @Test
    fun `initials of full name, one word and empty`() {
        assertEquals("AS", initialsOf("Ayrton Senna"))
        assertEquals("MC", initialsOf("McLaren"))
        assertEquals("?", initialsOf("  "))
    }
}
