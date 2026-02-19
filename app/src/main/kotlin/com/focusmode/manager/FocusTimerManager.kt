package com.focusmode.manager

import android.os.CountDownTimer

/**
 * FocusTimerManager
 * Manages the countdown timer for the active focus session.
 * Calls onTick every second and onFinish when time is up.
 */
class FocusTimerManager {

    private var countDownTimer: CountDownTimer? = null

    interface TimerCallback {
        fun onTick(remainingMillis: Long)
        fun onFinish()
    }

    fun startTimer(durationMillis: Long, callback: TimerCallback) {
        cancelTimer()
        countDownTimer = object : CountDownTimer(durationMillis, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                callback.onTick(millisUntilFinished)
            }
            override fun onFinish() {
                callback.onFinish()
            }
        }.start()
    }

    fun cancelTimer() {
        countDownTimer?.cancel()
        countDownTimer = null
    }

    companion object {
        fun formatTime(millis: Long): String {
            val totalSeconds = millis / 1000
            val hours = totalSeconds / 3600
            val minutes = (totalSeconds % 3600) / 60
            val seconds = totalSeconds % 60
            return if (hours > 0) {
                String.format("%02d:%02d:%02d", hours, minutes, seconds)
            } else {
                String.format("%02d:%02d", minutes, seconds)
            }
        }

        fun minutesToMillis(minutes: Int): Long = minutes * 60 * 1000L
    }
}
