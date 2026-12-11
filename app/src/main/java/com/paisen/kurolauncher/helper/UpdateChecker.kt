package com.paisen.kurolauncher.helper

import com.paisen.kurolauncher.data.Constants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

sealed class UpdateCheckResult {
    data class UpdateAvailable(val latestVersion: String, val releaseUrl: String) : UpdateCheckResult()
    data class UpToDate(val currentVersion: String) : UpdateCheckResult()
    data object Error : UpdateCheckResult()
}

object UpdateChecker {

    private const val CONNECT_TIMEOUT_MS = 8000
    private const val READ_TIMEOUT_MS = 8000

    suspend fun checkLatestRelease(currentVersion: String): UpdateCheckResult = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val url = URL(Constants.URL_KURO_GITHUB_LATEST_RELEASE_API)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "KuroLauncher/$currentVersion")
            }

            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                return@withContext UpdateCheckResult.Error
            }

            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tagName = json.optString("tag_name", "").trim()
            val releaseUrl = json.optString("html_url", Constants.URL_KURO_GITHUB_RELEASES)
                .ifBlank { Constants.URL_KURO_GITHUB_RELEASES }

            if (tagName.isEmpty()) {
                return@withContext UpdateCheckResult.Error
            }

            if (isNewerVersion(tagName, currentVersion)) {
                UpdateCheckResult.UpdateAvailable(tagName, releaseUrl)
            } else {
                UpdateCheckResult.UpToDate(formatVersion(currentVersion))
            }
        } catch (_: Exception) {
            UpdateCheckResult.Error
        } finally {
            connection?.disconnect()
        }
    }

    fun isNewerVersion(latest: String, current: String): Boolean {
        val latestParts = parseVersionParts(latest)
        val currentParts = parseVersionParts(current)
        if (latestParts.isEmpty() || currentParts.isEmpty()) return false

        val maxLen = maxOf(latestParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val l = latestParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (l != c) return l > c
        }
        return false
    }

    fun formatVersion(version: String): String {
        val trimmed = version.trim()
        return if (trimmed.startsWith("v", ignoreCase = true)) trimmed else "v$trimmed"
    }

    private fun parseVersionParts(version: String): List<Int> {
        val cleaned = version.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore("-")
            .substringBefore("+")
        if (cleaned.isEmpty()) return emptyList()
        return cleaned.split(".").mapNotNull { it.toIntOrNull() }
    }
}
