package com.keelim.authentication

import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.fragment.app.FragmentActivity
import com.keelim.common.platform.privacy.AuthenticationError
import com.keelim.common.platform.privacy.AuthenticationResult
import com.keelim.common.platform.privacy.PrivacyAuthenticator
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext

class AndroidDeviceAuthenticator(
    private val activity: FragmentActivity,
    private val title: String,
    private val subtitle: String,
) : PrivacyAuthenticator {
    private val authenticators = allowedAuthenticators(Build.VERSION.SDK_INT)
    private val authenticationRequest = Mutex()

    val allowsDeviceCredential: Boolean = authenticators and DEVICE_CREDENTIAL != 0

    fun isAvailable(): Boolean =
        BiometricManager.from(activity).canAuthenticate(authenticators) == BiometricManager.BIOMETRIC_SUCCESS

    override suspend fun authenticate(): AuthenticationResult = withContext(Dispatchers.Main.immediate) {
        if (activity.isFinishing || activity.isDestroyed || activity.supportFragmentManager.isStateSaved) {
            return@withContext AuthenticationResult.Cancelled
        }
        if (!authenticationRequest.tryLock()) return@withContext AuthenticationResult.Cancelled

        try {
            if (isAvailable()) showPrompt() else AuthenticationResult.NotAvailable
        } finally {
            authenticationRequest.unlock()
        }
    }

    private suspend fun showPrompt(): AuthenticationResult = suspendCancellableCoroutine { continuation ->
        val prompt = BiometricPrompt(
            activity,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    if (continuation.isActive) continuation.resume(AuthenticationResult.Success)
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    if (!continuation.isActive) return
                    val result = when (errorCode) {
                        BiometricPrompt.ERROR_CANCELED,
                        BiometricPrompt.ERROR_NEGATIVE_BUTTON,
                        BiometricPrompt.ERROR_USER_CANCELED,
                        -> AuthenticationResult.Cancelled

                        BiometricPrompt.ERROR_HW_NOT_PRESENT,
                        BiometricPrompt.ERROR_HW_UNAVAILABLE,
                        BiometricPrompt.ERROR_NO_BIOMETRICS,
                        BiometricPrompt.ERROR_NO_DEVICE_CREDENTIAL,
                        -> AuthenticationResult.NotAvailable

                        else -> AuthenticationResult.Error(AuthenticationError.UNKNOWN)
                    }
                    continuation.resume(result)
                }
            },
        )
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setAllowedAuthenticators(authenticators)
        if (!allowsDeviceCredential) {
            promptInfo.setNegativeButtonText(activity.getString(android.R.string.cancel))
        }
        continuation.invokeOnCancellation { activity.runOnUiThread { prompt.cancelAuthentication() } }
        prompt.authenticate(promptInfo.build())
    }
}

internal fun allowedAuthenticators(sdkInt: Int): Int =
    if (sdkInt in Build.VERSION_CODES.P..Build.VERSION_CODES.Q) {
        BIOMETRIC_STRONG
    } else {
        BIOMETRIC_STRONG or DEVICE_CREDENTIAL
    }
