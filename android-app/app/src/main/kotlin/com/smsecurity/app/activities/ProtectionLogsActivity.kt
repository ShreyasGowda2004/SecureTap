package com.smsecurity.app.activities

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.smsecurity.app.R
import com.smsecurity.app.adapters.ProtectionLogAdapter
import com.smsecurity.app.models.ProtectionLog
import com.smsecurity.app.utils.SecurityDataManager

class ProtectionLogsActivity : AppCompatActivity() {
    
    private lateinit var logsRecyclerView: RecyclerView
    private lateinit var protectionLogAdapter: ProtectionLogAdapter
    private lateinit var statusText: TextView
    private lateinit var summaryText: TextView
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_protection_logs)
        
        setupToolbar()
        initializeViews()
        loadProtectionLogs()
    }
    
    private fun setupToolbar() {
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "📝 Protection Logs"
    }
    
    private fun initializeViews() {
        statusText = findViewById(R.id.statusText)
        summaryText = findViewById(R.id.summaryText)
        logsRecyclerView = findViewById(R.id.logsRecyclerView)
        
        protectionLogAdapter = ProtectionLogAdapter(mutableListOf())
        logsRecyclerView.apply {
            adapter = protectionLogAdapter
            layoutManager = LinearLayoutManager(this@ProtectionLogsActivity)
        }
    }
    
    private fun loadProtectionLogs() {
        val protectionLogs = SecurityDataManager.getInstance(this).getProtectionLogs(this)
        
        statusText.text = "📊 Protection Activity"
        
        if (protectionLogs.isEmpty()) {
            // Show empty state
            summaryText.text = """
                🛡️ SecureTap Protection Active
                
                📊 Total Actions: 0
                📱 SMS Scanned: 0
                🚫 Threats Blocked: 0
                🔍 URLs Analyzed: 0
                
                💡 No activity yet. The system is ready to protect you!
                
                ⚡ Protection is running in the background.
            """.trimIndent()
            
            // Update RecyclerView with empty list
            protectionLogAdapter.updateLogs(emptyList())
        } else {
            // Calculate real statistics
            val totalActions = protectionLogs.size
            val smsScanned = protectionLogs.count { it.action == "SMS_SCANNED" }
            val threatsBlocked = protectionLogs.count { it.action == "THREAT_BLOCKED" }
            val urlsAnalyzed = protectionLogs.count { it.action == "URL_ANALYZED" }
            
            summaryText.text = """
                📊 Protection Activity Summary
                
                📊 Total Actions: $totalActions
                📱 SMS Scanned: $smsScanned
                🚫 Threats Blocked: $threatsBlocked
                🔍 URLs Analyzed: $urlsAnalyzed
                
                ⚡ Last Activity: ${protectionLogs.firstOrNull()?.timestamp ?: "None"}
                🛡️ System Status: Active and monitoring
            """.trimIndent()
            
            // Update RecyclerView with real data
            protectionLogAdapter.updateLogs(protectionLogs)
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}