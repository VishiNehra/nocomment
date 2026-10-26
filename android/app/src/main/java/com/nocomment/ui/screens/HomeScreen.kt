package com.nocomment.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.GppBad
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nocomment.data.AppUiState
import com.nocomment.ui.components.AppIcon
import com.nocomment.ui.components.StatusPill
import kotlinx.coroutines.delay

internal const val PAUSE_ONE_MINUTE_MS = 60_000L
internal const val PAUSE_FIVE_MINUTES_MS = 300_000L

@Composable
fun HomeScreen(
    apps: List<AppUiState>,
    accessibilityOn: Boolean,
    pauseUntilMs: Long,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenBlocking: () -> Unit,
    onPause: (durationMs: Long) -> Unit,
    onResumeBlocking: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val installed = apps.filter { it.installed }
    val protecting = installed.filter { it.blockingEnabled }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(pauseUntilMs) {
        now = System.currentTimeMillis()
        while (pauseUntilMs > System.currentTimeMillis()) {
            delay(250)
            now = System.currentTimeMillis()
        }
        now = System.currentTimeMillis()
    }

    val remainingMs = (pauseUntilMs - now).coerceAtLeast(0L)
    val paused = remainingMs > 0L

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = "NoComment.",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Keep the feed. Skip the arguments.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            ProtectionStatusCard(
                accessibilityOn = accessibilityOn,
                paused = paused,
                remainingMs = remainingMs,
                installedCount = installed.size,
                protecting = protecting,
                onOpenAccessibilitySettings = onOpenAccessibilitySettings,
                onOpenBlocking = onOpenBlocking,
            )
        }

        if (accessibilityOn && (protecting.isNotEmpty() || paused)) {
            item {
                PauseBlockingCard(
                    paused = paused,
                    remainingMs = remainingMs,
                    onPause = onPause,
                    onResumeBlocking = onResumeBlocking,
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "On this device",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                if (installed.isNotEmpty()) {
                    Text(
                        text = "Manage",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onOpenBlocking)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }

        if (installed.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "None of the supported social apps are installed. Install Instagram, YouTube, or another supported app and NoComment will pick it up automatically.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        } else {
            items(installed, key = { it.appId }) { app ->
                InstalledAppRow(
                    app = app,
                    onClick = onOpenBlocking,
                )
            }
        }

        val notInstalledCount = apps.size - installed.size
        if (notInstalledCount > 0) {
            item {
                Text(
                    text = if (notInstalledCount == 1) {
                        "1 more supported app is not installed"
                    } else {
                        "$notInstalledCount more supported apps are not installed"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun ProtectionStatusCard(
    accessibilityOn: Boolean,
    paused: Boolean,
    remainingMs: Long,
    installedCount: Int,
    protecting: List<AppUiState>,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenBlocking: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val status = when {
        !accessibilityOn -> StatusContent(
            container = colors.error,
            title = "Protection is off",
            body = "Turn on Accessibility so NoComment can close comment sections as they open.",
            titleColor = colors.onError,
            bodyColor = colors.onError.copy(alpha = 0.88f),
            icon = Icons.Filled.GppBad,
            iconTint = colors.error,
            iconBackground = colors.onError,
            badge = "OFF",
            badgeContainer = colors.onError,
            badgeContent = colors.error,
            actionLabel = "Enable",
            action = onOpenAccessibilitySettings,
            filledAction = true,
        )
        paused -> StatusContent(
            container = colors.primaryContainer,
            title = "Temporarily paused",
            body = "Comments can be opened for another ${formatRemaining(remainingMs)}.",
            titleColor = colors.onPrimaryContainer,
            bodyColor = colors.onSurfaceVariant,
            icon = Icons.Filled.PauseCircle,
            iconTint = colors.onPrimary,
            iconBackground = colors.primary,
            badge = "PAUSED",
            badgeContainer = colors.primary,
            badgeContent = colors.onPrimary,
            actionLabel = null,
            action = null,
            filledAction = false,
        )
        installedCount == 0 -> StatusContent(
            container = colors.primaryContainer,
            title = "Ready when you are",
            body = "Accessibility is on. Install a supported social app to start blocking comments.",
            titleColor = colors.onPrimaryContainer,
            bodyColor = colors.onSurfaceVariant,
            icon = Icons.Filled.VerifiedUser,
            iconTint = colors.onPrimary,
            iconBackground = colors.primary,
            badge = "READY",
            badgeContainer = colors.primary,
            badgeContent = colors.onPrimary,
            actionLabel = null,
            action = null,
            filledAction = false,
        )
        protecting.isEmpty() -> StatusContent(
            container = colors.errorContainer,
            title = "Nothing is being blocked",
            body = "Accessibility is on, but no installed apps have blocking enabled.",
            titleColor = colors.onErrorContainer,
            bodyColor = colors.onErrorContainer.copy(alpha = 0.82f),
            icon = Icons.Filled.GppBad,
            iconTint = colors.onError,
            iconBackground = colors.error,
            badge = "OFF",
            badgeContainer = colors.error,
            badgeContent = colors.onError,
            actionLabel = "Choose apps",
            action = onOpenBlocking,
            filledAction = false,
        )
        else -> StatusContent(
            container = colors.tertiary,
            title = "Protection is on",
            body = commentsHiddenSummary(protecting),
            titleColor = colors.onTertiary,
            bodyColor = colors.onTertiary.copy(alpha = 0.88f),
            icon = Icons.Filled.GppGood,
            iconTint = colors.tertiary,
            iconBackground = colors.onTertiary,
            badge = "ON",
            badgeContainer = colors.onTertiary,
            badgeContent = colors.tertiary,
            actionLabel = null,
            action = null,
            filledAction = false,
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = status.container),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(status.iconBackground),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = status.icon,
                        contentDescription = null,
                        tint = status.iconTint,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = status.title,
                            fontWeight = FontWeight.SemiBold,
                            color = status.titleColor,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        StatusPill(
                            text = status.badge,
                            containerColor = status.badgeContainer,
                            contentColor = status.badgeContent,
                        )
                    }
                    Text(
                        text = status.body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = status.bodyColor,
                    )
                }
            }
            if (status.action != null && status.actionLabel != null) {
                if (status.filledAction) {
                    Button(
                        onClick = status.action,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.onError,
                            contentColor = colors.error,
                        ),
                    ) { Text(status.actionLabel) }
                } else {
                    FilledTonalButton(onClick = status.action) { Text(status.actionLabel) }
                }
            }
        }
    }
}

@Composable
private fun PauseBlockingCard(
    paused: Boolean,
    remainingMs: Long,
    onPause: (durationMs: Long) -> Unit,
    onResumeBlocking: () -> Unit,
) {
    var choosingDuration by remember { mutableStateOf(false) }
    LaunchedEffect(paused) {
        if (paused) choosingDuration = false
    }

    val colors = MaterialTheme.colorScheme
    val iconBackground = if (paused) colors.primaryContainer else colors.surfaceVariant
    val iconTint = if (paused) colors.primary else colors.onSurfaceVariant

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(iconBackground),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (paused) Icons.Filled.PauseCircle else Icons.Filled.Timer,
                        contentDescription = null,
                        tint = iconTint,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (paused) "Paused" else "Pause blocking",
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = if (paused) {
                            "Comments are visible"
                        } else {
                            "Take a short break without turning apps off"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                if (paused) {
                    Text(
                        text = formatRemaining(remainingMs),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary,
                    )
                }
            }

            if (paused) {
                FilledTonalButton(
                    onClick = onResumeBlocking,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Resume")
                }
            } else if (choosingDuration) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilledTonalButton(
                        onClick = { onPause(PAUSE_ONE_MINUTE_MS) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("1 min")
                    }
                    FilledTonalButton(
                        onClick = { onPause(PAUSE_FIVE_MINUTES_MS) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("5 min")
                    }
                }
                TextButton(
                    onClick = { choosingDuration = false },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Cancel")
                }
            } else {
                OutlinedButton(
                    onClick = { choosingDuration = true },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Pause")
                }
            }
        }
    }
}

