package com.focusmode.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import com.focusmode.databinding.ActivityBlockOverlayBinding
import com.focusmode.manager.FocusSessionManager
import com.focusmode.manager.FocusTimerManager

/**
 * BlockOverlayActivity
 * Displayed when the user opens a blocked app during a focus session.
 *
 * Shows:
 *  - "Focus Mode Active" message
 *  - Motivational copy
 *  - Remaining session time
 *  - Auto-redirects to home screen after 2 seconds
 *  - Manual "Go Back" button to immediately return home
 */
class BlockOverlayActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_BLOCKED_PACKAGE = "extra_blocked_package"
        private const val AUTO_REDIRECT_DELAY_MS = 2500L
    }

    private lateinit var binding: ActivityBlockOverlayBinding
    private lateinit var sessionManager: FocusSessionManager
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Draw over everything
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
        )

        binding = ActivityBlockOverlayBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = FocusSessionManager.getInstance(this)

        setupUI()
        scheduleAutoRedirect()
    }

    private fun setupUI() {
        val remaining = sessionManager.remainingTimeMs
        binding.tvRemainingTime.text = "⏱ ${FocusTimerManager.formatTime(remaining)} remaining"

        binding.btnGoBack.setOnClickListener {
            goHome()
        }
    }

    private fun scheduleAutoRedirect() {
        handler.postDelayed({
            if (!isFinishing) goHome()
        }, AUTO_REDIRECT_DELAY_MS)
    }

    private fun goHome() {
        handler.removeCallbacksAndMessages(null)
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(homeIntent)
        finish()
    }

    override fun onBackPressed() {
        // Prevent back navigation — user must use our button
        goHome()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }
}
