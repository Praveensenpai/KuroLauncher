package com.paisen.kurolauncher.ui

import android.app.KeyguardManager
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import android.provider.Settings
import android.view.Gravity
import android.view.Menu
import android.view.View
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.paisen.kurolauncher.BuildConfig
import com.paisen.kurolauncher.R
import com.paisen.kurolauncher.data.Constants
import com.paisen.kurolauncher.data.Prefs
import com.paisen.kurolauncher.databinding.FragmentSettingsBinding
import com.paisen.kurolauncher.helper.OlDialog
import com.paisen.kurolauncher.helper.UpdateCheckResult
import com.paisen.kurolauncher.helper.UpdateChecker
import com.paisen.kurolauncher.helper.appUsagePermissionGranted
import com.paisen.kurolauncher.helper.createDialog
import com.paisen.kurolauncher.helper.getColorFromAttr
import com.paisen.kurolauncher.helper.isAccessServiceEnabled
import com.paisen.kurolauncher.helper.openUrl
import com.paisen.kurolauncher.helper.showPopupMenu
import com.paisen.kurolauncher.helper.showToast
import kotlinx.coroutines.launch

internal fun SettingsFragment.populateAllSettings(
    binding: FragmentSettingsBinding,
    prefs: Prefs,
    context: Context,
) {
    binding.homeAppsNum.text = prefs.homeAppsNum.toString()
    binding.autoShowKeyboard.text = getString(if (prefs.autoShowKeyboard) R.string.on else R.string.off)
    binding.galleryWallpaper?.text = getString(if (prefs.galleryWallpaperSet) R.string.on else R.string.off)
    binding.textSizeValue.text = String.format("%.1f", prefs.textSizeScale)
    binding.boldFont.text = getString(if (prefs.boldFont) R.string.on else R.string.off)
    binding.hapticFeedback.text = getString(if (prefs.hapticFeedback) R.string.on else R.string.off)
    binding.textCase.text = when (prefs.textCase) {
        Constants.TextCase.LOWERCASE -> getString(R.string.text_case_lowercase)
        Constants.TextCase.UPPERCASE -> getString(R.string.text_case_uppercase)
        else -> getString(R.string.text_case_default)
    }
    binding.textTone.text = when (prefs.textTone) {
        Constants.TextTone.TONE_100 -> getString(R.string.text_tone_100)
        Constants.TextTone.TONE_80 -> getString(R.string.text_tone_80)
        Constants.TextTone.TONE_70 -> getString(R.string.text_tone_70)
        Constants.TextTone.TONE_60 -> getString(R.string.text_tone_60)
        Constants.TextTone.TONE_50 -> getString(R.string.text_tone_50)
        else -> getString(R.string.text_tone_90)
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        binding.screenTimeOnOff.text = getString(
            if (context.appUsagePermissionGranted()) R.string.on else R.string.off
        )
    } else {
        binding.screenTimeLayout.visibility = View.GONE
    }
    populateLockSetting(binding, prefs, context)
    populateAlignmentSetting(binding, prefs)
    populateDateTimeSetting(binding, prefs)
    populateSwipeAppsSetting(binding, prefs, context)
}

internal fun SettingsFragment.populateLockSetting(
    binding: FragmentSettingsBinding,
    prefs: Prefs,
    context: Context,
) {
    val on = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        prefs.lockModeOn && isAccessServiceEnabled(context)
    } else {
        prefs.lockModeOn
    }
    binding.toggleLock.text = getString(if (on) R.string.on else R.string.off)
}

internal fun SettingsFragment.populateAlignmentSetting(binding: FragmentSettingsBinding, prefs: Prefs) {
    when (prefs.homeAlignment) {
        Gravity.START -> binding.alignment.text = getString(R.string.left)
        Gravity.CENTER -> binding.alignment.text = getString(R.string.center)
        Gravity.END -> binding.alignment.text = getString(R.string.right)
    }
}

internal fun SettingsFragment.populateDateTimeSetting(binding: FragmentSettingsBinding, prefs: Prefs) {
    binding.dateTime.text = getString(
        when (prefs.dateTimeVisibility) {
            Constants.DateTime.DATE_ONLY -> R.string.date
            Constants.DateTime.ON -> R.string.on
            else -> R.string.off
        }
    )
}

