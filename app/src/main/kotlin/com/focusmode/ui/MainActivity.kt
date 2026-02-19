package com.focusmode.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.focusmode.R
import com.focusmode.databinding.ActivityMainBinding
import com.focusmode.manager.FocusSessionManager
import com.focusmode.manager.FocusTimerManager
import com.focusmode.manager.UsageMonitor
import com.focusmode.service.FocusForegroundService
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    companion object {
        const val ACTION_SESSION_ENDED = "com.focusmode.ACTION_SESSION_ENDED"
        private const val REQUEST_OVERLAY_PERMISSION = 100
    }

    private lateinit var binding: ActivityMainBinding
    private lateinit var sessionManager: FocusSessionManager
    private lateinit var usageMonitor: UsageMonitor
    private val handler = Handler(Looper.getMainLooper())

    private val sessionEndedReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            updateUI()
        }
    }

    private val timerUpdateRunnable = object : Runnable {
        override fun run() {
            if (sessionManager.isFocusModeEnabled) {
                updateTimerDisplay()
                handler.postDelayed(this, 1000L)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = FocusSessionManager.getInstance(this)
        usageMonitor = UsageMonitor(this)

        setupClickListeners()
        setupBottomNav()
    }

    override fun onResume() {
        super.onResume()
        registerReceiver(sessionEndedReceiver, IntentFilter(ACTION_SESSION_ENDED),
            RECEIVER_NOT_EXPORTED)
        updateUI()
        if (sessionManager.isFocusModeEnabled) {
            handler.post(timerUpdateRunnable)
        }
    }

    override fun onPause() {
        super.onPause()
        unregisterReceiver(sessionEndedReceiver)
        handler.removeCallbacks(timerUpdateRunnable)
    }

    private fun setupClickListeners() {
        binding.btnStartFocus.setOnClickListener {
            if (sessionManager.isFocusModeEnabled) {
                endFocusSession()
            } else {
                checkPermissionsAndStart()
            }
        }

        binding.btnConfigure.setOnClickListener {
            startActivity(Intent(this, FocusConfigurationActivity::class.java))
        }
    }

    private fun setupBottomNav() {
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_analytics -> {
                    Toast.makeText(this, "Analytics coming soon", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.nav_focus -> {
                    startActivity(Intent(this, FocusConfigurationActivity::class.java))
                    true
                }
                R.id.nav_profile -> {
                    Toast.makeText(this, "Profile coming soon", Toast.LENGTH_SHORT).show()
                    true
                }
                else -> false
            }
        }
    }

    private fun checkPermissionsAndStart() {
        // Check overlay permission
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this,
                "Please grant 'Display over other apps' permission",
                Toast.LENGTH_LONG).show()
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName"))
            startActivityForResult(intent, REQUEST_OVERLAY_PERMISSION)
            return
        }

        // Check usage stats permission
        if (!usageMonitor.hasUsageStatsPermission()) {
            Toast.makeText(this,
                "Please grant Usage Access permission",
                Toast.LENGTH_LONG).show()
            startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
            return
        }

        if (!isAccessibilityServiceEnabled()) {
            Toast.makeText(this, "Please enable FocusMode in Accessibility Settings", Toast.LENGTH_LONG).show()
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            return
        }
        // Go to configuration screen
        startActivity(Intent(this, FocusConfigurationActivity::class.java))
    }

    private fun endFocusSession() {
        FocusForegroundService.stopService(this)
        sessionManager.endSession()
        updateUI()
    }

    private fun updateUI() {
        val isActive = sessionManager.isFocusModeEnabled

        // Status indicator
        if (isActive) {
            binding.tvFocusStatus.text = "● FOCUS MODE ON"
            binding.tvFocusStatus.setTextColor(ContextCompat.getColor(this, R.color.green_active))
            binding.cardStatus.setCardBackgroundColor(ContextCompat.getColor(this, R.color.card_active_bg))
            binding.btnStartFocus.text = "End Focus Session"
            binding.btnStartFocus.backgroundTintList =
                ContextCompat.getColorStateList(this, R.color.red_stop)
            binding.layoutActiveSession.visibility = View.VISIBLE
            binding.layoutIdleHint.visibility = View.GONE
            updateTimerDisplay()
            handler.post(timerUpdateRunnable)
        } else {
            binding.tvFocusStatus.text = "○ FOCUS MODE OFF"
            binding.tvFocusStatus.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            binding.cardStatus.setCardBackgroundColor(ContextCompat.getColor(this, R.color.card_idle_bg))
            binding.btnStartFocus.text = "Start Focus Mode"
            binding.btnStartFocus.backgroundTintList =
                ContextCompat.getColorStateList(this, R.color.purple_primary)
            binding.layoutActiveSession.visibility = View.GONE
            binding.layoutIdleHint.visibility = View.VISIBLE
            handler.removeCallbacks(timerUpdateRunnable)
        }

        // Greeting
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        binding.tvGreeting.text = when {
            hour < 12 -> "Good Morning 🌤"
            hour < 17 -> "Good Afternoon ☀️"
            else -> "Good Evening 🌙"
        }

        // Blocked apps summary
        val packages = sessionManager.selectedAppPackages
        if (packages.isNotEmpty()) {
            binding.tvBlockedApps.text = "${packages.size} app${if (packages.size > 1) "s" else ""} blocked"
        } else {
            binding.tvBlockedApps.text = "No apps selected"
        }
    }

    private fun updateTimerDisplay() {
        val remaining = sessionManager.remainingTimeMs
        binding.tvTimer.text = FocusTimerManager.formatTime(remaining)
    }
    private fun isAccessibilityServiceEnabled(): Boolean {
        val expectedComponent = "${packageName}/.service.FocusAccessibilityService"
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabledServices.split(":").any { it.equals(expectedComponent, ignoreCase = true) }
    }
}
