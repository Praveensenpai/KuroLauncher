package com.paisen.kurolauncher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLockPolicyTest {
    @Test
    fun `apps are unlocked by default`() {
        assertFalse(AppLockPolicy.isLocked(emptySet(), "org.example.app", "UserHandle{0}"))
    }

    @Test
    fun `locking an app is independent of other apps and profiles`() {
        val locked = AppLockPolicy.setLocked(emptySet(), "org.example.app", "UserHandle{0}", true)
        assertTrue(AppLockPolicy.isLocked(locked, "org.example.app", "UserHandle{0}"))
        assertFalse(AppLockPolicy.isLocked(locked, "org.example.other", "UserHandle{0}"))
        assertFalse(AppLockPolicy.isLocked(locked, "org.example.app", "UserHandle{10}"))
    }

    @Test
    fun `removing one lock preserves others and never mutates the original set`() {
        val first = AppLockPolicy.setLocked(emptySet(), "org.example.first", "UserHandle{0}", true)
        val both = AppLockPolicy.setLocked(first, "org.example.second", "UserHandle{0}", true)
        val unlocked = AppLockPolicy.setLocked(both, "org.example.second", "UserHandle{0}", false)
        assertEquals(first, unlocked)
        assertTrue(AppLockPolicy.isLocked(both, "org.example.second", "UserHandle{0}"))
    }
}
