package com.paisen.kurolauncher.data

internal sealed interface AppLockRequest {
    val app: AppModel

    data class Launch(override val app: AppModel) : AppLockRequest
    data class Change(override val app: AppModel, val locked: Boolean) : AppLockRequest
}