internal fun SettingsFragment.populateSwipeAppsSetting(
    binding: FragmentSettingsBinding,
    prefs: Prefs,
    context: Context,
) {
    binding.swipeLeftApp.text = prefs.appNameSwipeLeft
    binding.swipeRightApp.text = prefs.appNameSwipeRight
    if (!prefs.swipeLeftEnabled)
        binding.swipeLeftApp.setTextColor(context.getColorFromAttr(R.attr.primaryColorTrans50))
    if (!prefs.swipeRightEnabled)
        binding.swipeRightApp.setTextColor(context.getColorFromAttr(R.attr.primaryColorTrans50))
}

internal fun showTextCasePopup(anchor: View, onSelect: (Int) -> Unit) {
    anchor.showPopupMenu(
        configure = { menu ->
            menu.add(Menu.NONE, Constants.TextCase.DEFAULT, 0, R.string.text_case_default)
            menu.add(Menu.NONE, Constants.TextCase.LOWERCASE, 1, R.string.text_case_lowercase)
            menu.add(Menu.NONE, Constants.TextCase.UPPERCASE, 2, R.string.text_case_uppercase)
        }
    ) { item -> onSelect(item.itemId) }
}

internal fun showTextTonePopup(anchor: View, onSelect: (Int) -> Unit) {
    anchor.showPopupMenu(
        configure = { menu ->
            menu.add(Menu.NONE, Constants.TextTone.TONE_100, 0, R.string.text_tone_100)
            menu.add(Menu.NONE, Constants.TextTone.TONE_90, 1, R.string.text_tone_90)
            menu.add(Menu.NONE, Constants.TextTone.TONE_80, 2, R.string.text_tone_80)
            menu.add(Menu.NONE, Constants.TextTone.TONE_70, 3, R.string.text_tone_70)
            menu.add(Menu.NONE, Constants.TextTone.TONE_60, 4, R.string.text_tone_60)
            menu.add(Menu.NONE, Constants.TextTone.TONE_50, 5, R.string.text_tone_50)
        }
    ) { item -> onSelect(item.itemId) }
}

internal fun toggleSettingsSwipeApp(
    context: Context,
    prefs: Prefs,
    binding: FragmentSettingsBinding,
    isLeft: Boolean,
) {
    val enabled = if (isLeft) {
        prefs.swipeLeftEnabled = !prefs.swipeLeftEnabled
        prefs.swipeLeftEnabled
    } else {
        prefs.swipeRightEnabled = !prefs.swipeRightEnabled
        prefs.swipeRightEnabled
    }
    val target = if (isLeft) binding.swipeLeftApp else binding.swipeRightApp
    val colorAttr = if (enabled) R.attr.primaryColor else R.attr.primaryColorTrans50
    target.setTextColor(context.getColorFromAttr(colorAttr))
    val msg = when {
        isLeft && enabled -> R.string.swipe_left_app_enabled
        isLeft -> R.string.swipe_left_app_disabled
        enabled -> R.string.swipe_right_app_enabled
        else -> R.string.swipe_right_app_disabled
    }
    context.showToast(context.getString(msg))
}

internal fun showSettingsDateTimePopup(anchor: View, onSelected: (Int) -> Unit) {
    anchor.showPopupMenu(R.menu.date_time) { item ->
        val selected = when (item.itemId) {
            R.id.dateTimeOn -> Constants.DateTime.ON
            R.id.dateTimeOff -> Constants.DateTime.OFF
            R.id.dateOnly -> Constants.DateTime.DATE_ONLY
            else -> return@showPopupMenu
        }
        onSelected(selected)
    }
}

internal fun showSettingsAlignmentPopup(
    anchor: View,
    homeBottomAlignment: Boolean,
    onGravity: (Int) -> Unit,
    onBottomToggle: () -> Unit,
) {
    anchor.showPopupMenu(
        R.menu.alignment,
        configure = { menu ->
            menu.findItem(R.id.alignmentBottom).setTitle(
                if (homeBottomAlignment) R.string.bottom_on else R.string.bottom_off
            )
        }
    ) { item ->
        when (item.itemId) {
            R.id.alignmentLeft -> onGravity(Gravity.START)
            R.id.alignmentCenter -> onGravity(Gravity.CENTER)
            R.id.alignmentRight -> onGravity(Gravity.END)
            R.id.alignmentBottom -> onBottomToggle()
        }
    }
}

