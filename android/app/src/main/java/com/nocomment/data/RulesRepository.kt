package com.nocomment.data

import android.content.Context
import com.nocomment.engine.AppBlockRules
import com.nocomment.engine.RuleEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class RulesRepository(context: Context) {
    private val settingsRepository = SettingsRepository(context.applicationContext)
    private val ruleEngine = RuleEngine(context.applicationContext, settingsRepository)

    private val _apps = MutableStateFlow(ruleEngine.getAppRules())
    val apps: StateFlow<List<AppBlockRules>> = _apps.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        ruleEngine.reloadRules()
        _apps.value = ruleEngine.getAppRules()
    }

    fun getRuleEngine(): RuleEngine = ruleEngine

    fun getSettingsRepository(): SettingsRepository = settingsRepository
}
