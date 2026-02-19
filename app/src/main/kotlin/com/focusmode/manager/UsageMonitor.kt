package com.focusmode.manager

import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build

/**
 * UsageMonitor
 * Uses UsageStatsManager to determine the currently active foreground app.
 * Requires PACKAGE_USAGE_STATS permission (granted via Settings).
 */
class UsageMonitor(private val context: Context) {

    private val usageStatsManager: UsageStatsManager by lazy {
        context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    }

    /**
     * Returns the package name of the app currently in the foreground,
     * or null if it cannot be determined.
     */
    fun getForegroundApp(): String? {
        val now = System.currentTimeMillis()

        // Try INTERVAL_BEST with a larger window
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

        val stats = usm.queryUsageStats(
            UsageStatsManager.INTERVAL_BEST,
            now - 10 * 60 * 1000L, // last 10 minutes
            now
        )

        if (!stats.isNullOrEmpty()) {
            val result = stats
                .filter { it.lastTimeUsed > 0 && it.packageName != null }
                .maxByOrNull { it.lastTimeUsed }
                ?.packageName
            if (result != null) return result
        }

        // MIUI fallback: use queryEvents instead
        val events = usm.queryEvents(now - 10 * 60 * 1000L, now)
        val event = android.app.usage.UsageEvents.Event()
        var lastPackage: String? = null
        var lastTime = 0L
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == android.app.usage.UsageEvents.Event.MOVE_TO_FOREGROUND) {
                if (event.timeStamp > lastTime) {
                    lastTime = event.timeStamp
                    lastPackage = event.packageName
                }
            }
        }
        return lastPackage
    }

    /**
     * Checks if the PACKAGE_USAGE_STATS permission has been granted.
     */
    fun hasUsageStatsPermission(): Boolean {
        val now = System.currentTimeMillis()
        val stats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            now - 1000L,
            now
        )
        return stats != null && stats.isNotEmpty()
    }
}
