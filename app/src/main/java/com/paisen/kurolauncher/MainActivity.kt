package com.paisen.kurolauncher

import android.annotation.SuppressLint
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.pm.LauncherApps
import android.content.pm.ShortcutInfo
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.findNavController
import com.paisen.kurolauncher.data.Constants
import com.paisen.kurolauncher.data.Prefs
import com.paisen.kurolauncher.databinding.ActivityMainBinding
import com.paisen.kurolauncher.helper.AppLockAuthenticator
import com.paisen.kurolauncher.helper.AppLockIntents
import com.paisen.kurolauncher.helper.showToast
import com.paisen.kurolauncher.helper.OlDialog
import com.paisen.kurolauncher.helper.isDefaultLauncher
import com.paisen.kurolauncher.helper.isEinkDisplay
import com.paisen.kurolauncher.helper.isSystemAnimationsDisabled
import com.paisen.kurolauncher.helper.isTablet
import com.paisen.kurolauncher.helper.resetLauncherViaFakeActivity
import com.paisen.kurolauncher.helper.setDefaultPitchBlackWallpaper
import com.paisen.kurolauncher.helper.showLauncherSelector
import com.paisen.kurolauncher.helper.showMessageDialog

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: Prefs
    private lateinit var navController: NavController
    private lateinit var viewModel: MainViewModel
    private lateinit var binding: ActivityMainBinding
    private var isResumed = false
    private var profileReceiver: BroadcastReceiver? = null
    private var launcherAppsCallback: LauncherApps.Callback? = null
    private lateinit var appLockAuthenticator: AppLockAuthenticator
    private var messageDialog: OlDialog? = null

