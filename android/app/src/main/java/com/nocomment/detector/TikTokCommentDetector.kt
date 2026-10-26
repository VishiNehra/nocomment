package com.nocomment.detector

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityNodeInfo

/**
 * TikTok comment blocking: the comments sheet is open when the composer
 * tray is in the accessibility tree.
 *
 * Walks with getChild(). Hidden subtrees are skipped to avoid hanging.
 * Do not search "Add comment" — that is a substring of the For You
 * overlay button ("Read or add comments. 20.4K comments") and matches
 * while watching. The sheet uses the placeholder "Add comment..." and
 * the tray control "Click to add emojis".
 */
object TikTokCommentDetector : CommentDetector {

    private val COMMENTS_SHEET_HINTS = listOf(
        "Add comment...",
        "Add comment…",
        "Click to add emojis",
        "Be the first to comment!",
    )

    override fun isCommentsOpen(service: AccessibilityService): Boolean =
        service.withActiveRoot { commentsAreOpen(it) }

    private fun commentsAreOpen(node: AccessibilityNodeInfo): Boolean {
        if (!node.isVisibleToUser) return false
        if (nodeHasSheetHint(node)) return true

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            try {
                if (commentsAreOpen(child)) return true
            } finally {
                child.recycle()
            }
        }
        return false
    }

    private fun nodeHasSheetHint(node: AccessibilityNodeInfo): Boolean {
        val combined = "${node.text ?: ""} ${node.contentDescription ?: ""} ${node.hintText ?: ""}"
        return COMMENTS_SHEET_HINTS.any { combined.contains(it, ignoreCase = true) }
    }
}
