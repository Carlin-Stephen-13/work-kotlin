package com.focusmode.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.focusmode.manager.FocusSessionManager
import com.focusmode.ui.BlockOverlayActivity

/**
 * FocusAccessibilityService
 * Listens for window state change events (app switches) via the Accessibility API.
 * This provides a faster, more reliable signal than UsageStats polling.
 *
 * When a blocked app comes to the foreground:
 *  1. Launch BlockOverlayActivity (shown over the blocked app)
 *  2. The overlay then redirects user back to the home screen
 */
class FocusAccessibilityService : AccessibilityService() {

    private lateinit var sessionManager: FocusSessionManager
    private var lastBlockedPackage: String? = null
    private var lastBlockTime: Long = 0L
    private val blockCooldownMs = 1500L

    override fun onServiceConnected() {
        super.onServiceConnected()
        sessionManager = FocusSessionManager.getInstance(applicationContext)

        serviceInfo = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
                    AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or
                    AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
            notificationTimeout = 50
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val packageName = event.packageName?.toString() ?: return
        android.util.Log.d("FocusBlock", "pkg=$packageName | enabled=${sessionManager.isFocusModeEnabled} | blocked=${sessionManager.isAppBlocked(packageName)}")

        // Skip our own app and system UI
        if (packageName == applicationContext.packageName) return
        if (packageName == "com.android.systemui") return
        if (packageName == "android") return

        if (!sessionManager.isFocusModeEnabled) return
        if (sessionManager.isSessionExpired) {
            sessionManager.endSession()
            return
        }

        if (sessionManager.isAppBlocked(packageName)) {
            val now = System.currentTimeMillis()
            if (packageName != lastBlockedPackage || (now - lastBlockTime) > blockCooldownMs) {
                lastBlockedPackage = packageName
                lastBlockTime = now
                launchBlockOverlay(packageName)
            }
        } else {
            lastBlockedPackage = null
        }
    }

    override fun onInterrupt() {
        // Required override — nothing to clean up
    }

    private fun launchBlockOverlay(blockedPackage: String) {
        val intent = Intent(this, BlockOverlayActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(BlockOverlayActivity.EXTRA_BLOCKED_PACKAGE, blockedPackage)
        }
        startActivity(intent)
    }
}
