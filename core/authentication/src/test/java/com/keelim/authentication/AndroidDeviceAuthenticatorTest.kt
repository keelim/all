package com.keelim.authentication

import android.os.Build
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class AndroidDeviceAuthenticatorTest : FunSpec({
    test("Android 9 and 10 use strong biometrics") {
        allowedAuthenticators(Build.VERSION_CODES.P) shouldBe BIOMETRIC_STRONG
        allowedAuthenticators(Build.VERSION_CODES.Q) shouldBe BIOMETRIC_STRONG
    }

    test("AndroidX allows the strong biometric and device screen lock combination on other supported versions") {
        val combined = BIOMETRIC_STRONG or DEVICE_CREDENTIAL
        allowedAuthenticators(Build.VERSION_CODES.O) shouldBe combined
        allowedAuthenticators(Build.VERSION_CODES.O_MR1) shouldBe combined
        allowedAuthenticators(Build.VERSION_CODES.R) shouldBe combined
    }
})
