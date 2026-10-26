package com.nocomment.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.nocomment.engine.AppBlockRules
import com.nocomment.engine.RuleEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "nocomment_settings")
private val PAUSE_UNTIL = longPreferencesKey("pause_until_epoch_ms")

class SettingsRepository(private val context: Context) {

    @Volatile
    private var pauseUntilCached: Long = runBlocking {
        context.dataStore.data.first()[PAUSE_UNTIL] ?: 0L
    }

    suspend fun setFeatureEnabled(appId: String, featureId: String, enabled: Boolean) {
        val key = booleanPreferencesKey(RuleEngine.featureKey(appId, featureId))
        context.dataStore.edit { prefs -> prefs[key] = enabled }
    }

    suspend fun pauseFor(durationMs: Long) {
        setPauseUntil(System.currentTimeMillis() + durationMs)
    }

    suspend fun clearPause() {
        setPauseUntil(0L)
    }

    fun isPaused(): Boolean = pauseUntilCached > System.currentTimeMillis()

    fun pauseUntilFlow(): Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[PAUSE_UNTIL] ?: 0L
    }

    private suspend fun setPauseUntil(untilMs: Long) {
        val value = untilMs.coerceAtLeast(0L)
        pauseUntilCached = value
        context.dataStore.edit { prefs ->
            if (value == 0L) prefs.remove(PAUSE_UNTIL) else prefs[PAUSE_UNTIL] = value
        }
    }

    fun getEnabledFeaturesSnapshot(): Map<String, Boolean> = runBlocking {
        context.dataStore.data.first().asMap().mapNotNull { (key, value) ->
            if (value !is Boolean) return@mapNotNull null
            key.name to value
        }.toMap()
    }

    fun buildFeatureStates(apps: List<AppBlockRules>): Flow<List<FeatureUiState>> {
        return context.dataStore.data.map { prefs ->
            apps.flatMap { app ->
                app.features.map { feature ->
                    val key = RuleEngine.featureKey(app.id, feature.id)
                    FeatureUiState(
                        appId = app.id,
                        appName = app.name,
                        featureId = feature.id,
                        featureName = feature.name,
                        enabled = prefs[booleanPreferencesKey(key)] ?: feature.defaultEnabled,
                    )
                }
            }
        }
    }
}

data class FeatureUiState(
    val appId: String,
    val appName: String,
    val featureId: String,
    val featureName: String,
    val enabled: Boolean,
)

data class AppUiState(
    val appId: String,
    val appName: String,
    val installedPackageName: String?,
    val features: List<FeatureUiState>,
) {
    val installed: Boolean get() = installedPackageName != null
    val blockingEnabled: Boolean get() = features.any { it.enabled }
}

fun buildAppUiStates(
    apps: List<AppBlockRules>,
    features: List<FeatureUiState>,
    installedPackages: Set<String>,
): List<AppUiState> {
    val featuresByApp = features.groupBy { it.appId }
    return apps.map { app ->
        AppUiState(
            appId = app.id,
            appName = app.name,
            installedPackageName = app.allPackageNames().firstOrNull { it in installedPackages },
            features = featuresByApp[app.id].orEmpty(),
        )
    }.sortedWith(
        compareByDescending<AppUiState> { it.installed }
            .thenBy { it.appName },
    )
}
