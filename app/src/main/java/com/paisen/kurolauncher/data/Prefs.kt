package com.paisen.kurolauncher.data

import android.content.Context
import android.content.SharedPreferences
import android.view.Gravity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

class Prefs(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PrefsKeys.PREFS_FILENAME, 0)

    private fun boolPref(key: String, default: Boolean) = object : ReadWriteProperty<Any?, Boolean> {
        override fun getValue(thisRef: Any?, property: KProperty<*>): Boolean = prefs.getBoolean(key, default)
        override fun setValue(thisRef: Any?, property: KProperty<*>, value: Boolean) = prefs.edit { putBoolean(key, value) }
    }

    private fun intPref(key: String, default: Int) = object : ReadWriteProperty<Any?, Int> {
        override fun getValue(thisRef: Any?, property: KProperty<*>): Int = prefs.getInt(key, default)
        override fun setValue(thisRef: Any?, property: KProperty<*>, value: Int) = prefs.edit { putInt(key, value) }
    }

    private fun longPref(key: String, default: Long) = object : ReadWriteProperty<Any?, Long> {
        override fun getValue(thisRef: Any?, property: KProperty<*>): Long = prefs.getLong(key, default)
        override fun setValue(thisRef: Any?, property: KProperty<*>, value: Long) = prefs.edit { putLong(key, value) }
    }

    private fun floatPref(key: String, default: Float) = object : ReadWriteProperty<Any?, Float> {
        override fun getValue(thisRef: Any?, property: KProperty<*>): Float = prefs.getFloat(key, default)
        override fun setValue(thisRef: Any?, property: KProperty<*>, value: Float) = prefs.edit { putFloat(key, value) }
    }

    private fun strPref(key: String, default: String = "") = object : ReadWriteProperty<Any?, String> {
        override fun getValue(thisRef: Any?, property: KProperty<*>): String = prefs.getString(key, default).toString()
        override fun setValue(thisRef: Any?, property: KProperty<*>, value: String) = prefs.edit { putString(key, value) }
    }

    private fun nullableStrPref(key: String) = object : ReadWriteProperty<Any?, String?> {
        override fun getValue(thisRef: Any?, property: KProperty<*>): String? = prefs.getString(key, "").toString()
        override fun setValue(thisRef: Any?, property: KProperty<*>, value: String?) = prefs.edit { putString(key, value) }
    }

    var firstOpen by boolPref(PrefsKeys.FIRST_OPEN, true)
    var firstOpenTime by longPref(PrefsKeys.FIRST_OPEN_TIME, 0L)
    var firstSettingsOpen by boolPref(PrefsKeys.FIRST_SETTINGS_OPEN, true)
    var firstHide by boolPref(PrefsKeys.FIRST_HIDE, true)
    var userState by strPref(PrefsKeys.USER_STATE, Constants.UserState.START)
    var lockModeOn by boolPref(PrefsKeys.LOCK_MODE, false)
    var autoShowKeyboard by boolPref(PrefsKeys.AUTO_SHOW_KEYBOARD, true)
    var keyboardMessageShown by boolPref(PrefsKeys.KEYBOARD_MESSAGE, false)
    var dailyWallpaper by boolPref(PrefsKeys.DAILY_WALLPAPER, false)
    var dailyWallpaperUrl by strPref(PrefsKeys.DAILY_WALLPAPER_URL)
    var galleryWallpaperSet by boolPref(PrefsKeys.GALLERY_WALLPAPER_SET, false)
    var homeAppsNum by intPref(PrefsKeys.HOME_APPS_NUM, 4)
    var homeAlignment by intPref(PrefsKeys.HOME_ALIGNMENT, Gravity.START)
    var homeBottomAlignment by boolPref(PrefsKeys.HOME_BOTTOM_ALIGNMENT, false)
    var appLabelAlignment by intPref(PrefsKeys.APP_LABEL_ALIGNMENT, Gravity.START)
    var showStatusBar by boolPref(PrefsKeys.STATUS_BAR, false)
    var dateTimeVisibility by intPref(PrefsKeys.DATE_TIME_VISIBILITY, Constants.DateTime.ON)
    var swipeLeftEnabled by boolPref(PrefsKeys.SWIPE_LEFT_ENABLED, true)
    var swipeRightEnabled by boolPref(PrefsKeys.SWIPE_RIGHT_ENABLED, true)
    var textSizeScale by floatPref(PrefsKeys.TEXT_SIZE_SCALE, 1.0f)
    var boldFont by boolPref(PrefsKeys.BOLD_FONT, true)
    var textCase by intPref(PrefsKeys.TEXT_CASE, Constants.TextCase.DEFAULT)
    var hapticFeedback by boolPref(PrefsKeys.HAPTIC_FEEDBACK, true)
    var biometricHiddenApps by boolPref(PrefsKeys.BIOMETRIC_HIDDEN_APPS, true)
    var proMessageShown by boolPref(PrefsKeys.PRO_MESSAGE_SHOWN, false)
    var hideSetDefaultLauncher by boolPref(PrefsKeys.HIDE_SET_DEFAULT_LAUNCHER, false)
    var screenTimeLastUpdated by longPref(PrefsKeys.SCREEN_TIME_LAST_UPDATED, 0L)
    var launcherRestartTimestamp by longPref(PrefsKeys.LAUNCHER_RESTART_TIMESTAMP, 0L)
    var shownOnDayOfYear by intPref(PrefsKeys.SHOWN_ON_DAY_OF_YEAR, 0)
    var hiddenAppsUpdated by boolPref(PrefsKeys.HIDDEN_APPS_UPDATED, false)
    var toShowHintCounter by intPref(PrefsKeys.SHOW_HINT_COUNTER, 1)
    var aboutClicked by boolPref(PrefsKeys.ABOUT_CLICKED, false)
    var rateClicked by boolPref(PrefsKeys.RATE_CLICKED, false)
    var wallpaperMsgShown by boolPref(PrefsKeys.WALLPAPER_MSG_SHOWN, false)
    var shareShownTime by longPref(PrefsKeys.SHARE_SHOWN_TIME, 0L)

    var appTheme: Int
        get() = AppCompatDelegate.MODE_NIGHT_YES
        set(_) = prefs.edit { putInt(PrefsKeys.APP_THEME, AppCompatDelegate.MODE_NIGHT_YES) }

    var textTone: Int
        get() = when (val value = prefs.getInt(PrefsKeys.TEXT_TONE, Constants.TextTone.DEFAULT)) {
            0, 85 -> Constants.TextTone.TONE_90
            1, 100 -> Constants.TextTone.TONE_100
            2, 65, 60 -> Constants.TextTone.TONE_60
            50, 70, 80, 90 -> value
            else -> Constants.TextTone.DEFAULT
        }
        set(value) = prefs.edit { putInt(PrefsKeys.TEXT_TONE, value) }

    var hiddenApps: MutableSet<String>
        get() = prefs.getStringSet(PrefsKeys.HIDDEN_APPS, mutableSetOf()) as MutableSet<String>
        set(value) = prefs.edit { putStringSet(PrefsKeys.HIDDEN_APPS, value) }

    var appName1 by strPref(PrefsKeys.APP_NAME_1)
    var appName2 by strPref(PrefsKeys.APP_NAME_2)
    var appName3 by strPref(PrefsKeys.APP_NAME_3)
    var appName4 by strPref(PrefsKeys.APP_NAME_4)
    var appName5 by strPref(PrefsKeys.APP_NAME_5)
    var appName6 by strPref(PrefsKeys.APP_NAME_6)
    var appName7 by strPref(PrefsKeys.APP_NAME_7)
    var appName8 by strPref(PrefsKeys.APP_NAME_8)

    var appPackage1 by strPref(PrefsKeys.APP_PACKAGE_1)
    var appPackage2 by strPref(PrefsKeys.APP_PACKAGE_2)
    var appPackage3 by strPref(PrefsKeys.APP_PACKAGE_3)
    var appPackage4 by strPref(PrefsKeys.APP_PACKAGE_4)
    var appPackage5 by strPref(PrefsKeys.APP_PACKAGE_5)
    var appPackage6 by strPref(PrefsKeys.APP_PACKAGE_6)
    var appPackage7 by strPref(PrefsKeys.APP_PACKAGE_7)
    var appPackage8 by strPref(PrefsKeys.APP_PACKAGE_8)

    var appActivityClassName1 by nullableStrPref(PrefsKeys.APP_ACTIVITY_CLASS_NAME_1)
    var appActivityClassName2 by nullableStrPref(PrefsKeys.APP_ACTIVITY_CLASS_NAME_2)
    var appActivityClassName3 by nullableStrPref(PrefsKeys.APP_ACTIVITY_CLASS_NAME_3)
    var appActivityClassName4 by nullableStrPref(PrefsKeys.APP_ACTIVITY_CLASS_NAME_4)
    var appActivityClassName5 by nullableStrPref(PrefsKeys.APP_ACTIVITY_CLASS_NAME_5)
    var appActivityClassName6 by nullableStrPref(PrefsKeys.APP_ACTIVITY_CLASS_NAME_6)
    var appActivityClassName7 by nullableStrPref(PrefsKeys.APP_ACTIVITY_CLASS_NAME_7)
    var appActivityClassName8 by nullableStrPref(PrefsKeys.APP_ACTIVITY_CLASS_NAME_8)

    var appUser1 by strPref(PrefsKeys.APP_USER_1)
    var appUser2 by strPref(PrefsKeys.APP_USER_2)
    var appUser3 by strPref(PrefsKeys.APP_USER_3)
    var appUser4 by strPref(PrefsKeys.APP_USER_4)
    var appUser5 by strPref(PrefsKeys.APP_USER_5)
    var appUser6 by strPref(PrefsKeys.APP_USER_6)
    var appUser7 by strPref(PrefsKeys.APP_USER_7)
    var appUser8 by strPref(PrefsKeys.APP_USER_8)

    var appNameSwipeLeft by strPref(PrefsKeys.APP_NAME_SWIPE_LEFT, "Camera")
    var appNameSwipeRight by strPref(PrefsKeys.APP_NAME_SWIPE_RIGHT, "Phone")
    var appPackageSwipeLeft by strPref(PrefsKeys.APP_PACKAGE_SWIPE_LEFT)
    var appActivityClassNameSwipeLeft by nullableStrPref(PrefsKeys.APP_ACTIVITY_CLASS_NAME_SWIPE_LEFT)
    var appPackageSwipeRight by strPref(PrefsKeys.APP_PACKAGE_SWIPE_RIGHT)
    var appActivityClassNameRight by nullableStrPref(PrefsKeys.APP_ACTIVITY_CLASS_NAME_SWIPE_RIGHT)
    var appUserSwipeLeft by strPref(PrefsKeys.APP_USER_SWIPE_LEFT)
    var appUserSwipeRight by strPref(PrefsKeys.APP_USER_SWIPE_RIGHT)

    var clockAppPackage by strPref(PrefsKeys.CLOCK_APP_PACKAGE)
    var clockAppUser by strPref(PrefsKeys.CLOCK_APP_USER)
    var clockAppClassName by nullableStrPref(PrefsKeys.CLOCK_APP_CLASS_NAME)
    var calendarAppPackage by strPref(PrefsKeys.CALENDAR_APP_PACKAGE)
    var calendarAppUser by strPref(PrefsKeys.CALENDAR_APP_USER)
    var calendarAppClassName by nullableStrPref(PrefsKeys.CALENDAR_APP_CLASS_NAME)
    var screenTimeAppPackage by strPref(PrefsKeys.SCREEN_TIME_APP_PACKAGE)
    var screenTimeAppUser by strPref(PrefsKeys.SCREEN_TIME_APP_USER)
    var screenTimeAppClassName by nullableStrPref(PrefsKeys.SCREEN_TIME_APP_CLASS_NAME)

    var isShortcut1 by boolPref(PrefsKeys.IS_SHORTCUT_1, false)
    var shortcutId1 by strPref(PrefsKeys.SHORTCUT_ID_1)
    var isShortcut2 by boolPref(PrefsKeys.IS_SHORTCUT_2, false)
    var shortcutId2 by strPref(PrefsKeys.SHORTCUT_ID_2)
    var isShortcut3 by boolPref(PrefsKeys.IS_SHORTCUT_3, false)
    var shortcutId3 by strPref(PrefsKeys.SHORTCUT_ID_3)
    var isShortcut4 by boolPref(PrefsKeys.IS_SHORTCUT_4, false)
    var shortcutId4 by strPref(PrefsKeys.SHORTCUT_ID_4)
    var isShortcut5 by boolPref(PrefsKeys.IS_SHORTCUT_5, false)
    var shortcutId5 by strPref(PrefsKeys.SHORTCUT_ID_5)
    var isShortcut6 by boolPref(PrefsKeys.IS_SHORTCUT_6, false)
    var shortcutId6 by strPref(PrefsKeys.SHORTCUT_ID_6)
    var isShortcut7 by boolPref(PrefsKeys.IS_SHORTCUT_7, false)
    var shortcutId7 by strPref(PrefsKeys.SHORTCUT_ID_7)
    var isShortcut8 by boolPref(PrefsKeys.IS_SHORTCUT_8, false)
    var shortcutId8 by strPref(PrefsKeys.SHORTCUT_ID_8)

    var shortcutIdSwipeLeft by strPref(PrefsKeys.SHORTCUT_ID_SWIPE_LEFT)
    var isShortcutSwipeLeft by boolPref(PrefsKeys.IS_SHORTCUT_SWIPE_LEFT, false)
    var shortcutIdSwipeRight by strPref(PrefsKeys.SHORTCUT_ID_SWIPE_RIGHT)
    var isShortcutSwipeRight by boolPref(PrefsKeys.IS_SHORTCUT_SWIPE_RIGHT, false)

    fun getAppName(location: Int): String =
        PrefsKeys.appNameKey(location)?.let { prefs.getString(it, "").toString() }.orEmpty()

    fun getAppPackage(location: Int): String =
        PrefsKeys.appPackageKey(location)?.let { prefs.getString(it, "").toString() }.orEmpty()

    fun getAppActivityClassName(location: Int): String =
        PrefsKeys.appActivityKey(location)?.let { prefs.getString(it, "").toString() }.orEmpty()

    fun getAppUser(location: Int): String =
        PrefsKeys.appUserKey(location)?.let { prefs.getString(it, "").toString() }.orEmpty()

    fun getShortcutId(location: Int): String =
        PrefsKeys.shortcutIdKey(location)?.let { prefs.getString(it, "").toString() }.orEmpty()

    fun getIsShortcut(location: Int): Boolean =
        PrefsKeys.isShortcutKey(location)?.let { prefs.getBoolean(it, false) } ?: false

    fun setAppActivityClassName(location: Int, activityClassName: String) {
        PrefsKeys.appActivityKey(location)?.let { key ->
            prefs.edit { putString(key, activityClassName) }
        }
    }

    internal fun clearHomeSlot(location: Int) {
        val nameKey = PrefsKeys.appNameKey(location) ?: return
        val pkgKey = PrefsKeys.appPackageKey(location) ?: return
        prefs.edit {
            putString(nameKey, "")
            putString(pkgKey, "")
        }
    }

    internal fun setHomeSlot(
        location: Int,
        name: String,
        pkg: String,
        user: String,
        activity: String?,
        isShortcut: Boolean,
        shortcutId: String,
    ) {
        val nameKey = PrefsKeys.appNameKey(location) ?: return
        val pkgKey = PrefsKeys.appPackageKey(location) ?: return
        val userKey = PrefsKeys.appUserKey(location) ?: return
        val activityKey = PrefsKeys.appActivityKey(location) ?: return
        val shortcutFlagKey = PrefsKeys.isShortcutKey(location) ?: return
        val shortcutIdKey = PrefsKeys.shortcutIdKey(location) ?: return
        prefs.edit {
            putString(nameKey, name)
            putString(pkgKey, pkg)
            putString(userKey, user)
            putString(activityKey, activity)
            putBoolean(shortcutFlagKey, isShortcut)
            putString(shortcutIdKey, shortcutId)
        }
    }

    fun updateAppActivityClassName(packageName: String, activityClassName: String) {
        for (i in 1..8) {
            if (getAppPackage(i) == packageName) setAppActivityClassName(i, activityClassName)
        }
        if (clockAppPackage == packageName) clockAppClassName = activityClassName
        if (calendarAppPackage == packageName) calendarAppClassName = activityClassName
        if (screenTimeAppPackage == packageName) screenTimeAppClassName = activityClassName
        if (appPackageSwipeLeft == packageName) appActivityClassNameSwipeLeft = activityClassName
        if (appPackageSwipeRight == packageName) appActivityClassNameRight = activityClassName
    }

    fun getAppRenameLabel(appPackage: String): String = prefs.getString(appPackage, "").toString()

    fun setAppRenameLabel(appPackage: String, renameLabel: String) = prefs.edit { putString(appPackage, renameLabel) }
}
