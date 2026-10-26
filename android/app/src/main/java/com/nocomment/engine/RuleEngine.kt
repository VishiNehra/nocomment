package com.nocomment.engine

import android.content.Context
import com.nocomment.data.SettingsRepository
import kotlinx.serialization.json.Json

class RuleEngine(
    private val context: Context,
    private val settingsRepository: SettingsRepository,
) {
    private val json = Json { ignoreUnknownKeys = true }

    @Volatile
    private var appRules: List<AppBlockRules> = emptyList()

    @Volatile
    private var activeFeatures: List<ActiveFeature> = emptyList()

    fun reloadRules() {
        appRules = loadRulesFromAssets()
        activeFeatures = buildActiveFeatures()
    }

    fun getAppRules(): List<AppBlockRules> = appRules

    fun isMonitoredPackage(packageName: String): Boolean =
        activeFeatures.any { it.packageName == packageName }

    fun getActiveFeaturesForPackage(packageName: String): List<ActiveFeature> {
        return activeFeatures.filter { it.packageName == packageName }
    }

    private fun loadRulesFromAssets(): List<AppBlockRules> {
        val assetManager = context.assets
        val ruleFiles = assetManager.list("rules").orEmpty().filter { it.endsWith(".json") }

        return ruleFiles.mapNotNull { fileName ->
            runCatching {
                val content = assetManager.open("rules/$fileName").bufferedReader().use { it.readText() }
                json.decodeFromString<AppBlockRules>(content)
            }.getOrNull()
        }
    }

    private fun buildActiveFeatures(): List<ActiveFeature> {
        val enabledMap = settingsRepository.getEnabledFeaturesSnapshot()

        return appRules.flatMap { app ->
            app.features.flatMap { feature ->
                val key = featureKey(app.id, feature.id)
                val enabled = enabledMap[key] ?: feature.defaultEnabled
                if (!enabled) return@flatMap emptyList()

                app.allPackageNames().map { pkg ->
                    ActiveFeature(
                        packageName = pkg,
                        feature = feature,
                    )
                }
            }
        }
    }

    companion object {
        fun featureKey(appId: String, featureId: String): String = "$appId:$featureId"
    }
}
