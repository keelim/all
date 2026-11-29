package com.keelim.composeutil.ui.theme

import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import com.keelim.core.designsystem.theme.KeelimDesignSystemTheme

@Composable
fun KeelimTheme(
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val activity = LocalActivity.current
    val context = LocalContext.current

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = activity?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDarkTheme
        }
    }

    if (!view.isInEditMode && activity != null) {
        val lifecycle = LocalLifecycleOwner.current.lifecycle
        val launcher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartIntentSenderForResult(),
            onResult = {},
        )

        LifecycleEventEffect(event = Lifecycle.Event.ON_RESUME) {
            val updateManager = AppUpdateManagerFactory.create(context)
            val updateOptions = AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE)
                .setAllowAssetPackDeletion(true)
                .build()

            updateManager.appUpdateInfo.addOnSuccessListener(activity) { info ->
                if (lifecycle.currentState != Lifecycle.State.RESUMED) return@addOnSuccessListener

                val shouldStartUpdate = when (info.updateAvailability()) {
                    UpdateAvailability.UPDATE_AVAILABLE -> info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
                    UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> true
                    else -> false
                }
                if (shouldStartUpdate) {
                    updateManager.startUpdateFlowForResult(info, launcher, updateOptions)
                }
            }
        }
    }

    KeelimDesignSystemTheme(isDarkTheme = isDarkTheme) {
        content()
    }
}
