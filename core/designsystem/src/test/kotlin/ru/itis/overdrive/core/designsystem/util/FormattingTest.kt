package ru.itis.overdrive.core.designsystem.util

import org.junit.Assert.assertEquals
import org.junit.Test

class FormattingTest {

    @Test
    fun `whole points without fraction`() {
        assertEquals("437", formatPoints(437.0))
    }

    @Test
    fun `half points keep fraction`() {
        assertEquals("12.5", formatPoints(12.5))
    }
}
