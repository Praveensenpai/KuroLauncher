package com.paisen.kurolauncher.helper

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCheckerTest {

    @Test
    fun testIsNewerVersion() {
        assertTrue(UpdateChecker.isNewerVersion("v0.5.0", "0.4.0"))
        assertTrue(UpdateChecker.isNewerVersion("v0.4.1", "0.4.0"))
        assertTrue(UpdateChecker.isNewerVersion("1.0.0", "v0.9.9"))
        assertTrue(UpdateChecker.isNewerVersion("v0.4.1-beta", "0.4.0"))

        assertFalse(UpdateChecker.isNewerVersion("v0.4.0", "0.4.0"))
        assertFalse(UpdateChecker.isNewerVersion("0.4.0", "v0.4.0"))
        assertFalse(UpdateChecker.isNewerVersion("v0.3.9", "0.4.0"))
        assertFalse(UpdateChecker.isNewerVersion("", "0.4.0"))
    }

    @Test
    fun testFormatVersion() {
        assertEquals("v0.4.0", UpdateChecker.formatVersion("0.4.0"))
        assertEquals("v0.4.0", UpdateChecker.formatVersion("v0.4.0"))
    }
}
