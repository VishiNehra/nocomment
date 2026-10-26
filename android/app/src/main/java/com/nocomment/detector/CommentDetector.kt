package com.nocomment.detector

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityNodeInfo

/**
 * Per-app comment detection and dismiss behavior.
 *
 * The accessibility service only handles when to press Back.
 * How a sheet is recognized stays in the detector.
 */
interface CommentDetector {
    fun isCommentsOpen(service: AccessibilityService): Boolean

    /** True if comments were closed (or already gone). False to press Back. */
    fun dismiss(service: AccessibilityService): Boolean = false
}

object CommentDetectors {
    fun get(id: String): CommentDetector? = when (id) {
        "instagram_comments" -> InstagramCommentDetector
        "tiktok_comments" -> TikTokCommentDetector
        "youtube_comments" -> YouTubeCommentDetector
        "facebook_comments" -> FacebookCommentDetector
        "linkedin_comments" -> LinkedInCommentDetector
        "threads_comments" -> ThreadsCommentDetector
        else -> null
    }
}

internal inline fun AccessibilityService.withActiveRoot(
    block: (AccessibilityNodeInfo) -> Boolean,
): Boolean {
    val root = rootInActiveWindow ?: return false
    return try {
        block(root)
    } finally {
        root.recycle()
    }
}

/** System-side text search, then keep visible hits only. Do not walk the tree. */
internal fun AccessibilityNodeInfo.hasVisibleText(text: String): Boolean {
    val matches = findAccessibilityNodeInfosByText(text)
    try {
        return matches.any { it.isVisibleToUser }
    } finally {
        matches.forEach { it.recycle() }
    }
}
