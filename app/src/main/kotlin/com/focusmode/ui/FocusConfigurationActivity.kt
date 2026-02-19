package com.focusmode.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.focusmode.databinding.ActivityFocusConfigurationBinding
import com.focusmode.manager.FocusSessionManager
import com.focusmode.manager.FocusTimerManager
import com.focusmode.service.FocusForegroundService

class FocusConfigurationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFocusConfigurationBinding
    private lateinit var sessionManager: FocusSessionManager

    private var selectedDurationMs: Long = FocusTimerManager.minutesToMillis(30)
    private var isCustomMode = false

    companion object {
        const val REQUEST_APP_SELECTION = 200
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFocusConfigurationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = FocusSessionManager.getInstance(this)
        selectedDurationMs = sessionManager.focusSessionDuration

        setupToolbar()
        setupDurationChips()
        setupCustomInput()
        setupAppSelectionButton()
        setupStartButton()
        updateSelectedAppsLabel()
        syncDurationToUI()
    }

    override fun onResume() {
        super.onResume()
        updateSelectedAppsLabel()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupDurationChips() {
        val chipMap = mapOf(
            binding.chip15 to FocusTimerManager.minutesToMillis(15),
            binding.chip30 to FocusTimerManager.minutesToMillis(30),
            binding.chip45 to FocusTimerManager.minutesToMillis(45),
            binding.chip60 to FocusTimerManager.minutesToMillis(60)
        )

        chipMap.forEach { (chip, durationMs) ->
            chip.setOnClickListener {
                isCustomMode = false
                selectedDurationMs = durationMs
                binding.layoutCustomDuration.alpha = 0.4f
                binding.etCustomMinutes.isEnabled = false
            }
        }
    }

    private fun setupCustomInput() {
        binding.chipCustom.setOnClickListener {
            isCustomMode = true
            binding.layoutCustomDuration.alpha = 1.0f
            binding.etCustomMinutes.isEnabled = true
            binding.etCustomMinutes.requestFocus()
        }

        binding.etCustomMinutes.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val minutes = s?.toString()?.toIntOrNull()
                if (minutes != null && minutes > 0) {
                    selectedDurationMs = FocusTimerManager.minutesToMillis(minutes)
                }
            }
        })
    }

    private fun setupAppSelectionButton() {
        binding.btnSelectApps.setOnClickListener {
            val intent = Intent(this, AppSelectionActivity::class.java)
            startActivityForResult(intent, REQUEST_APP_SELECTION)
        }
    }

    private fun setupStartButton() {
        binding.btnStartSession.setOnClickListener {
            val packages = sessionManager.selectedAppPackages

            if (packages.isEmpty()) {
                Toast.makeText(this,
                    "Please select at least one app to block",
                    Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val duration = if (isCustomMode) {
                val customMinutes = binding.etCustomMinutes.text?.toString()?.toIntOrNull()
                if (customMinutes == null || customMinutes <= 0) {
                    Toast.makeText(this, "Enter a valid duration", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                FocusTimerManager.minutesToMillis(customMinutes)
            } else {
                selectedDurationMs
            }

            sessionManager.startSession(duration, packages)
            FocusForegroundService.startService(this)

            Toast.makeText(this, "Focus session started! 🎯", Toast.LENGTH_SHORT).show()

            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
            finish()
        }
    }

    private fun updateSelectedAppsLabel() {
        val count = sessionManager.selectedAppPackages.size
        binding.tvSelectedAppsCount.text = if (count == 0) {
            "No apps selected — tap to choose"
        } else {
            "$count app${if (count > 1) "s" else ""} selected"
        }
    }

    private fun syncDurationToUI() {
        // Default to 30-min chip selected
        binding.chipGroup.check(binding.chip30.id)
        binding.layoutCustomDuration.alpha = 0.4f
        binding.etCustomMinutes.isEnabled = false
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_APP_SELECTION) {
            updateSelectedAppsLabel()
        }
    }
}