private data class StatusContent(
    val container: Color,
    val title: String,
    val body: String,
    val titleColor: Color,
    val bodyColor: Color,
    val icon: ImageVector,
    val iconTint: Color,
    val iconBackground: Color,
    val badge: String,
    val badgeContainer: Color,
    val badgeContent: Color,
    val actionLabel: String?,
    val action: (() -> Unit)?,
    val filledAction: Boolean,
)

private fun commentsHiddenSummary(protecting: List<AppUiState>): String {
    val names = protecting.map { it.appName }
    val list = when (names.size) {
        1 -> names[0]
        2 -> "${names[0]} and ${names[1]}"
        else -> names.dropLast(1).joinToString(", ") + ", and ${names.last()}"
    }
    return "Comments are hidden on $list."
}

internal fun formatRemaining(ms: Long): String {
    val totalSec = ((ms + 999) / 1000).toInt().coerceAtLeast(0)
    val minutes = totalSec / 60
    val seconds = totalSec % 60
    return "%d:%02d".format(minutes, seconds)
}

@Composable
private fun InstalledAppRow(
    app: AppUiState,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppIcon(appName = app.appName, packageName = app.installedPackageName)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(app.appName, fontWeight = FontWeight.SemiBold)
                val colors = MaterialTheme.colorScheme
                if (app.blockingEnabled) {
                    StatusPill(
                        text = "On",
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary,
                    )
                } else {
                    StatusPill(
                        text = "Off",
                        containerColor = colors.surfaceVariant,
                        contentColor = colors.onSurfaceVariant,
                    )
                }
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
