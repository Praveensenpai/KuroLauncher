package com.paisen.kurolauncher.ui

import android.app.admin.DevicePolicyManager
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.content.res.Configuration
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.WindowInsets
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.view.setPadding
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.paisen.kurolauncher.R
import com.paisen.kurolauncher.data.Constants
import com.paisen.kurolauncher.data.Prefs
import com.paisen.kurolauncher.helper.dpToPx
import com.paisen.kurolauncher.helper.formatTextCase
import com.paisen.kurolauncher.helper.getUserHandleFromString
import com.paisen.kurolauncher.helper.isPackageInstalled
import com.paisen.kurolauncher.helper.launchKuroAppIntent
import com.paisen.kurolauncher.helper.showToast

@RequiresApi(Build.VERSION_CODES.Q)
internal fun Fragment.layoutScreenTimeBadge(view: TextView, prefs: Prefs) {
    val isLandscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val horizontalMargin = if (isLandscape) 64.dpToPx() else 10.dpToPx()
    val marginTop = when {
        isLandscape && prefs.dateTimeVisibility == Constants.DateTime.DATE_ONLY -> 36.dpToPx()
        isLandscape -> 56.dpToPx()
        prefs.dateTimeVisibility == Constants.DateTime.DATE_ONLY -> 45.dpToPx()
        else -> 72.dpToPx()
    }
    view.layoutParams = FrameLayout.LayoutParams(
        FrameLayout.LayoutParams.WRAP_CONTENT,
        FrameLayout.LayoutParams.WRAP_CONTENT
    ).apply {
        topMargin = marginTop
        marginStart = horizontalMargin
        marginEnd = horizontalMargin
        gravity = if (prefs.homeAlignment == Gravity.END) Gravity.START else Gravity.END
    }
    view.setPadding(10.dpToPx())
}

internal fun Fragment.applyHomeAppText(
    textView: TextView,
    appName: String,
    packageName: String,
    userString: String,
    isShortcut: Boolean,
    shortcutId: String?,
    textCase: Int,
): Boolean {
    if (packageName.isBlank()) {
        textView.text = ""
        return false
    }
    val userHandle = getUserHandleFromString(requireContext(), userString)
    if (isShortcut) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) {
            textView.text = ""
            return false
        }
        val launcherApps = requireContext().getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
        val query = LauncherApps.ShortcutQuery().apply {
            setPackage(packageName)
            setQueryFlags(LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED)
        }
        return try {
            val exists = launcherApps.getShortcuts(query, userHandle)?.any { it.id == shortcutId } == true
            textView.text = if (exists) appName.formatTextCase(textCase) else ""
            exists
        } catch (e: Exception) {
            e.printStackTrace()
            textView.text = ""
            false
        }
    }
    val installed = isPackageInstalled(requireContext(), packageName, userString)
    textView.text = if (installed) appName.formatTextCase(textCase) else ""
    return installed
}

internal fun Fragment.lockDeviceOrPrompt(deviceManager: DevicePolicyManager, prefs: Prefs) {
    requireActivity().runOnUiThread {
        try {
            deviceManager.lockNow()
        } catch (e: SecurityException) {
            requireContext().showToast(getString(R.string.please_turn_on_double_tap_to_unlock), Toast.LENGTH_LONG)
            findNavController().navigate(R.id.action_mainFragment_to_settingsFragment)
        } catch (e: Exception) {
            requireContext().showToast(getString(R.string.launcher_failed_to_lock_device), Toast.LENGTH_LONG)
            prefs.lockModeOn = false
        }
    }
}

internal fun Fragment.setHomeStatusBarVisible(visible: Boolean) {
    val window = requireActivity().window
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        if (visible) window.insetsController?.show(WindowInsets.Type.statusBars())
        else window.insetsController?.hide(WindowInsets.Type.statusBars())
    } else {
        @Suppress("DEPRECATION", "InlinedApi")
        window.decorView.systemUiVisibility = if (visible) {
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        } else {
            View.SYSTEM_UI_FLAG_IMMERSIVE or View.SYSTEM_UI_FLAG_FULLSCREEN
        }
    }
}

internal fun Fragment.openDigitalWellbeingFallback() {
    val intent = Intent()
    try {
        intent.setClassName(Constants.DIGITAL_WELLBEING_PACKAGE_NAME, Constants.DIGITAL_WELLBEING_ACTIVITY)
        requireContext().launchKuroAppIntent(intent)
    } catch (e: Exception) {
        e.printStackTrace()
        try {
            intent.setClassName(
                Constants.DIGITAL_WELLBEING_SAMSUNG_PACKAGE_NAME,
                Constants.DIGITAL_WELLBEING_SAMSUNG_ACTIVITY
            )
            requireContext().launchKuroAppIntent(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
