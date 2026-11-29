package com.keelim.nandadiagnosis.di

import com.keelim.common.platform.appshell.AppShellPresentation
import com.keelim.common.platform.appshell.AppShellState
import com.keelim.common.platform.appshell.resolveAppShellPresentation
import com.keelim.common.platform.privacy.AuthenticationResult
import com.keelim.common.platform.privacy.PrivacySettings
import com.keelim.common.platform.privacy.PrivacyState
import com.keelim.testing.platform.FakeTimeProvider
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.time.Duration
import java.time.Instant
import java.time.ZoneId

class NandaAppLockTest : FunSpec({
    test("a fresh process with app lock enabled requires successful authentication") {
        val time = FakeTimeProvider(Instant.EPOCH, ZoneId.of("UTC"))
        val controller = NandaPlatformModule.providePrivacyController(time)
        val settings = PrivacySettings.Disabled.copy(
            appLockEnabled = true,
            autoLockTimeout = Duration.ofMinutes(5),
        )

        controller.onForegrounded(settings)
        controller.onAuthenticationResult(AuthenticationResult.Cancelled)
        resolveAppShellPresentation(
            AppShellState(), PrivacyState(settings, controller.isUnlocked.value), isForeground = true,
        ) shouldBe AppShellPresentation.LOCKED

        controller.onAuthenticationResult(AuthenticationResult.Success)
        resolveAppShellPresentation(
            AppShellState(), PrivacyState(settings, controller.isUnlocked.value), isForeground = true,
        ) shouldBe AppShellPresentation.CONTENT

        controller.onBackgrounded(settings)
        time.advanceBy(Duration.ofMinutes(5))
        controller.onForegrounded(settings)
        controller.isUnlocked.value shouldBe false
    }
})
