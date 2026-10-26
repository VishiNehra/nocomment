package com.nocomment.util

import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import com.nocomment.service.NoCommentService

object PermissionHelper {

    fun isAccessibilityEnabled(context: Context): Boolean {
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        ) ?: return false

        val expected = ComponentName(context, NoCommentService::class.java).flattenToString()

        return enabledServices
            .split(':')
            .any { it.equals(expected, ignoreCase = true) }
    }
}
