package com.paisen.kurolauncher.data

import android.content.Context

internal class AppLockStore(context: Context) {
    private val prefs = context.getSharedPreferences("app_locks", Context.MODE_PRIVATE)

    fun isLocked(app: AppModel): Boolean = isLocked(app.appPackage, app.user.toString())

    fun isLocked(packageName: String, user: String): Boolean =
        AppLockPolicy.isLocked(lockedApps(), packageName, user)

    fun setLocked(app: AppModel, locked: Boolean): Boolean {
        val updated = AppLockPolicy.setLocked(lockedApps(), app.appPackage, app.user.toString(), locked)
        return prefs.edit().putStringSet(LOCKED_APPS, updated).commit()
    }

    private fun lockedApps(): Set<String> = prefs.getStringSet(LOCKED_APPS, emptySet()).orEmpty()

    private companion object {
        const val LOCKED_APPS = "locked_apps"
    }
}
