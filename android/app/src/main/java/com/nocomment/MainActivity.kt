package com.nocomment

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.nocomment.ui.AppScaffold
import com.nocomment.ui.theme.NoCommentTheme
import com.nocomment.util.PermissionHelper

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT,
            ),
        )

        val app = application as NoCommentApp

        setContent {
            NoCommentTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppScaffold(
                        rulesRepository = app.rulesRepository,
                        isAccessibilityEnabled = { PermissionHelper.isAccessibilityEnabled(this) },
                        onOpenAccessibilitySettings = {
                            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                        },
                        onContactSupport = { openSupportEmail() },
                    )
                }
            }
        }
    }

    private fun openSupportEmail() {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse(
                "mailto:support@nocommentapp.io?subject=${Uri.encode("NoComment support")}",
            )
        }
        try {
            startActivity(Intent.createChooser(intent, "Contact support"))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show()
        }
    }
}
