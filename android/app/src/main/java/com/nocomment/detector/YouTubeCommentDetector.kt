package com.nocomment.detector

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityNodeInfo

/**
 * YouTube comment blocking: the comments sheet is open when the
 * "Comments" heading or the official composer label is visible.
 *
 * Composer text is from YouTube Help (Android): "Add a comment…".
 */
object YouTubeCommentDetector : CommentDetector {

    private const val COMMENTS_DESCRIPTION = "Comments"

    private val COMMENTS_HINTS = listOf(
        "Add a comment...",
        "Add a comment…",
    )

    override fun isCommentsOpen(service: AccessibilityService): Boolean =
        service.withActiveRoot { commentsAreOpen(it) }

    private fun commentsAreOpen(root: AccessibilityNodeInfo): Boolean {
        if (hasCommentsDescription(root)) return true
        return COMMENTS_HINTS.any { root.hasVisibleText(it) }
    }

    private fun hasCommentsDescription(root: AccessibilityNodeInfo): Boolean {
        val matches = root.findAccessibilityNodeInfosByText(COMMENTS_DESCRIPTION)
        try {
            return matches.any { node ->
                node.isVisibleToUser &&
                    node.contentDescription?.toString() == COMMENTS_DESCRIPTION
            }
        } finally {
            matches.forEach { it.recycle() }
        }
    }
}
