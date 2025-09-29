package com.smsecurity.app.activities

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.smsecurity.app.R
import com.smsecurity.app.adapters.ProtectionLogAdapter
import com.smsecurity.app.utils.SecurityDataManager

class RealTimeMonitoringActivity : AppCompatActivity() {
    
    private lateinit var lastScanTime: TextView
    private lateinit var todayScansCount: TextView
    private lateinit var threatsBlockedCount: TextView
    private lateinit var recentActivityRecyclerView: RecyclerView
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_realtime_monitoring)
        
        setupToolbar()
        initializeViews()
        loadMonitoringData()
    }
    
    private fun setupToolbar() {
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Real-Time Monitoring"
    }
    
    private fun initializeViews() {
        lastScanTime = findViewById(R.id.lastScanTime)
        todayScansCount = findViewById(R.id.todayScansCount)
        threatsBlockedCount = findViewById(R.id.threatsBlockedCount)
        recentActivityRecyclerView = findViewById(R.id.recentActivityRecyclerView)
        
        // Setup RecyclerView
        recentActivityRecyclerView.layoutManager = LinearLayoutManager(this)
    }
    
    private fun loadMonitoringData() {
        val securityDataManager = SecurityDataManager.getInstance(this)
        val protectionLogs = securityDataManager.getProtectionLogs(this)
        
        if (protectionLogs.isEmpty()) {
            // Empty state - system ready but no activity
            todayScansCount.text = "0"
            threatsBlockedCount.text = "0"
            lastScanTime.text = "🛡️ System Active - No activity yet"
            
            // Show empty adapter
            val adapter = ProtectionLogAdapter(mutableListOf())
            recentActivityRecyclerView.adapter = adapter
        } else {
            // Calculate real statistics from protection logs
            val totalScanned = protectionLogs.count { it.action == "SMS_SCANNED" }
            val totalBlocked = protectionLogs.count { it.action == "THREAT_BLOCKED" }
            
            todayScansCount.text = totalScanned.toString()
            threatsBlockedCount.text = totalBlocked.toString()
            
            // Show last scan time from most recent log
            lastScanTime.text = if (protectionLogs.isNotEmpty()) {
                "Last activity: ${protectionLogs.first().timestamp}"
            } else {
                "System monitoring - Ready"
            }
            
            // Show recent activity (limited to 5 items for real-time view)
            val recentLogs = protectionLogs.take(5)
            val adapter = ProtectionLogAdapter(recentLogs.toMutableList())
            recentActivityRecyclerView.adapter = adapter
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}