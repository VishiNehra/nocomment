package com.nocomment.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun AccessibilityDisclosureScreen(
    onAccept: () -> Unit,
    onNotNow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var agreed by rememberSaveable { mutableStateOf(false) }

    BackHandler(onBack = onNotNow)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(20.dp),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "Accessibility access",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "NoComment needs Android Accessibility to close comment sections in the social apps you enable. Please read this before turning it on.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            DisclosureSection(
                title = "What NoComment looks at",
                body = "The on-screen layout of Instagram, Facebook, Threads, YouTube, TikTok, and LinkedIn — including view IDs and visible text — so it can tell when a comment section is open. It does not look at other apps.",
            )
            DisclosureSection(
                title = "How that is used",
                body = "When a comment section is detected in an app you have enabled, NoComment presses Back to close that sheet. It does not type, tap other controls, change system settings, or act in apps you have turned off.",
            )
            DisclosureSection(
                title = "What is shared",
                body = "Nothing. Screen content is processed on this device only. It is not stored, logged, or sent anywhere. NoComment does not use the internet.",
            )
            DisclosureSection(
                title = "You stay in control",
                body = "You can refuse this access and keep using the rest of the app. You can turn the service off later in Android Settings → Accessibility. Pause blocking anytime from Home.",
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = agreed,
                    onValueChange = { agreed = it },
                    role = Role.Checkbox,
                )
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Checkbox(
                checked = agreed,
                onCheckedChange = null,
            )
            Text(
                text = "I understand and agree",
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Button(
            onClick = onAccept,
            enabled = agreed,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Accept")
        }
        TextButton(
            onClick = onNotNow,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Not now")
        }
        Text(
            text = "Accept opens Android Accessibility settings, where you turn NoComment on.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun DisclosureSection(
    title: String,
    body: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, fontWeight = FontWeight.SemiBold)
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
