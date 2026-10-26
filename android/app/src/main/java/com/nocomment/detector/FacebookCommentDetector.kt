package com.nocomment.detector

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityNodeInfo

/**
 * Facebook comment blocking: the comments sheet is open when the sort
 * filter or the composer placeholder is in the accessibility tree.
 *
 * Facebook strips usable view IDs. "Write a comment" also matches
 * "Write a comment..." via substring search.
 */
object FacebookCommentDetector : CommentDetector {

    private val COMMENTS_HINTS = listOf(
        "Tap to change the comment filter",
        "Write a comment",
    )

    override fun isCommentsOpen(service: AccessibilityService): Boolean =
        service.withActiveRoot { commentsAreOpen(it) }

    private fun commentsAreOpen(root: AccessibilityNodeInfo): Boolean =
        COMMENTS_HINTS.any { hint -> root.hasVisibleText(hint) }
}
