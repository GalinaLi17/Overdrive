package ru.itis.overdrive.core.data.security

import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {

    @Test
    fun `hash does not contain password and verifies correctly`() = runTest {
        val hasher = PasswordHasher(StandardTestDispatcher(testScheduler))

        val stored = hasher.hash("secret1")

        assertFalse(stored.contains("secret1"))
        assertTrue(hasher.verify("secret1", stored))
        assertFalse(hasher.verify("secret2", stored))
    }

    @Test
    fun `same password gives different hashes because of salt`() = runTest {
        val hasher = PasswordHasher(StandardTestDispatcher(testScheduler))

        assertNotEquals(hasher.hash("secret1"), hasher.hash("secret1"))
    }
}
