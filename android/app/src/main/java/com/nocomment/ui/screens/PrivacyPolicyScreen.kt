package com.nocomment.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
    ) {
        TopAppBar(
            title = { Text("Privacy policy") },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
            ),
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Text(
                    text = "Last updated 22 September 2026",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item {
                PolicySection(
                    title = "Who this covers",
                    body = "This policy describes how the NoComment app (“NoComment”) handles information on your device. Contact support@nocommentapp.io with questions.",
                )
            }
            item {
                PolicySection(
                    title = "What NoComment stores",
                    body = "NoComment stores only the settings you choose on this device: which supported apps have blocking turned on, and whether blocking is temporarily paused. Those settings stay in local app storage. NoComment does not create an account.",
                )
            }
            item {
                PolicySection(
                    title = "Accessibility",
                    body = "If you turn on the NoComment Accessibility service, the app reads the on-screen layout of Instagram, Facebook, Threads, YouTube, TikTok, and LinkedIn (view IDs and visible text) to detect comment sections. When a comment section is open in an app you have enabled, NoComment presses Back to close it. That screen content is processed in memory on this device. It is not stored, logged, or sent anywhere.",
                )
            }
            item {
                PolicySection(
                    title = "What NoComment does not collect",
                    body = "NoComment does not use the internet, analytics, advertising, crash reporting, or third-party trackers. It does not collect names, emails, precise location, contacts, photos, or payment information. It does not look at apps other than the supported social apps listed above.",
                )
            }
            item {
                PolicySection(
                    title = "Sharing",
                    body = "NoComment does not share, sell, or transmit your information to anyone, including advertisers. If you contact support by email, that conversation is handled in your email app, not inside NoComment.",
                )
            }
            item {
                PolicySection(
                    title = "Your choices",
                    body = "You can refuse Accessibility access and still browse the app. You can turn the service off in Android Settings → Accessibility, pause blocking from Home, or uninstall NoComment to delete local settings.",
                )
            }
            item {
                PolicySection(
                    title = "Children",
                    body = "NoComment is not directed at children under 13, and we do not knowingly collect personal information from children.",
                )
            }
            item {
                PolicySection(
                    title = "Changes",
                    body = "If this policy changes, the updated text will appear in the app with a new “last updated” date.",
                )
            }
        }
    }
}

@Composable
private fun PolicySection(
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
