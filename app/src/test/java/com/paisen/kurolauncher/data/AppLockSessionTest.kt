package com.paisen.kurolauncher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLockSessionTest {
    @Test
    fun `authentication success launches exactly once`() {
        val session = AppLockSession()
        var launches = 0
        assertTrue(session.begin { launches++ })
        session.finish(approved = true)
        session.finish(approved = true)
        assertEquals(1, launches)
        assertFalse(session.isBusy)
    }

    @Test
    fun `cancel blocks late success and overlapping requests`() {
        val session = AppLockSession()
        var launches = 0
        assertTrue(session.begin { launches++ })
        session.cancel()
        assertTrue(session.isCancelled)
        assertFalse(session.begin { launches++ })
        session.finish(approved = true)
        assertEquals(0, launches)
        assertTrue(session.begin { launches++ })
        session.finish(approved = true)
        assertEquals(1, launches)
    }

    @Test
    fun `authentication error never executes pending action`() {
        val session = AppLockSession()
        var launches = 0
        assertTrue(session.begin { launches++ })
        session.finish(approved = false)
        assertEquals(0, launches)
        assertFalse(session.isBusy)
    }
}
