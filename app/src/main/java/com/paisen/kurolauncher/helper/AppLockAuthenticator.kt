package com.paisen.kurolauncher.helper

import android.app.KeyguardManager
import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.paisen.kurolauncher.R
import com.paisen.kurolauncher.data.AppLockSession

internal class AppLockAuthenticator(
    private val activity: FragmentActivity,
) {
    private val session = AppLockSession()
    val isAuthenticating: Boolean get() = session.isBusy
    private val prompt = BiometricPrompt(activity, ContextCompat.getMainExecutor(activity),
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                session.finish(approved = true)
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                if (!session.isCancelled && errorCode != BiometricPrompt.ERROR_USER_CANCELED &&
                    errorCode != BiometricPrompt.ERROR_CANCELED) {
                    activity.showToast(errString.toString())
                }
                session.finish(approved = false)
            }
        })

    fun authenticate(title: String, action: () -> Unit) {
        if (session.isBusy) return
        val keyguard = activity.getSystemService(KeyguardManager::class.java)
        if (keyguard?.isDeviceSecure != true) {
            activity.showToast(activity.getString(R.string.app_lock_requires_screen_lock))
            return
        }
        val biometric = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R)
            BiometricManager.Authenticators.BIOMETRIC_STRONG
        else BiometricManager.Authenticators.BIOMETRIC_WEAK
        val allowed = biometric or BiometricManager.Authenticators.DEVICE_CREDENTIAL
        if (!session.begin(action)) return
        try {
            val info = BiometricPrompt.PromptInfo.Builder()
                .setTitle(title)
                .setAllowedAuthenticators(allowed)
                .build()
            prompt.authenticate(info)
        } catch (_: IllegalArgumentException) {
            session.finish(approved = false)
            activity.showToast(R.string.app_lock_auth_unavailable)
        } catch (_: IllegalStateException) {
            session.finish(approved = false)
            activity.showToast(R.string.app_lock_auth_unavailable)
        }
    }

    fun cancel() {
        if (!session.isBusy) return
        session.cancel()
        prompt.cancelAuthentication()
    }
}
