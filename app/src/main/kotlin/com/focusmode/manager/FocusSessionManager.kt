package com.focusmode.manager

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * FocusSessionManager
 * Central source of truth for all Focus Mode session state.
 * Backed by SharedPreferences so state survives process death.
 */
class FocusSessionManager private constructor(context: Context) {

    companion object {
        private const val PREFS_NAME = "focus_session_prefs"
        private const val KEY_IS_FOCUS_ENABLED = "isFocusModeEnabled"
        private const val KEY_SELECTED_PACKAGES = "selectedAppPackages"
        private const val KEY_SESSION_DURATION = "focusSessionDuration"
        private const val KEY_SESSION_END_TIME = "sessionEndTime"
        private const val KEY_SESSION_START_TIME = "sessionStartTime"

        @Volatile
        private var instance: FocusSessionManager? = null

        fun getInstance(context: Context): FocusSessionManager {
            return instance ?: synchronized(this) {
                instance ?: FocusSessionManager(context.applicationContext).also { instance = it }
            }
        }
    }

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    // ── Focus Mode Active State ──────────────────────────────────────────────

    var isFocusModeEnabled: Boolean
        get() = prefs.getBoolean(KEY_IS_FOCUS_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_IS_FOCUS_ENABLED, value).apply()

    // ── Selected Packages ────────────────────────────────────────────────────

    var selectedAppPackages: List<String>
        get() {
            val json = prefs.getString(KEY_SELECTED_PACKAGES, null) ?: return emptyList()
            val type = object : TypeToken<List<String>>() {}.type
            return gson.fromJson(json, type) ?: emptyList()
        }
        set(value) {
            prefs.edit().putString(KEY_SELECTED_PACKAGES, gson.toJson(value)).apply()
        }

    // ── Session Duration ─────────────────────────────────────────────────────

    /** Duration in milliseconds */
    var focusSessionDuration: Long
        get() = prefs.getLong(KEY_SESSION_DURATION, 30 * 60 * 1000L)
        set(value) = prefs.edit().putLong(KEY_SESSION_DURATION, value).apply()

    // ── Session Timing ───────────────────────────────────────────────────────

    var sessionStartTime: Long
        get() = prefs.getLong(KEY_SESSION_START_TIME, 0L)
        set(value) = prefs.edit().putLong(KEY_SESSION_START_TIME, value).apply()

    var sessionEndTime: Long
        get() = prefs.getLong(KEY_SESSION_END_TIME, 0L)
        set(value) = prefs.edit().putLong(KEY_SESSION_END_TIME, value).apply()

    // ── Computed Properties ──────────────────────────────────────────────────

    val remainingTimeMs: Long
        get() = if (!isFocusModeEnabled) 0L
                else maxOf(0L, sessionEndTime - System.currentTimeMillis())

    val isSessionExpired: Boolean
        get() = isFocusModeEnabled && System.currentTimeMillis() >= sessionEndTime

    // ── Session Lifecycle ────────────────────────────────────────────────────

    fun startSession(durationMs: Long, packages: List<String>) {
        val now = System.currentTimeMillis()
        prefs.edit()
            .putBoolean(KEY_IS_FOCUS_ENABLED, true)
            .putString(KEY_SELECTED_PACKAGES, gson.toJson(packages))
            .putLong(KEY_SESSION_DURATION, durationMs)
            .putLong(KEY_SESSION_START_TIME, now)
            .putLong(KEY_SESSION_END_TIME, now + durationMs)
            .apply()
    }

    fun endSession() {
        prefs.edit()
            .putBoolean(KEY_IS_FOCUS_ENABLED, false)
            .putLong(KEY_SESSION_END_TIME, 0L)
            .putLong(KEY_SESSION_START_TIME, 0L)
            .apply()
    }

    fun isAppBlocked(packageName: String): Boolean {
        return isFocusModeEnabled && selectedAppPackages.contains(packageName)
    }
}
