package com.paisen.kurolauncher.ui

import com.paisen.kurolauncher.data.AppModel
import com.paisen.kurolauncher.helper.JapaneseSearchHelper
import java.text.Normalizer

internal object AppSearchMatcher {
    private val diacriticsRegex = Regex("\\p{InCombiningDiacriticalMarks}+")
    private val separatorsRegex = Regex("[-_+,.`'\\s\\p{Z}]")
    private val camelCaseSplitRegex = Regex("(?<=[a-z])(?=[A-Z])")
    private val wordSplitRegex = Regex("[-_+,.`'\\s\\p{Z}]+")

    fun getMatchScore(app: AppModel, rawQuery: String): Int? {
        val query = rawQuery.trim()
        if (query.isEmpty()) return 0

        val directScore = getDirectMatchScore(app.appLabel, query)
        if (directScore != null) return directScore

        val searchTerms = if (app.searchTerms.isNotEmpty()) {
            app.searchTerms
        } else {
            JapaneseSearchHelper.generateSearchTerms(app.appLabel, app.appPackage)
        }
        return JapaneseSearchHelper.getJapaneseMatchScore(app.appLabel, searchTerms, query)
    }

    internal fun getDirectMatchScore(appLabel: String, rawQuery: String): Int? {
        val query = rawQuery.trim()
        if (query.isEmpty()) return 0

        if (appLabel.equals(query, ignoreCase = true)) return 0
        if (appLabel.startsWith(query, ignoreCase = true)) return 10

        val camelCaseLabel = appLabel.replace(camelCaseSplitRegex, " ")
        val words = camelCaseLabel.split(wordSplitRegex).filter { it.isNotEmpty() }
        if (words.any { it.startsWith(query, ignoreCase = true) }) return 20

        val initials = buildString {
            for (i in appLabel.indices) {
                val ch = appLabel[i]
                val isStart = i == 0 || !appLabel[i - 1].isLetterOrDigit() || (ch.isUpperCase() && appLabel[i - 1].isLowerCase())
                if (isStart && ch.isLetterOrDigit()) append(ch)
            }
        }
        if (initials.startsWith(query, ignoreCase = true)) return 30

        val capitalInitials = buildString {
            for (i in appLabel.indices) {
                val ch = appLabel[i]
                if (ch.isUpperCase() || (i == 0 && ch.isLetterOrDigit()) || (i > 0 && !appLabel[i - 1].isLetterOrDigit() && ch.isLetterOrDigit())) {
                    append(ch)
                }
            }
        }
        if (capitalInitials.startsWith(query, ignoreCase = true)) return 31

        val subIndex = appLabel.indexOf(query, ignoreCase = true)
        if (subIndex >= 0) return 40 + subIndex.coerceAtMost(20)

        val normLabel = appLabel.normalizeForSearch()
        val normQuery = query.normalizeForSearch()
        if (normQuery.isNotEmpty() && normLabel.contains(normQuery, ignoreCase = true)) {
            return 65
        }

        fuzzySubsequenceMatch(appLabel, query)?.let { return 70 + it }
        if (normQuery.isNotEmpty()) {
            fuzzySubsequenceMatch(normLabel, normQuery)?.let { return 90 + it }
        }
        return null
    }

    private fun fuzzySubsequenceMatch(target: String, query: String): Int? {
        if (query.length < 2) return null
        var qIdx = 0
        var score = 10
        var prevMatchIdx = -1

        val t = target.lowercase()
        val q = query.lowercase()

        for (i in t.indices) {
            if (qIdx < q.length && t[i] == q[qIdx]) {
                val isBoundary = i == 0 || !target[i - 1].isLetterOrDigit() || (target[i].isUpperCase() && target[i - 1].isLowerCase())
                if (isBoundary) score -= 2
                if (prevMatchIdx != -1) score += i - prevMatchIdx - 1
                prevMatchIdx = i
                qIdx++
            }
        }
        return if (qIdx == q.length) score else null
    }

    private fun CharSequence.normalizeForSearch(): String =
        Normalizer.normalize(this, Normalizer.Form.NFD)
            .replace(diacriticsRegex, "")
            .replace(separatorsRegex, "")
}
