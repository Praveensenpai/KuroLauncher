package com.paisen.kurolauncher.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppSearchMatcherTest {
    @Test
    fun exactAndPrefixMatchesRankHighest() {
        assertEquals(0, AppSearchMatcher.getDirectMatchScore("YouTube", "youtube"))
        assertEquals(10, AppSearchMatcher.getDirectMatchScore("YouTube", "you"))
    }

    @Test
    fun wordStartAndCamelCaseMatchesScoreAboveSubstring() {
        val wordStart = AppSearchMatcher.getDirectMatchScore("Play Store", "store")
        val camel = AppSearchMatcher.getDirectMatchScore("ChatGPT", "gpt")
        val sub = AppSearchMatcher.getDirectMatchScore("Calculator", "cul")
        assertEquals(20, wordStart)
        assertEquals(20, camel)
        assertNotNull(sub)
        assertTrue(wordStart!! < sub!!)
    }

    @Test
    fun acronymAndInitialsMatch() {
        assertEquals(30, AppSearchMatcher.getDirectMatchScore("Play Store", "ps"))
        assertEquals(30, AppSearchMatcher.getDirectMatchScore("YouTube", "yt"))
        assertEquals(31, AppSearchMatcher.getDirectMatchScore("ChatGPT", "cgpt"))
    }

    @Test
    fun diacriticsAndSeparatorsAreNormalized() {
        assertEquals(65, AppSearchMatcher.getDirectMatchScore("Café-Map", "cafemap"))
    }

    @Test
    fun fuzzySubsequenceMatchesAndRejectsNonMatches() {
        val fuzzy = AppSearchMatcher.getDirectMatchScore("Telegram", "tlg")
        assertNotNull(fuzzy)
        assertTrue(fuzzy!! >= 70)
        assertNull(AppSearchMatcher.getDirectMatchScore("Telegram", "xyz"))
        assertNull(AppSearchMatcher.getDirectMatchScore("Telegram", "z"))
    }
}
