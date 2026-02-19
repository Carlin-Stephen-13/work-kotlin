package com.focusmode.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.focusmode.R
import com.focusmode.manager.FocusSessionManager
import com.focusmode.manager.FocusTimerManager
import com.focusmode.manager.UsageMonitor
import com.focusmode.ui.BlockOverlayActivity
import com.focusmode.ui.MainActivity

/**
 * FocusForegroundService
 * Runs in the foreground during the entire focus session.
 * - Keeps a persistent notification showing remaining time
 * - Polls foreground app every 500ms and triggers overlay if a blocked app is detected
 * - Stops itself when the timer finishes or when explicitly commanded
 */
class FocusForegroundService : Service() {

    companion object {
        const val CHANNEL_ID = "focus_mode_channel"
        const val NOTIFICATION_ID = 1001
        const val ACTION_STOP = "com.focusmode.ACTION_STOP_SESSION"

        fun startService(context: Context) {
            val intent = Intent(context, FocusForegroundService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stopService(context: Context) {
            val intent = Intent(context, FocusForegroundService::class.java)
            intent.action = ACTION_STOP
            context.startService(intent)
        }
    }

    private lateinit var sessionManager: FocusSessionManager
    private lateinit var timerManager: FocusTimerManager
    private lateinit var usageMonitor: UsageMonitor
    private lateinit var notificationManager: NotificationManager

    private val handler = Handler(Looper.getMainLooper())
    private var lastBlockedPackage: String? = null
    private var lastBlockTime: Long = 0L
    private val blockCooldownMs = 2000L // prevent rapid repeated overlays

    private val monitorRunnable = object : Runnable {
        override fun run() {
            if (!sessionManager.isFocusModeEnabled) {
                stopSelf()
                return
            }
            if (sessionManager.isSessionExpired) {
                endSession()
                return
            }
            checkForegroundApp()
            handler.postDelayed(this, 500L)
        }
    }

    override fun onCreate() {
        super.onCreate()
        sessionManager = FocusSessionManager.getInstance(this)
        timerManager = FocusTimerManager()
        usageMonitor = UsageMonitor(this)
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            endSession()
            return START_NOT_STICKY
        }

        startForeground(NOTIFICATION_ID, buildNotification("Focus Mode Active", "Session running..."))

        val remaining = sessionManager.remainingTimeMs
        if (remaining <= 0L) {
            endSession()
            return START_NOT_STICKY
        }

        timerManager.startTimer(remaining, object : FocusTimerManager.TimerCallback {
            override fun onTick(remainingMillis: Long) {
                val timeStr = FocusTimerManager.formatTime(remainingMillis)
                updateNotification("Focus Mode Active", "⏱ $timeStr remaining")
            }
            override fun onFinish() {
                endSession()
            }
        })

        handler.post(monitorRunnable)
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        timerManager.cancelTimer()
        handler.removeCallbacks(monitorRunnable)
    }

    // ── Private Helpers ──────────────────────────────────────────────────────

    private fun checkForegroundApp() {
        val foregroundApp = usageMonitor.getForegroundApp()
        android.util.Log.d("FocusBlock", "foreground=$foregroundApp | blocked=${if (foregroundApp != null) sessionManager.isAppBlocked(foregroundApp) else "n/a"}")
        if (foregroundApp == null) return

        // Don't trigger overlay on our own app or overlay itself
        if (foregroundApp == packageName) return
        if (foregroundApp == "com.focusmode") return

        if (sessionManager.isAppBlocked(foregroundApp)) {
            val now = System.currentTimeMillis()
            if (foregroundApp != lastBlockedPackage || (now - lastBlockTime) > blockCooldownMs) {
                lastBlockedPackage = foregroundApp
                lastBlockTime = now
                launchBlockOverlay(foregroundApp)
            }
        } else {
            // Reset block tracking when user is in a non-blocked app
            lastBlockedPackage = null
        }
    }

    private fun launchBlockOverlay(blockedPackage: String) {
        val intent = Intent(this, BlockOverlayActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(BlockOverlayActivity.EXTRA_BLOCKED_PACKAGE, blockedPackage)
        }
        startActivity(intent)
    }

    private fun endSession() {
        timerManager.cancelTimer()
        handler.removeCallbacks(monitorRunnable)
        sessionManager.endSession()

        // Notify UI
        val broadcastIntent = Intent(MainActivity.ACTION_SESSION_ENDED)
        sendBroadcast(broadcastIntent)

        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    // ── Notification ─────────────────────────────────────────────────────────

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Focus Mode",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Displays active focus session status"
                setShowBadge(false)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(title: String, content: String): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingOpen = PendingIntent.getActivity(
            this, 0, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, FocusForegroundService::class.java).apply {
            action = ACTION_STOP
        }
        val pendingStop = PendingIntent.getService(
            this, 1, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(content)
            .setSmallIcon(R.drawable.ic_focus_notification)
            .setOngoing(true)
            .setContentIntent(pendingOpen)
            .addAction(R.drawable.ic_stop, "End Session", pendingStop)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun updateNotification(title: String, content: String) {
        notificationManager.notify(NOTIFICATION_ID, buildNotification(title, content))
    }
}