//    override fun onBackPressed() {
//        if (navController.currentDestination?.id != R.id.mainFragment)
//            super.onBackPressed()
//    }

    override fun attachBaseContext(context: Context) {
        val newConfig = Configuration(context.resources.configuration)
        newConfig.fontScale = Prefs(context).textSizeScale
        applyOverrideConfiguration(newConfig)
        super.attachBaseContext(context)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        prefs = Prefs(this)
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        super.onCreate(savedInstanceState)
        if (prefs.boldFont) theme.applyStyle(R.style.BoldFontOverlay, true)
        val textToneOverlay = getTextToneOverlay(prefs.textTone)
        if (textToneOverlay != 0) theme.applyStyle(textToneOverlay, true)
        if (isEinkDisplay() || isSystemAnimationsDisabled()) theme.applyStyle(R.style.NoAnimationOverlay, true)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        navController = this.findNavController(R.id.nav_host_fragment)
        viewModel = ViewModelProvider(this)[MainViewModel::class.java]
        appLockAuthenticator = AppLockAuthenticator(this)

        val onBackPressedCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Back never leaves the home screen; elsewhere it pops the nav stack
                if (navController.currentDestination?.id != R.id.mainFragment)
                    navController.popBackStack()
            }
        }
        onBackPressedDispatcher.addCallback(this, onBackPressedCallback)

        if (prefs.firstOpen) {
            viewModel.firstOpen(true)
            prefs.firstOpen = false
            prefs.firstOpenTime = System.currentTimeMillis()
            prefs.boldFont = true
            prefs.showStatusBar = false
            viewModel.setDefaultClockApp()
            viewModel.resetLauncherLiveData.call()
            setDefaultPitchBlackWallpaper(this)
        }

        initObservers(viewModel)
        viewModel.getAppList()
        registerShortcutCallback()
        setupOrientation()

        window.addFlags(FLAG_LAYOUT_NO_LIMITS)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            profileReceiver = object : BroadcastReceiver() {
                override fun onReceive(context: Context?, intent: Intent?) {
                    viewModel.isPrivateSpaceToggling = false
                    viewModel.getPrivateSpaceAppList()
                }
            }
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_PROFILE_AVAILABLE)
                addAction(Intent.ACTION_PROFILE_UNAVAILABLE)
            }
            registerReceiver(profileReceiver, filter)
        }
    }


    override fun onResume() {
        super.onResume()
        isResumed = true
        viewModel.isPrivateSpaceToggling = false
        viewModel.isLaunchingExternalSettings = false
        if (viewModel.appList.value == null) {
            viewModel.getAppList()
        }
    }

    private fun registerShortcutCallback() {
        val launcherApps = getSystemService(LauncherApps::class.java)
        val callback = object : LauncherApps.Callback() {
            override fun onPackageRemoved(packageName: String, user: android.os.UserHandle) {
                viewModel.getAppList()
            }

            override fun onPackageAdded(packageName: String, user: android.os.UserHandle) {
                viewModel.getAppList()
            }

            override fun onPackageChanged(packageName: String, user: android.os.UserHandle) {
                viewModel.getAppList()
            }

            override fun onPackagesAvailable(
                packageNames: Array<out String>,
                user: android.os.UserHandle,
                replacing: Boolean,
            ) {
                viewModel.getAppList()
            }

            override fun onPackagesUnavailable(
                packageNames: Array<out String>,
                user: android.os.UserHandle,
                replacing: Boolean,
            ) {
                viewModel.getAppList()
            }

            override fun onShortcutsChanged(
                packageName: String,
                shortcuts: MutableList<ShortcutInfo>,
                user: android.os.UserHandle,
            ) {
                viewModel.getAppList()
            }
        }
        launcherAppsCallback = callback
        launcherApps.registerCallback(callback)
    }

    override fun onStop() {
        isResumed = false
        backToHomeScreen()
        super.onStop()
    }

    override fun onUserLeaveHint() {
        backToHomeScreen()
        super.onUserLeaveHint()
    }

    override fun onNewIntent(intent: Intent?) {
        appLockAuthenticator.cancel()
        // Home button for recents feature disabled
        // val alreadyHome = navController.currentDestination?.id == R.id.mainFragment
        viewModel.isLaunchingExternalSettings = false
        backToHomeScreen(force = true)
        // if (alreadyHome && isResumed && prefs.homeButtonShowRecents)
        //     viewModel.showRecentApps.call()
        super.onNewIntent(intent)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        AppCompatDelegate.setDefaultNightMode(prefs.appTheme)
    }

    private fun initObservers(viewModel: MainViewModel) {
        viewModel.appLockRequests.observe(this) { request ->
            appLockAuthenticator.authenticate(getString(R.string.app_lock_auth_title, request.app.appLabel)) {
                viewModel.finishAppLockRequest(request)
            }
        }
        viewModel.launcherResetFailed.observe(this) {
            openLauncherChooser(it)
        }
        viewModel.resetLauncherLiveData.observe(this) {
            if (isDefaultLauncher() || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q)
                resetLauncherViaFakeActivity()
            else
                showLauncherSelector(Constants.REQUEST_CODE_LAUNCHER_SELECTOR)
        }
        viewModel.checkForMessages.observe(this) {
            checkForMessages()
        }
        viewModel.showDialog.observe(this) {
            when (it) {
                Constants.Dialog.HIDDEN -> {
                    showMessage(R.string.hidden_apps, R.string.hidden_apps_message, R.string.okay) {}
                }

                Constants.Dialog.KEYBOARD -> {
                    showMessage(R.string.app_name, R.string.keyboard_message, R.string.okay) {}
                }

                Constants.Dialog.DIGITAL_WELLBEING -> {
                    showMessage(R.string.screen_time, R.string.app_usage_message, R.string.permission) {
                        viewModel.isLaunchingExternalSettings = true
                        startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                    }
                }
            }
        }
    }

    internal fun launchAppIntent(intent: Intent) {
        if (appLockAuthenticator.isAuthenticating) return
        if (AppLockIntents.requiresAuthentication(this, intent)) {
            appLockAuthenticator.authenticate(getString(R.string.app_lock_auth_intent)) {
                try {
                    startActivity(intent)
                } catch (_: Exception) {
                    showToast(R.string.unable_to_open_app)
                }
            }
        } else startActivity(intent)
    }

    private fun showMessage(title: Int, message: Int, action: Int, clickListener: () -> Unit) {
        messageDialog?.dismiss()
        messageDialog = showMessageDialog(title, message, action, clickListener)
    }

    private fun checkForMessages() {
        // Disabled: No unsolicited popups, reviews, or promo prompts
    }

    @SuppressLint("SourceLockedOrientationActivity")
    private fun setupOrientation() {
        if (isTablet(this) || Build.VERSION.SDK_INT == Build.VERSION_CODES.O)
            return
        // In Android 8.0, windowIsTranslucent cannot be used with screenOrientation=portrait
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    }

    private fun backToHomeScreen(force: Boolean = false) {
        if (!force && (appLockAuthenticator.isAuthenticating || viewModel.isPrivateSpaceToggling || viewModel.isPickingFile || viewModel.isLaunchingExternalSettings)) return
        messageDialog?.dismiss()
        if (navController.currentDestination?.id != R.id.mainFragment)
            navController.popBackStack(R.id.mainFragment, false)
    }

    private fun openLauncherChooser(resetFailed: Boolean) {
        if (resetFailed) {
            val intent = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
            startActivity(intent)
        }
    }


    override fun onDestroy() {
        appLockAuthenticator.cancel()
        messageDialog?.dismiss()
        messageDialog = null
        launcherAppsCallback?.let {
            getSystemService(LauncherApps::class.java).unregisterCallback(it)
        }
        profileReceiver?.let {
            try {
                unregisterReceiver(it)
            } catch (_: Exception) {
            }
        }
        super.onDestroy()
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            Constants.REQUEST_CODE_ENABLE_ADMIN -> {
                if (resultCode == Activity.RESULT_OK)
                    prefs.lockModeOn = true
            }

            Constants.REQUEST_CODE_LAUNCHER_SELECTOR -> {
                if (resultCode == Activity.RESULT_OK)
                    resetLauncherViaFakeActivity()
            }
        }
    }

    private fun getTextToneOverlay(percent: Int): Int {
        return when (percent) {
            Constants.TextTone.TONE_100 -> R.style.TextToneOverlay_100
            Constants.TextTone.TONE_90 -> R.style.TextToneOverlay_90
            Constants.TextTone.TONE_80 -> R.style.TextToneOverlay_80
            Constants.TextTone.TONE_70 -> R.style.TextToneOverlay_70
            Constants.TextTone.TONE_60 -> R.style.TextToneOverlay_60
            Constants.TextTone.TONE_50 -> R.style.TextToneOverlay_50
            else -> R.style.TextToneOverlay_90
        }
    }
}
