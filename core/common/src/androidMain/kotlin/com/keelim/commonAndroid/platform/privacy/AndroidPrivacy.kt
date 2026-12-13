package com.keelim.commonAndroid.platform.privacy

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.keelim.common.platform.privacy.PrivacySettings
import com.keelim.common.platform.privacy.PrivacySettingsRepository
import java.time.Duration
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.platformPrivacyDataStore by preferencesDataStore("platform_privacy_settings")

class DataStorePrivacySettingsRepository(
    context: Context,
    private val defaults: PrivacySettings,
) : PrivacySettingsRepository {
    private val dataStore = context.platformPrivacyDataStore

    override fun observe(): Flow<PrivacySettings> = dataStore.data.map { preferences ->
        PrivacySettings(
            appLockEnabled = preferences[APP_LOCK] ?: defaults.appLockEnabled,
            obscureRecentApps = preferences[OBSCURE_RECENTS] ?: defaults.obscureRecentApps,
            blockScreenshots = preferences[BLOCK_SCREENSHOTS] ?: defaults.blockScreenshots,
            autoLockTimeout = Duration.ofMillis(
                preferences[AUTO_LOCK_TIMEOUT] ?: defaults.autoLockTimeout.toMillis(),
            ),
        )
    }

    override suspend fun update(settings: PrivacySettings) {
        dataStore.edit { preferences ->
            preferences[APP_LOCK] = settings.appLockEnabled
            preferences[OBSCURE_RECENTS] = settings.obscureRecentApps
            preferences[BLOCK_SCREENSHOTS] = settings.blockScreenshots
            preferences[AUTO_LOCK_TIMEOUT] = settings.autoLockTimeout.toMillis()
        }
    }

    private companion object {
        val APP_LOCK = booleanPreferencesKey("app_lock_enabled")
        val OBSCURE_RECENTS = booleanPreferencesKey("obscure_recent_apps")
        val BLOCK_SCREENSHOTS = booleanPreferencesKey("block_screenshots")
        val AUTO_LOCK_TIMEOUT = longPreferencesKey("auto_lock_timeout_ms")
    }
}
