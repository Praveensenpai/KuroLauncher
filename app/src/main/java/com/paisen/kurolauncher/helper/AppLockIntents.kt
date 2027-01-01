package com.paisen.kurolauncher.helper

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Process
import com.paisen.kurolauncher.MainActivity
import com.paisen.kurolauncher.data.AppLockStore

internal object AppLockIntents {
    fun requiresAuthentication(context: Context, intent: Intent): Boolean {
        val store = AppLockStore(context)
        val user = Process.myUserHandle().toString()
        val explicitPackage = intent.component?.packageName ?: intent.`package`
        if (explicitPackage != null) return store.isLocked(explicitPackage, user)

        // A resolver may offer multiple apps; guard if any candidate is locked.
        val packages = context.packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
            .mapNotNull { it.activityInfo?.packageName }
        return packages.any { store.isLocked(it, user) }
    }
}

internal fun Context.launchKuroAppIntent(intent: Intent) {
    check(this is MainActivity)
    launchAppIntent(intent)
}