internal fun SettingsFragment.checkSettingsUpdates(
    binding: FragmentSettingsBinding,
    isActive: () -> Boolean,
    showUpdateDialog: (OlDialog) -> Unit,
) {
    val ctx = context ?: return
    binding.checkUpdates.isEnabled = false
    ctx.showToast(getString(R.string.checking_for_updates))
    viewLifecycleOwner.lifecycleScope.launch {
        val result = UpdateChecker.checkLatestRelease(BuildConfig.VERSION_NAME)
        if (!isActive()) return@launch
        binding.checkUpdates.isEnabled = true
        when (result) {
            is UpdateCheckResult.UpdateAvailable -> showUpdateDialog(
                requireContext().createDialog(
                    title = R.string.update_available_title,
                    action = R.string.open_release,
                    messageText = getString(
                        R.string.update_available_message,
                        result.latestVersion,
                        UpdateChecker.formatVersion(BuildConfig.VERSION_NAME)
                    ),
                    neutral = R.string.cancel,
                    onAction = { requireContext().openUrl(result.releaseUrl) }
                )
            )
            is UpdateCheckResult.UpToDate ->
                requireContext().showToast(getString(R.string.up_to_date, result.currentVersion))
            UpdateCheckResult.Error ->
                requireContext().showToast(getString(R.string.update_check_failed))
        }
    }
}

internal fun SettingsFragment.createAccessibilityDialog(
    binding: FragmentSettingsBinding,
    prefs: Prefs,
    onBeforeOpenSettings: () -> Unit,
): OlDialog {
    val serviceEnabled = isAccessServiceEnabled(requireContext())
    return requireContext().createDialog(
        title = R.string.gestures,
        action = if (serviceEnabled) R.string.disable else R.string.enable,
        message = R.string.accessibility_disclosure,
        neutral = R.string.not_working,
        onNeutral = { requireContext().openUrl(Constants.URL_DOUBLE_TAP) },
        onAction = {
            populateLockSetting(binding, prefs, requireContext())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                onBeforeOpenSettings()
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        },
    )
}

internal fun SettingsFragment.toggleSettingsLockMode(
    deviceManager: DevicePolicyManager,
    componentName: ComponentName,
    prefs: Prefs,
    binding: FragmentSettingsBinding,
    onBeforeLaunchAdmin: () -> Unit,
    showAccessibility: () -> Unit,
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        if (!prefs.lockModeOn && !isAccessServiceEnabled(requireContext())) {
            showAccessibility()
            return
        }
        prefs.lockModeOn = !prefs.lockModeOn
    } else if (deviceManager.isAdminActive(componentName)) {
        try {
            deviceManager.removeActiveAdmin(componentName)
            requireContext().showToast("Admin permission removed.")
        } catch (e: Exception) {
            e.printStackTrace()
        }
        prefs.lockModeOn = false
    } else {
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, componentName)
            putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, getString(R.string.admin_permission_message))
        }
        onBeforeLaunchAdmin()
        requireActivity().startActivityForResult(intent, Constants.REQUEST_CODE_ENABLE_ADMIN)
    }
    populateLockSetting(binding, prefs, requireContext())
}

internal fun authenticateHiddenApps(
    activity: FragmentActivity,
    context: Context,
    title: String,
    onAuthenticated: () -> Unit,
) {
    val keyguardManager = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
    if (keyguardManager?.isDeviceSecure != true || Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
        onAuthenticated()
        return
    }
    val builder = BiometricPrompt.Builder(context).setTitle(title)
    val prompt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        builder.setAllowedAuthenticators(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
        ).build()
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        @Suppress("DEPRECATION")
        builder.setDeviceCredentialAllowed(true).build()
    } else {
        builder.setNegativeButton(context.getString(R.string.cancel), activity.mainExecutor) { _, _ -> }
            .build()
    }
    prompt.authenticate(
        CancellationSignal(),
        activity.mainExecutor,
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                super.onAuthenticationSucceeded(result)
                onAuthenticated()
            }
        }
    )
}
