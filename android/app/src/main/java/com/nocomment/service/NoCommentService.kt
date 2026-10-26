package com.nocomment.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityWindowInfo
import com.nocomment.NoCommentApp
import com.nocomment.detector.CommentDetectors

class NoCommentService : AccessibilityService() {

    private val rulesRepository
        get() = (application as NoCommentApp).rulesRepository

    private val dismissedKeys = mutableSetOf<String>()

    override fun onServiceConnected() {
        super.onServiceConnected()
        rulesRepository.refresh()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        val packageName = event.packageName?.toString()
        if (packageName.isNullOrBlank()) return

        if (rulesRepository.getSettingsRepository().isPaused()) {
            dismissedKeys.clear()
            return
        }

        if (!rulesRepository.getRuleEngine().isMonitoredPackage(packageName)) {
            dismissedKeys.clear()
            return
        }

        if (!isPackageInForeground(packageName)) return

        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED,
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
            AccessibilityEvent.TYPE_WINDOWS_CHANGED,
            -> evaluateWindow(packageName)
        }
    }

    override fun onInterrupt() {
        dismissedKeys.clear()
    }

    private fun isPackageInForeground(packageName: String): Boolean {
        val windowList = windows
        if (!windowList.isNullOrEmpty()) {
            for (window in windowList) {
                if (!window.isActive && !window.isFocused) continue
                val root = window.root ?: continue
                try {
                    if (root.packageName?.toString() == packageName) {
                        return true
                    }
                } finally {
                    root.recycle()
                }
            }
            return false
        }

        val root = rootInActiveWindow ?: return false
        return try {
            root.packageName?.toString() == packageName
        } finally {
            root.recycle()
        }
    }

    private fun evaluateWindow(packageName: String) {
        val activeFeatures = rulesRepository.getRuleEngine().getActiveFeaturesForPackage(packageName)
        if (activeFeatures.isEmpty()) {
            dismissedKeys.clear()
            return
        }

        for (active in activeFeatures) {
            val detector = CommentDetectors.get(active.feature.detector) ?: continue
            val key = "$packageName:${active.feature.id}"

            if (detector.isCommentsOpen(this)) {
                if (dismissedKeys.add(key)) {
                    performGlobalAction(GLOBAL_ACTION_BACK)
                }
                return
            }

            dismissedKeys.remove(key)
        }
    }
}
