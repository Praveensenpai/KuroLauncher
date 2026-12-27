package com.paisen.kurolauncher

import com.paisen.kurolauncher.data.AppModel
import com.paisen.kurolauncher.data.Prefs

internal fun Prefs.saveHomeSlot(appModel: AppModel, position: Int): Boolean {
    return when (appModel) {
        is AppModel.PrivateSpaceHeader -> false
        is AppModel.App -> {
            setHomeSlot(
                location = position,
                name = appModel.appLabel,
                pkg = appModel.appPackage,
                user = appModel.user.toString(),
                activity = appModel.activityClassName,
                isShortcut = false,
                shortcutId = "",
            )
            true
        }

        is AppModel.PinnedShortcut -> {
            setHomeSlot(
                location = position,
                name = appModel.appLabel,
                pkg = appModel.appPackage,
                user = appModel.user.toString(),
                activity = null,
                isShortcut = true,
                shortcutId = appModel.shortcutId,
            )
            true
        }
    }
}

internal fun Prefs.saveSwipeSlot(appModel: AppModel, isLeft: Boolean): Boolean {
    val (name, pkg, user, activity, isShortcut, shortcutId) = when (appModel) {
        is AppModel.PrivateSpaceHeader -> return false
        is AppModel.App -> SwipeSlotData(
            appModel.appLabel,
            appModel.appPackage,
            appModel.user.toString(),
            appModel.activityClassName,
            false,
            "",
        )

        is AppModel.PinnedShortcut -> SwipeSlotData(
            appModel.appLabel,
            appModel.appPackage,
            appModel.user.toString(),
            null,
            true,
            appModel.shortcutId,
        )
    }

    if (isLeft) {
        appNameSwipeLeft = name
        appPackageSwipeLeft = pkg
        appUserSwipeLeft = user
        appActivityClassNameSwipeLeft = activity
        isShortcutSwipeLeft = isShortcut
        shortcutIdSwipeLeft = shortcutId
    } else {
        appNameSwipeRight = name
        appPackageSwipeRight = pkg
        appUserSwipeRight = user
        appActivityClassNameRight = activity
        isShortcutSwipeRight = isShortcut
        shortcutIdSwipeRight = shortcutId
    }
    return true
}

private data class SwipeSlotData(
    val name: String,
    val pkg: String,
    val user: String,
    val activity: String?,
    val isShortcut: Boolean,
    val shortcutId: String,
)
