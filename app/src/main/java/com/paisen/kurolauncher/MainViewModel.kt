package com.paisen.kurolauncher

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.os.Build
import android.os.UserHandle
import android.os.UserManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.paisen.kurolauncher.data.AppLockRequest
import com.paisen.kurolauncher.data.AppLockStore
import com.paisen.kurolauncher.data.AppModel
import com.paisen.kurolauncher.data.Constants
import com.paisen.kurolauncher.data.Prefs
import com.paisen.kurolauncher.helper.SingleLiveEvent
import com.paisen.kurolauncher.helper.formattedTimeSpent
import com.paisen.kurolauncher.helper.getPrivateSpaceApps
import com.paisen.kurolauncher.helper.getPrivateSpaceUserHandle
import com.paisen.kurolauncher.helper.isOlauncherDefault
import com.paisen.kurolauncher.helper.isPackageInstalled
import com.paisen.kurolauncher.helper.isPrivateSpaceLocked
import com.paisen.kurolauncher.helper.loadAllApps
import com.paisen.kurolauncher.helper.mergeSortedApps
import com.paisen.kurolauncher.helper.showToast
import com.paisen.kurolauncher.helper.usageStats.EventLogWrapper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.Calendar

internal fun shouldRefreshScreenTime(
    nowMillis: Long,
    lastUpdatedMillis: Long,
    hasCachedValue: Boolean,
): Boolean {
    if (!hasCachedValue) return true
    if (nowMillis < lastUpdatedMillis) return true
    return (nowMillis - lastUpdatedMillis) >= Constants.ONE_MINUTE_IN_MILLIS
}


