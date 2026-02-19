package com.focusmode.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.focusmode.manager.FocusSessionManager
import com.focusmode.service.FocusForegroundService

/**
 * BootReceiver
 * Listens for device boot-completed broadcast.
 * If a focus session was active before reboot and has not yet expired,
 * it restarts the foreground service to resume monitoring.
 * Otherwise it cleans up the stale session state.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_MY_PACKAGE_REPLACED) return

        val sessionManager = FocusSessionManager.getInstance(context)

        if (sessionManager.isFocusModeEnabled) {
            if (sessionManager.isSessionExpired) {
                // Session expired while device was off — clean up
                sessionManager.endSession()
            } else {
                // Valid session remaining — restart the foreground service
                FocusForegroundService.startService(context)
            }
        }
    }
}
