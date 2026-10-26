package com.nocomment.detector

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo

/**
 * Instagram comment blocking: the comments sheet is open when the overswipe
 * dismiss container is present in any accessibility window.
 *
 * Instagram often puts the sheet in a separate window, so detection scans
 * [AccessibilityService.windows] rather than only the active root.
 */
object InstagramCommentDetector : CommentDetector {

    private const val COMMENTS_SHEET_VIEW_ID =
        "com.instagram.android:id/comment_overswipe_dismiss_container"

    override fun isCommentsOpen(service: AccessibilityService): Boolean {
        service.windows?.forEach { window ->
            if (window.type == AccessibilityWindowInfo.TYPE_INPUT_METHOD) return@forEach
            window.root?.let { root ->
                try {
                    if (hasCommentsSheetViewId(root)) return true
                } finally {
                    root.recycle()
                }
            }
        }

        service.rootInActiveWindow?.let { root ->
            try {
                if (hasCommentsSheetViewId(root)) return true
            } finally {
                root.recycle()
            }
        }

        return false
    }

    private fun hasCommentsSheetViewId(root: AccessibilityNodeInfo): Boolean {
        val matches = root.findAccessibilityNodeInfosByViewId(COMMENTS_SHEET_VIEW_ID)
        try {
            return matches.isNotEmpty()
        } finally {
            matches.forEach { it.recycle() }
        }
    }
}
