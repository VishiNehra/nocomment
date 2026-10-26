package com.nocomment.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.nocomment.data.RulesRepository
import com.nocomment.data.buildAppUiStates
import com.nocomment.ui.screens.AccessibilityDisclosureScreen
import com.nocomment.ui.screens.BlockingScreen
import com.nocomment.ui.screens.HomeScreen
import com.nocomment.ui.screens.PrivacyPolicyScreen
import com.nocomment.ui.screens.SettingsScreen
import com.nocomment.util.InstalledApps
import kotlinx.coroutines.launch

private enum class AppTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    Home("Home", Icons.Filled.Home, Icons.Outlined.Home),
    Blocking("Blocking", Icons.Filled.Shield, Icons.Outlined.Shield),
    Settings("Settings", Icons.Filled.Settings, Icons.Outlined.Settings),
}

@Composable
fun AppScaffold(
    rulesRepository: RulesRepository,
    isAccessibilityEnabled: () -> Boolean,
    onOpenAccessibilitySettings: () -> Unit,
    onContactSupport: () -> Unit,
) {
    var selectedTabOrdinal by rememberSaveable { mutableIntStateOf(AppTab.Home.ordinal) }
    val selectedTab = AppTab.entries[selectedTabOrdinal]
    val resumeTick = rememberResumeTick()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showAccessibilityDisclosure by rememberSaveable { mutableStateOf(false) }
    var accessibilityPrompted by rememberSaveable { mutableStateOf(false) }
    var showPrivacyPolicy by rememberSaveable { mutableStateOf(false) }

    val apps by rulesRepository.apps.collectAsState()
    val features by rulesRepository
        .getSettingsRepository()
        .buildFeatureStates(apps)
        .collectAsState(initial = emptyList())

    val accessibilityOn = remember(resumeTick) { isAccessibilityEnabled() }
    val installedPackages = remember(resumeTick, apps) {
        InstalledApps.installedPackageNames(context, apps)
    }
    val appStates = remember(apps, features, installedPackages) {
        buildAppUiStates(apps, features, installedPackages)
    }
    val pauseUntilMs by rulesRepository
        .getSettingsRepository()
        .pauseUntilFlow()
        .collectAsState(initial = 0L)

    LaunchedEffect(accessibilityOn) {
        if (accessibilityOn) {
            showAccessibilityDisclosure = false
        } else if (!accessibilityPrompted) {
            showAccessibilityDisclosure = true
            accessibilityPrompted = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
                bottomBar = {
                Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        tonalElevation = 0.dp,
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = tab == selectedTab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { selectedTabOrdinal = tab.ordinal },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
        val screenModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

            when (selectedTab) {
                AppTab.Home -> HomeScreen(
                    apps = appStates,
                    accessibilityOn = accessibilityOn,
                    pauseUntilMs = pauseUntilMs,
                    onOpenAccessibilitySettings = { showAccessibilityDisclosure = true },
                    onOpenBlocking = { selectedTabOrdinal = AppTab.Blocking.ordinal },
                    onPause = { durationMs ->
                        scope.launch {
                            rulesRepository.getSettingsRepository().pauseFor(durationMs)
                        }
                    },
                    onResumeBlocking = {
                        scope.launch {
                            rulesRepository.getSettingsRepository().clearPause()
                        }
                    },
                    modifier = screenModifier,
                )
                AppTab.Blocking -> BlockingScreen(
                    apps = appStates,
                    onToggle = { feature, enabled ->
                        scope.launch {
                            rulesRepository.getSettingsRepository().setFeatureEnabled(
                                feature.appId,
                                feature.featureId,
                                enabled,
                            )
                            rulesRepository.refresh()
                        }
                    },
                    modifier = screenModifier,
                )
                AppTab.Settings -> SettingsScreen(
                    accessibilityOn = accessibilityOn,
                    onEnableAccessibility = { showAccessibilityDisclosure = true },
                    onOpenAccessibilitySettings = onOpenAccessibilitySettings,
                    onOpenPrivacyPolicy = { showPrivacyPolicy = true },
                    onContactSupport = onContactSupport,
                    modifier = screenModifier,
                )
            }
        }

        if (showPrivacyPolicy) {
            PrivacyPolicyScreen(
                onBack = { showPrivacyPolicy = false },
                modifier = Modifier.fillMaxSize(),
            )
        }

        if (showAccessibilityDisclosure && !accessibilityOn) {
            AccessibilityDisclosureScreen(
                onAccept = {
                    showAccessibilityDisclosure = false
                    onOpenAccessibilitySettings()
                },
                onNotNow = { showAccessibilityDisclosure = false },
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
