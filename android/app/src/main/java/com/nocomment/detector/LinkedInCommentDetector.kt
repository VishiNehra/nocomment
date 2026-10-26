package com.nocomment.detector

import android.accessibilityservice.AccessibilityService
import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo

/**
 * LinkedIn comment blocking: the comments sheet is open when the sort
 * control is visible, or when the sheet composer is a visible EditText.
 *
 * Sort labels are missing when there are 0–1 comments. The composer is
 * still a real [android.widget.EditText]; the rest of LinkedIn's tree is
 * mostly virtual, so that class is the sheet signal for sparse threads.
 *
 * Search and the post composer are also EditTexts. Those sit at the top
 * (search) or fill the window (post). The comments field is a short box
 * on the bottom sheet, so this keeps only that layout.
 *
 * findAccessibilityNodeInfosByText misses LinkedIn's virtual nodes, so this
 * walks with getChild(). Hidden subtrees are skipped to avoid hanging.
 */
object LinkedInCommentDetector : CommentDetector {

    private val SORT_LABELS = listOf(
        "Most relevant",
        "Most recent",
    )

    private const val COMPOSER_CLASS_NAME = "android.widget.EditText"

    override fun isCommentsOpen(service: AccessibilityService): Boolean =
        service.withActiveRoot { root ->
            val window = Rect()
            root.getBoundsInScreen(window)
            commentsAreOpen(root, window)
        }

    private fun commentsAreOpen(node: AccessibilityNodeInfo, window: Rect): Boolean {
        if (!node.isVisibleToUser) return false
        if (nodeHasSheetSignal(node, window)) return true

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            try {
                if (commentsAreOpen(child, window)) return true
            } finally {
                child.recycle()
            }
        }
        return false
    }

    private fun nodeHasSheetSignal(node: AccessibilityNodeInfo, window: Rect): Boolean =
        nodeHasSortLabel(node) || nodeIsSheetComposer(node, window)

    private fun nodeHasSortLabel(node: AccessibilityNodeInfo): Boolean {
        val text = node.text?.toString() ?: return false
        return SORT_LABELS.any { text == it }
    }

    private fun nodeIsSheetComposer(node: AccessibilityNodeInfo, window: Rect): Boolean {
        if (!node.isEditable) return false
        if (node.className?.toString() != COMPOSER_CLASS_NAME) return false

        val windowHeight = window.height()
        if (windowHeight <= 0) return false

        val bounds = Rect()
        node.getBoundsInScreen(bounds)
        if (bounds.height() <= 0) return false

        // Post composer is a tall editor; comments is a single-line field.
        if (bounds.height() * 4 > windowHeight) return false

        // Search sits in the top bar; comments sit on the bottom sheet.
        val topInWindow = bounds.top - window.top
        return topInWindow * 2 >= windowHeight
    }
}
