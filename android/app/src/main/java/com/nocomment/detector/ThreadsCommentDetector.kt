package com.nocomment.detector

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityNodeInfo

/**
 * Threads comment blocking: replies are open when the permalink composer
 * is visible.
 *
 * Walks with getChild(). Hidden subtrees are skipped to avoid hanging.
 */
object ThreadsCommentDetector : CommentDetector {

    private const val VIEW_ID_RESOURCE_NAME = "permalink_inline_composer"

    override fun isCommentsOpen(service: AccessibilityService): Boolean =
        service.withActiveRoot { commentsAreOpen(it) }

    private fun commentsAreOpen(node: AccessibilityNodeInfo): Boolean {
        if (!node.isVisibleToUser) return false
        if (node.viewIdResourceName == VIEW_ID_RESOURCE_NAME && node.isEditable) {
            return true
        }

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
}
