package com.nocomment.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nocomment.data.AppUiState
import com.nocomment.data.FeatureUiState
import com.nocomment.ui.components.AppIcon

@Composable
fun BlockingScreen(
    apps: List<AppUiState>,
    onToggle: (FeatureUiState, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val installed = apps.filter { it.installed }
    val notInstalled = apps.filter { !it.installed }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = "Blocking",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Turn blocking on or off for each installed app.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (installed.isNotEmpty()) {
            item {
                SectionLabel("On this device")
            }
            items(installed, key = { it.appId }) { app ->
                AppFeatureCard(app = app, onToggle = onToggle)
            }
        }

        if (notInstalled.isNotEmpty()) {
            item {
                SectionLabel(
                    if (installed.isEmpty()) "Supported apps" else "Not installed",
                )
            }
            items(notInstalled, key = { it.appId }) { app ->
                AppFeatureCard(app = app, onToggle = onToggle)
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 4.dp),
    )
}

@Composable
private fun AppFeatureCard(
    app: AppUiState,
    onToggle: (FeatureUiState, Boolean) -> Unit,
) {
    val primary = app.features.firstOrNull()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (app.installed) 1f else 0.72f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppIcon(
                appName = app.appName,
                packageName = app.installedPackageName,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(app.appName, fontWeight = FontWeight.SemiBold)
                if (!app.installed) {
                    Text(
                        text = "Not installed",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (primary != null) {
                val colors = MaterialTheme.colorScheme
                Switch(
                    checked = app.blockingEnabled,
                    enabled = app.installed,
                    onCheckedChange = { enabled ->
                        if (!app.installed) return@Switch
                        onToggle(primary, enabled)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = colors.surfaceContainerLowest,
                        checkedTrackColor = colors.primary,
                        checkedBorderColor = Color.Transparent,
                        uncheckedThumbColor = colors.surfaceContainerLowest,
                        uncheckedTrackColor = colors.outlineVariant,
                        uncheckedBorderColor = Color.Transparent,
                        disabledCheckedThumbColor = colors.surfaceContainerLowest.copy(alpha = 0.9f),
                        disabledCheckedTrackColor = colors.primary.copy(alpha = 0.28f),
                        disabledCheckedBorderColor = Color.Transparent,
                        disabledUncheckedThumbColor = colors.surfaceContainerLowest.copy(alpha = 0.9f),
                        disabledUncheckedTrackColor = colors.outlineVariant.copy(alpha = 0.7f),
                        disabledUncheckedBorderColor = Color.Transparent,
                    ),
                )
            }
        }
    }
}
