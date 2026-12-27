package com.paisen.kurolauncher

import com.paisen.kurolauncher.data.Constants
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScreenTimeRefreshTest {
    @Test
    fun coldStartAlwaysRefreshesEvenIfRecentlyUpdated() {
        val now = 10_000_000L
        assertTrue(
            shouldRefreshScreenTime(
                nowMillis = now,
                lastUpdatedMillis = now - 5_000L,
                hasCachedValue = false,
            )
        )
    }

    @Test
    fun skipsRefreshWithinOneMinuteWhenCached() {
        val now = 10_000_000L
        assertFalse(
            shouldRefreshScreenTime(
                nowMillis = now,
                lastUpdatedMillis = now - (Constants.ONE_MINUTE_IN_MILLIS - 1L),
                hasCachedValue = true,
            )
        )
    }

    @Test
    fun refreshesAfterOneMinuteWhenCached() {
        val now = 10_000_000L
        assertTrue(
            shouldRefreshScreenTime(
                nowMillis = now,
                lastUpdatedMillis = now - Constants.ONE_MINUTE_IN_MILLIS,
                hasCachedValue = true,
            )
        )
    }

    @Test
    fun refreshesOnBackwardClockJump() {
        val now = 10_000_000L
        assertTrue(
            shouldRefreshScreenTime(
                nowMillis = now,
                lastUpdatedMillis = now + 1_000L,
                hasCachedValue = true,
            )
        )
    }
}
