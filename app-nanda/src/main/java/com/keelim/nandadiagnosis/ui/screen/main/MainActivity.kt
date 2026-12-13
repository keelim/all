package com.keelim.nandadiagnosis.ui.screen.main

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.keelim.authentication.AndroidDeviceAuthenticator
import com.keelim.common.platform.appshell.AppBlockingError
import com.keelim.common.platform.appshell.AppShellState
import com.keelim.common.platform.privacy.AuthenticationResult
import com.keelim.common.platform.privacy.PrivacyController
import com.keelim.common.platform.privacy.PrivacySettings
import com.keelim.common.platform.privacy.PrivacySettingsRepository
import com.keelim.common.platform.privacy.PrivacyState
import com.keelim.composeutil.component.appshell.KeelimAppShell
import com.keelim.nandadiagnosis.R
import com.keelim.nandadiagnosis.ui.theme.NandaTheme
import com.keelim.nandadiagnosis.wellness.ads.WellnessConsentAdsController
import com.keelim.nandadiagnosis.wellness.ui.WellnessRoute
import dagger.hilt.android.AndroidEntryPoint
import jakarta.inject.Inject
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private val loadingPrivacySettings = PrivacySettings.Disabled.copy(
    obscureRecentApps = true,
    blockScreenshots = true,
)

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    @Inject lateinit var privacySettingsRepository: PrivacySettingsRepository
    @Inject lateinit var privacyController: PrivacyController
    private lateinit var adsController: WellnessConsentAdsController
    private lateinit var privacySettings: StateFlow<PrivacySettings?>
    private val privacySettingsReadFailed = MutableStateFlow(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        adsController = WellnessConsentAdsController(this)
        adsController.requestConsent()
        val authenticator = AndroidDeviceAuthenticator(
            activity = this,
            title = getString(R.string.platform_unlock_title),
            subtitle = getString(R.string.platform_unlock_subtitle),
        )
        privacySettings = privacySettingsRepository.observe()
            .onEach { settings ->
                if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                    privacyController.onForegrounded(settings)
                }
            }
            .catch { error ->
                if (error !is IOException) throw error
                privacySettingsReadFailed.value = true
            }
            .stateIn(lifecycleScope, SharingStarted.Eagerly, initialValue = null)

        setContent {
            val storedSettings by privacySettings.collectAsStateWithLifecycle()
            val settings = storedSettings ?: loadingPrivacySettings
            val settingsReadFailed by privacySettingsReadFailed.collectAsStateWithLifecycle()
            val isUnlocked by privacyController.isUnlocked.collectAsStateWithLifecycle()
            val adsState by adsController.state.collectAsStateWithLifecycle()
            val snackbarHostState = remember { SnackbarHostState() }
            NandaTheme {
                KeelimAppShell(
                    appState = AppShellState(
                        isReady = storedSettings != null,
                        blockingError = if (settingsReadFailed) {
                            AppBlockingError(getString(R.string.platform_privacy_settings_unavailable))
                        } else {
                            null
                        },
                    ),
                    privacyState = PrivacyState(settings, isUnlocked),
                    snackbarHostState = snackbarHostState,
                    onUnlockRequest = {
                        lifecycleScope.launch {
                            when (val result = authenticator.authenticate()) {
                                AuthenticationResult.Success -> privacyController.onAuthenticationResult(result)
                                AuthenticationResult.Cancelled -> Unit
                                AuthenticationResult.NotAvailable -> snackbarHostState.showSnackbar(
                                    authenticationSetupMessage(authenticator),
                                )
                                is AuthenticationResult.Error -> snackbarHostState.showSnackbar(
                                    getString(R.string.platform_unlock_failed),
                                )
                            }
                        }
                    },
                ) {
                    WellnessRoute(
                        canLoadAd = adsState.canRequestAds,
                        privacyOptionsRequired = adsState.privacyOptionsRequired,
                        onOpenAdPrivacyOptions = adsController::showPrivacyOptions,
                        privacySettings = settings,
                        onUpdatePrivacySettings = { updated ->
                            lifecycleScope.launch {
                                val enablingLock = updated.appLockEnabled && !settings.appLockEnabled
                                if (enablingLock && !authenticator.isAvailable()) {
                                    snackbarHostState.showSnackbar(authenticationSetupMessage(authenticator))
                                } else {
                                    privacySettingsRepository.update(updated)
                                }
                            }
                        },
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        privacySettings.value?.let(privacyController::onForegrounded)
    }

    override fun onStop() {
        privacySettings.value?.let(privacyController::onBackgrounded)
        super.onStop()
    }

    private fun authenticationSetupMessage(authenticator: AndroidDeviceAuthenticator): String =
        getString(
            if (authenticator.allowsDeviceCredential) R.string.platform_unlock_setup_device
            else R.string.platform_unlock_setup_biometrics,
        )
}
