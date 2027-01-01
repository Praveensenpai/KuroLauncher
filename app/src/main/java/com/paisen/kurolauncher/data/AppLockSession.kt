package com.paisen.kurolauncher.data

/** One authentication request at a time; cancelled requests stay busy until the prompt terminates. */
internal class AppLockSession {
    var isBusy: Boolean = false
        private set
    var isCancelled: Boolean = false
        private set
    private var action: (() -> Unit)? = null

    fun begin(onApproved: () -> Unit): Boolean {
        if (isBusy) return false
        isBusy = true
        isCancelled = false
        action = onApproved
        return true
    }

    fun cancel() {
        if (!isBusy) return
        isCancelled = true
        action = null
    }

    fun finish(approved: Boolean) {
        val next = if (approved && !isCancelled) action else null
        isBusy = false
        isCancelled = false
        action = null
        next?.invoke()
    }
}
