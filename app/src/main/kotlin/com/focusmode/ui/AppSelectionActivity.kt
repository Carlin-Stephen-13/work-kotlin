package com.focusmode.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.focusmode.R
import com.focusmode.databinding.ActivityAppSelectionBinding
import com.focusmode.manager.AppSelectionManager
import com.focusmode.manager.FocusSessionManager

class AppSelectionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAppSelectionBinding
    private lateinit var sessionManager: FocusSessionManager
    private lateinit var appManager: AppSelectionManager
    private lateinit var adapter: AppSelectionAdapter

    private var allApps: List<AppSelectionManager.AppInfo> = emptyList()
    private val selectedPackages = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAppSelectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = FocusSessionManager.getInstance(this)
        appManager = AppSelectionManager(this)

        selectedPackages.addAll(sessionManager.selectedAppPackages)

        setupToolbar()
        setupRecyclerView()
        setupSearch()
        setupSaveButton()
        loadApps()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        adapter = AppSelectionAdapter(emptyList(), selectedPackages) { packageName, checked ->
            if (checked) selectedPackages.add(packageName)
            else selectedPackages.remove(packageName)
            updateSaveButtonLabel()
        }
        binding.recyclerApps.layoutManager = LinearLayoutManager(this)
        binding.recyclerApps.adapter = adapter
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterApps(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun filterApps(query: String) {
        val filtered = if (query.isEmpty()) allApps
        else allApps.filter { it.appName.contains(query, ignoreCase = true) }
        adapter.updateList(filtered)
    }

    private fun setupSaveButton() {
        binding.btnSave.setOnClickListener {
            sessionManager.selectedAppPackages = selectedPackages.toList()
            finish()
        }
        updateSaveButtonLabel()
    }

    private fun updateSaveButtonLabel() {
        val count = selectedPackages.size
        binding.btnSave.text = if (count == 0) "Save (No apps selected)"
                                else "Save ($count app${if (count > 1) "s" else ""} selected)"
    }

    private fun loadApps() {
        binding.progressBar.visibility = View.VISIBLE
        Thread {
            val apps = appManager.getInstalledUserApps()
            runOnUiThread {
                allApps = apps
                adapter.updateList(apps)
                binding.progressBar.visibility = View.GONE
                if (apps.isEmpty()) {
                    binding.tvEmpty.visibility = View.VISIBLE
                }
            }
        }.start()
    }

    // ── Adapter ──────────────────────────────────────────────────────────────

    class AppSelectionAdapter(
        private var apps: List<AppSelectionManager.AppInfo>,
        private val selectedPackages: MutableSet<String>,
        private val onToggle: (String, Boolean) -> Unit
    ) : RecyclerView.Adapter<AppSelectionAdapter.AppViewHolder>() {

        inner class AppViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val icon: ImageView = view.findViewById(R.id.ivAppIcon)
            val name: TextView = view.findViewById(R.id.tvAppName)
            val packageTv: TextView = view.findViewById(R.id.tvPackageName)
            val checkbox: CheckBox = view.findViewById(R.id.cbSelected)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppViewHolder {
            val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_app, parent, false)
            return AppViewHolder(v)
        }

        override fun onBindViewHolder(holder: AppViewHolder, position: Int) {
            val app = apps[position]
            holder.icon.setImageDrawable(app.icon)
            holder.name.text = app.appName
            holder.packageTv.text = app.packageName
            holder.checkbox.setOnCheckedChangeListener(null)
            holder.checkbox.isChecked = selectedPackages.contains(app.packageName)
            holder.checkbox.setOnCheckedChangeListener { _, checked ->
                onToggle(app.packageName, checked)
            }
            holder.itemView.setOnClickListener {
                holder.checkbox.isChecked = !holder.checkbox.isChecked
            }
        }

        override fun getItemCount() = apps.size

        fun updateList(newList: List<AppSelectionManager.AppInfo>) {
            apps = newList
            notifyDataSetChanged()
        }
    }
}
