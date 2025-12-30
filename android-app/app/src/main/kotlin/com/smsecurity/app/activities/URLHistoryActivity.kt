package com.smsecurity.app.activities

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayout
import com.smsecurity.app.R
import com.smsecurity.app.data.PersistentLogManager
import java.text.SimpleDateFormat
import java.util.*

/**
 * URL History Activity - Shows all scanned URLs with their analysis results
 */
class URLHistoryActivity : AppCompatActivity() {
    
    private lateinit var persistentLogManager: PersistentLogManager
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyView: View
    private lateinit var tabLayout: TabLayout
    private lateinit var statsText: TextView
    private lateinit var clearButton: MaterialButton
    
    private var adapter: URLHistoryAdapter? = null
    private var currentFilter = "all"
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_url_history)
        
        persistentLogManager = PersistentLogManager.getInstance(this)
        
        initializeViews()
        setupTabs()
        loadData()
    }
    
    private fun initializeViews() {
        recyclerView = findViewById(R.id.recyclerView)
        emptyView = findViewById(R.id.emptyView)
        tabLayout = findViewById(R.id.tabLayout)
        statsText = findViewById(R.id.statsText)
        clearButton = findViewById(R.id.clearButton)
        
        recyclerView.layoutManager = LinearLayoutManager(this)
        
        clearButton.setOnClickListener {
            showClearConfirmation()
        }
        
        // Back button
        findViewById<ImageView>(R.id.backButton).setOnClickListener {
            finish()
        }
    }
    
    private fun setupTabs() {
        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentFilter = when (tab?.position) {
                    0 -> "all"
                    1 -> "safe"
                    2 -> "threats"
                    else -> "all"
                }
                loadData()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }
    
    private fun loadData() {
        val allScans = persistentLogManager.getURLScanHistory()
        
        val filteredScans = when (currentFilter) {
            "safe" -> allScans.filter { !it.isMalicious }
            "threats" -> allScans.filter { it.isMalicious }
            else -> allScans
        }
        
        // Update stats
        val safeCount = allScans.count { !it.isMalicious }
        val threatCount = allScans.count { it.isMalicious }
        statsText.text = "Total: ${allScans.size} | Safe: $safeCount | Threats: $threatCount"
        
        if (filteredScans.isEmpty()) {
            recyclerView.visibility = View.GONE
            emptyView.visibility = View.VISIBLE
        } else {
            recyclerView.visibility = View.VISIBLE
            emptyView.visibility = View.GONE
            adapter = URLHistoryAdapter(filteredScans)
            recyclerView.adapter = adapter
        }
    }
    
    private fun showClearConfirmation() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Clear History?")
            .setMessage("Are you sure you want to clear all URL scan history? This cannot be undone.")
            .setPositiveButton("Clear") { _, _ ->
                persistentLogManager.clearURLHistory()
                loadData()
            }
            .setNegativeButton("Cancel") { _, _ -> }
            .show()
    }
    
    override fun onResume() {
        super.onResume()
        loadData()
    }
    
    // Adapter for URL History
    inner class URLHistoryAdapter(
        private val items: List<PersistentLogManager.URLScanEntry>
    ) : RecyclerView.Adapter<URLHistoryAdapter.ViewHolder>() {
        
        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val card: MaterialCardView = view.findViewById(R.id.urlCard)
            val statusIcon: ImageView = view.findViewById(R.id.statusIcon)
            val urlText: TextView = view.findViewById(R.id.urlText)
            val domainText: TextView = view.findViewById(R.id.domainText)
            val threatLevel: TextView = view.findViewById(R.id.threatLevel)
            val timeText: TextView = view.findViewById(R.id.timeText)
            val actionText: TextView = view.findViewById(R.id.actionText)
        }
        
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_url_history, parent, false)
            return ViewHolder(view)
        }
        
        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            
            holder.urlText.text = item.url
            holder.domainText.text = item.domain
            
            // Format timestamp
            val dateFormat = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
            holder.timeText.text = dateFormat.format(Date(item.timestamp))
            
            // Set status
            if (item.isMalicious) {
                holder.statusIcon.setImageResource(R.drawable.ic_warning)
                holder.statusIcon.setColorFilter(ContextCompat.getColor(holder.itemView.context, R.color.cyber_danger))
                holder.threatLevel.text = item.threatLevel
                holder.threatLevel.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.cyber_danger))
                holder.card.strokeColor = ContextCompat.getColor(holder.itemView.context, R.color.cyber_danger)
            } else {
                holder.statusIcon.setImageResource(R.drawable.ic_shield_check)
                holder.statusIcon.setColorFilter(ContextCompat.getColor(holder.itemView.context, R.color.cyber_safe))
                holder.threatLevel.text = "SAFE"
                holder.threatLevel.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.cyber_safe))
                holder.card.strokeColor = ContextCompat.getColor(holder.itemView.context, R.color.cyber_border)
            }
            
            // User action
            holder.actionText.text = when (item.userAction) {
                "blocked" -> "🛡️ Blocked"
                "allowed" -> "✓ Allowed"
                "allowed_risky" -> "⚠️ Allowed (Risk)"
                "dismissed" -> "Dismissed"
                else -> "Pending"
            }
        }
        
        override fun getItemCount() = items.size
    }
}
