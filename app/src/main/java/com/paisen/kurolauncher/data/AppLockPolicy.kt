package com.paisen.kurolauncher.data

internal object AppLockPolicy {
    fun identity(packageName: String, user: String): String = "$packageName|$user"

    fun isLocked(lockedApps: Set<String>, packageName: String, user: String): Boolean =
        identity(packageName, user) in lockedApps

    fun setLocked(lockedApps: Set<String>, packageName: String, user: String, locked: Boolean): Set<String> {
        val key = identity(packageName, user)
        return if (locked) lockedApps + key else lockedApps - key
    }
}