class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext by lazy { application.applicationContext }
    private val prefs = Prefs(appContext)
    private val appLocks = AppLockStore(appContext)
    internal val appLockRequests = SingleLiveEvent<AppLockRequest>()
    internal val appLockChanges = SingleLiveEvent<AppModel>()

    val firstOpen = MutableLiveData<Boolean>()
    val refreshHome = MutableLiveData<Boolean>()
    val toggleDateTime = MutableLiveData<Unit>()
    val updateSwipeApps = MutableLiveData<Any>()
    val appList = MutableLiveData<List<AppModel>?>()
    val hiddenApps = MutableLiveData<List<AppModel>?>()
    val pickerAppList = MutableLiveData<List<AppModel>?>()
    val isOlauncherDefault = MutableLiveData<Boolean>()
    val launcherResetFailed = MutableLiveData<Boolean>()
    val homeAppAlignment = MutableLiveData<Int>()
    val screenTimeValue = MutableLiveData<String>()

    val privateSpaceApps = MutableLiveData<List<AppModel>?>()
    val privateSpaceLocked = MutableLiveData<Boolean>()
    val privateSpaceAvailable = MutableLiveData<Boolean>()

    // Suppress backToHomeScreen during external auth, pickers, or system settings
    var isPrivateSpaceToggling = false
    var isPickingFile = false
    var isLaunchingExternalSettings = false
    private var screenTimeJob: Job? = null

    val showDialog = SingleLiveEvent<String>()
    val checkForMessages = SingleLiveEvent<Unit?>()
    val resetLauncherLiveData = SingleLiveEvent<Unit?>()
    // Home button for recents feature disabled
    // val showRecentApps = SingleLiveEvent<Unit?>()

    fun selectedApp(appModel: AppModel, flag: Int) {
        if (appModel is AppModel.PrivateSpaceHeader) return
        when (flag) {
            Constants.FLAG_LAUNCH_APP, Constants.FLAG_HIDDEN_APPS -> requestLaunch(appModel)

            Constants.FLAG_SET_HOME_APP_1 -> saveHomeApp(appModel, 1)
            Constants.FLAG_SET_HOME_APP_2 -> saveHomeApp(appModel, 2)
            Constants.FLAG_SET_HOME_APP_3 -> saveHomeApp(appModel, 3)
            Constants.FLAG_SET_HOME_APP_4 -> saveHomeApp(appModel, 4)
            Constants.FLAG_SET_HOME_APP_5 -> saveHomeApp(appModel, 5)
            Constants.FLAG_SET_HOME_APP_6 -> saveHomeApp(appModel, 6)
            Constants.FLAG_SET_HOME_APP_7 -> saveHomeApp(appModel, 7)
            Constants.FLAG_SET_HOME_APP_8 -> saveHomeApp(appModel, 8)

            Constants.FLAG_SET_SWIPE_LEFT_APP -> saveSwipeApp(appModel, isLeft = true)
            Constants.FLAG_SET_SWIPE_RIGHT_APP -> saveSwipeApp(appModel, isLeft = false)
            Constants.FLAG_SET_CLOCK_APP -> saveClockApp(appModel)
            Constants.FLAG_SET_CALENDAR_APP -> saveCalendarApp(appModel)
            Constants.FLAG_SET_SCREEN_TIME_APP -> saveScreenTimeApp(appModel)
        }
    }

    internal fun isAppLocked(app: AppModel): Boolean = appLocks.isLocked(app)

    internal fun toggleAppLock(app: AppModel) {
        if (app !is AppModel.App || app.appPackage.isBlank()) return
        appLockRequests.value = AppLockRequest.Change(app, !isAppLocked(app))
    }

    private fun requestLaunch(app: AppModel) {
        if (app.appPackage.isBlank()) return
        if (isAppLocked(app)) appLockRequests.value = AppLockRequest.Launch(app)
        else launchSelectedApp(app)
    }

    internal fun finishAppLockRequest(request: AppLockRequest) {
        when (request) {
            is AppLockRequest.Launch -> launchSelectedApp(request.app)
            is AppLockRequest.Change -> {
                val saved = appLocks.setLocked(request.app, request.locked)
                appLockChanges.value = request.app
                appContext.showToast(when {
                    !saved -> R.string.app_lock_save_failed
                    request.locked -> R.string.app_lock_enabled
                    else -> R.string.app_lock_disabled
                })
            }
        }
    }

    private fun launchSelectedApp(app: AppModel) {
        when (app) {
            is AppModel.PinnedShortcut -> launchShortcut(app)
            is AppModel.App -> launchApp(app.appPackage, app.activityClassName, app.user)
            is AppModel.PrivateSpaceHeader -> Unit
        }
    }

    private fun launchShortcut(appModel: AppModel.PinnedShortcut) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) {
            appContext.showToast(appContext.getString(R.string.unable_to_open_shortcut))
            return
        }
        val launcher = appContext.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
        val query = LauncherApps.ShortcutQuery().apply {
            setPackage(appModel.appPackage)
            setQueryFlags(LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED)
        }
        try {
            val shortcut = launcher.getShortcuts(query, appModel.user)
                ?.find { it.id == appModel.shortcutId }
            if (shortcut == null) {
                appContext.showToast(appContext.getString(R.string.shortcut_not_found))
                return
            }
            launcher.startShortcut(shortcut, null, null)
        } catch (_: Exception) {
            appContext.showToast(appContext.getString(R.string.unable_to_open_shortcut))
        }
    }

    private fun saveHomeApp(appModel: AppModel, position: Int) {
        if (prefs.saveHomeSlot(appModel, position)) {
            refreshHome(false)
        }
    }

    private fun saveSwipeApp(appModel: AppModel, isLeft: Boolean) {
        if (prefs.saveSwipeSlot(appModel, isLeft)) {
            updateSwipeApps()
        }
    }

    private fun saveClockApp(appModel: AppModel) {
        if (appModel is AppModel.App) {
            prefs.clockAppPackage = appModel.appPackage
            prefs.clockAppUser = appModel.user.toString()
            prefs.clockAppClassName = appModel.activityClassName
        }
    }

    private fun saveCalendarApp(appModel: AppModel) {
        if (appModel is AppModel.App) {
            prefs.calendarAppPackage = appModel.appPackage
            prefs.calendarAppUser = appModel.user.toString()
            prefs.calendarAppClassName = appModel.activityClassName
        }
    }

    private fun saveScreenTimeApp(appModel: AppModel) {
        if (appModel is AppModel.App) {
            prefs.screenTimeAppPackage = appModel.appPackage
            prefs.screenTimeAppUser = appModel.user.toString()
            prefs.screenTimeAppClassName = appModel.activityClassName
        }
    }

    fun firstOpen(value: Boolean) {
        firstOpen.postValue(value)
    }

    fun refreshHome(appCountUpdated: Boolean) {
        refreshHome.value = appCountUpdated
    }

    fun toggleDateTime() {
        toggleDateTime.postValue(Unit)
    }

    private fun updateSwipeApps() {
        updateSwipeApps.postValue(Unit)
    }

    private fun launchApp(packageName: String, activityClassName: String?, userHandle: UserHandle) {
        val launcher = appContext.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
        val activityInfo = launcher.getActivityList(packageName, userHandle)

        val isActivityValid = activityClassName.isNullOrBlank().not()
                && activityInfo.any { it.componentName.className == activityClassName }

        val component = if (isActivityValid)
            ComponentName(packageName, activityClassName)
        else {
            when (activityInfo.size) {
                0 -> {
                    appContext.showToast(appContext.getString(R.string.app_not_found))
                    return
                }

                1 -> ComponentName(packageName, activityInfo[0].name)
                else -> ComponentName(packageName, activityInfo[activityInfo.size - 1].name)
            }.also { prefs.updateAppActivityClassName(packageName, it.className) }
        }

        try {
            launcher.startMainActivity(component, userHandle, null, null)
        } catch (e: SecurityException) {
            val currentUser = android.os.Process.myUserHandle()
            if (userHandle != currentUser && appLocks.isLocked(packageName, currentUser.toString())) {
                appContext.showToast(appContext.getString(R.string.unable_to_open_app))
                return
            }
            try {
                launcher.startMainActivity(component, currentUser, null, null)
            } catch (e: Exception) {
                appContext.showToast(appContext.getString(R.string.unable_to_open_app))
            }
        } catch (e: Exception) {
            appContext.showToast(appContext.getString(R.string.unable_to_open_app))
        }
    }

    fun getAppList() {
        viewModelScope.launch {
            val cached = loadAllApps(appContext, prefs)
            appList.value = cached.regularApps
            hiddenApps.value = cached.hiddenApps
            pickerAppList.value = mergeSortedApps(cached.regularApps, cached.hiddenApps)
        }
        getPrivateSpaceAppList()
    }

    fun getHiddenApps() {
        if (hiddenApps.value != null) return
        getAppList()
    }

    fun isOlauncherDefault() {
        isOlauncherDefault.value = isOlauncherDefault(appContext)
    }

    fun updateHomeAlignment(gravity: Int) {
        prefs.homeAlignment = gravity
        homeAppAlignment.value = prefs.homeAlignment
    }

    fun getTodaysScreenTime() {
        if (screenTimeJob?.isActive == true) return
        val now = System.currentTimeMillis()
        val shouldRefresh = shouldRefreshScreenTime(
            nowMillis = now,
            lastUpdatedMillis = prefs.screenTimeLastUpdated,
            hasCachedValue = screenTimeValue.value != null,
        )
        if (!shouldRefresh) return

        screenTimeJob = viewModelScope.launch(Dispatchers.IO) {
            val eventLogWrapper = EventLogWrapper(appContext)
            // Start of today in millis
            val calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val startTime = calendar.timeInMillis
            val endTime = System.currentTimeMillis()

            val timeSpent = eventLogWrapper.aggregateSimpleUsageStats(
                eventLogWrapper.aggregateForegroundStats(
                    eventLogWrapper.getForegroundStatsByTimestamps(startTime, endTime)
                )
            )
            val viewTimeSpent = appContext.formattedTimeSpent(timeSpent)
            screenTimeValue.postValue(viewTimeSpent)
            prefs.screenTimeLastUpdated = endTime
        }
    }

    fun getPrivateSpaceAppList() {
        viewModelScope.launch {
            val handle = getPrivateSpaceUserHandle(appContext)
            privateSpaceAvailable.value = handle != null
            if (handle != null) {
                privateSpaceLocked.value = isPrivateSpaceLocked(appContext, handle)
                privateSpaceApps.value = getPrivateSpaceApps(appContext, prefs)
            } else {
                privateSpaceLocked.value = true
                privateSpaceApps.value = emptyList()
            }
        }
    }

    fun openPrivateSpaceSettings() {
        isLaunchingExternalSettings = true
        try {
            val intent = Intent("android.settings.PRIVATE_SPACE_SETTINGS")
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            appContext.startActivity(intent)
        } catch (_: Exception) {
            try {
                val intent = Intent(android.provider.Settings.ACTION_SECURITY_SETTINGS)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                appContext.startActivity(intent)
            } catch (_: Exception) {
                isLaunchingExternalSettings = false
                appContext.showToast(appContext.getString(R.string.unable_to_open_app))
            }
        }
    }

    fun togglePrivateSpaceLock() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) return
        val handle = getPrivateSpaceUserHandle(appContext) ?: return
        try {
            isPrivateSpaceToggling = true
            val userManager = appContext.getSystemService(Context.USER_SERVICE) as UserManager
            val currentlyLocked = userManager.isQuietModeEnabled(handle)
            userManager.requestQuietModeEnabled(!currentlyLocked, handle)
        } catch (e: Exception) {
            isPrivateSpaceToggling = false
            e.printStackTrace()
        }
    }

    fun setDefaultClockApp() {
        viewModelScope.launch {
            try {
                Constants.CLOCK_APP_PACKAGES.firstOrNull { appContext.isPackageInstalled(it) }?.let { packageName ->
                    appContext.packageManager.getLaunchIntentForPackage(packageName)?.component?.className?.let {
                        prefs.clockAppPackage = packageName
                        prefs.clockAppClassName = it
                        prefs.clockAppUser = android.os.Process.myUserHandle().toString()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
