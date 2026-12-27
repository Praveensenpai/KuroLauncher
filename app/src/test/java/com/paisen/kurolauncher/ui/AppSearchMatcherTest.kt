package com.paisen.kurolauncher.ui

import android.os.UserHandle
import com.paisen.kurolauncher.data.AppModel
import com.paisen.kurolauncher.helper.JapaneseSearchHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppSearchMatcherTest {

    private fun stubUserHandle(): UserHandle {
        val unsafeClass = Class.forName("sun.misc.Unsafe")
        val field = unsafeClass.getDeclaredField("theUnsafe")
        field.isAccessible = true
        val unsafe = field.get(null)
        val allocateInstance = unsafeClass.getMethod("allocateInstance", Class::class.java)
        return allocateInstance.invoke(unsafe, UserHandle::class.java) as UserHandle
    }

    private fun makeApp(
        label: String,
        packageName: String,
        precomputeTerms: Boolean = true,
    ): AppModel.App = AppModel.App(
        appLabel = label,
        key = null,
        appPackage = packageName,
        activityClassName = "$packageName.MainActivity",
        isNew = false,
        user = stubUserHandle(),
        searchTerms = if (precomputeTerms) {
            JapaneseSearchHelper.generateSearchTerms(label, packageName)
        } else {
            emptyList()
        },
    )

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

    @Test
    fun getMatchScoreMatchesEnglishAndPackageKeywords() {
        val app = makeApp("Messages", "com.google.android.apps.messaging")
        assertEquals(0, AppSearchMatcher.getMatchScore(app, "messages"))
        assertEquals(10, AppSearchMatcher.getMatchScore(app, "mes"))
        assertEquals(5, AppSearchMatcher.getMatchScore(app, "messaging"))
        assertNull(AppSearchMatcher.getMatchScore(app, "zzzz"))
    }

    @Test
    fun getMatchScoreHandlesJapaneseKanaRomajiKanjiAndAliases() {
        val mercari = makeApp("メルカリ", "com.kouzoh.mercari")
        assertEquals(5, AppSearchMatcher.getMatchScore(mercari, "merukari"))
        assertEquals(5, AppSearchMatcher.getMatchScore(mercari, "mercari"))
        assertNotNull(AppSearchMatcher.getMatchScore(mercari, "める"))

        val settings = makeApp("設定", "com.android.settings")
        assertEquals(5, AppSearchMatcher.getMatchScore(settings, "settei"))
        assertEquals(5, AppSearchMatcher.getMatchScore(settings, "settings"))

        val cameraEn = makeApp("Camera", "com.android.camera")
        assertNotNull(AppSearchMatcher.getMatchScore(cameraEn, "カメラ"))
        assertNotNull(AppSearchMatcher.getMatchScore(cameraEn, "かめら"))
    }

    @Test
    fun getMatchScoreFallsBackWhenSearchTermsEmpty() {
        val uncached = makeApp("設定", "com.android.settings", precomputeTerms = false)
        assertEquals(5, AppSearchMatcher.getMatchScore(uncached, "settei"))
        assertEquals(5, AppSearchMatcher.getMatchScore(uncached, "settings"))
        assertEquals(0, AppSearchMatcher.getMatchScore(uncached, "   "))
    }
}
