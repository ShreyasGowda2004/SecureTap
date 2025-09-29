package com.smsecurity.app.activities

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.smsecurity.app.R
import com.smsecurity.app.adapters.ProtectionLogAdapter
import com.smsecurity.app.models.ThreatLog
import com.smsecurity.app.models.ProtectionLog
import com.smsecurity.app.utils.SecurityDataManager

class ThreatAnalysisActivity : AppCompatActivity() {
    
    private lateinit var threatRecyclerView: RecyclerView
    private lateinit var threatLogAdapter: ProtectionLogAdapter
    private lateinit var statusText: TextView
    private lateinit var summaryText: TextView
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_threat_analysis)
        
        setupToolbar()
        initializeViews()
        loadThreatData()
    }
    
    private fun setupToolbar() {
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "🔍 Threat Analysis"
    }
    
    private fun initializeViews() {
        statusText = findViewById(R.id.statusText)
        summaryText = findViewById(R.id.summaryText)
        threatRecyclerView = findViewById(R.id.threatRecyclerView)
        
        threatLogAdapter = ProtectionLogAdapter(mutableListOf())
        threatRecyclerView.apply {
            adapter = threatLogAdapter
            layoutManager = LinearLayoutManager(this@ThreatAnalysisActivity)
        }
    }
    
    private fun loadThreatData() {
        val securityDataManager = SecurityDataManager.getInstance(this)
        val threatLogs = securityDataManager.getDetectedThreats(this)
        
        if (threatLogs.isEmpty()) {
            // Show empty state
            statusText.text = "📊 Analysis Summary"
            summaryText.text = """
                🛡️ SecureTap Protection Active
                
                📊 Total Threats Detected: 0
                🚫 Threats Blocked: 0
                ✅ Protection Rate: 100%
                
                💡 No threats detected yet. Send some test SMS to see the system in action!
                
                ⚡ Your device is actively protected against SMS-based threats.
            """.trimIndent()
            
            // Show empty RecyclerView
            threatLogAdapter.updateLogs(emptyList())
        } else {
            // Update summary with real data
            val totalThreats = threatLogs.size
            val blockedUrls = threatLogs.count { it.isHighRisk() }
            val highRiskThreats = threatLogs.count { it.riskLevel == "Phishing" }
            
            statusText.text = "📊 Analysis Summary"
            summaryText.text = """
                🛡️ Threat Analysis Summary
                
                📊 Total Threats Detected: $totalThreats
                🚫 Threats Blocked: $blockedUrls
                ✅ Protection Rate: ${if (totalThreats > 0) (blockedUrls * 100 / totalThreats) else 100}%
                
                🔍 Recent threat patterns:
                • Banking phishing attempts: ${threatLogs.count { it.message.contains("bank", true) }}
                • Cryptocurrency scams: ${threatLogs.count { it.message.contains("crypto", true) }}
                • Lottery/Prize scams: ${threatLogs.count { it.message.contains("winner", true) || it.message.contains("prize", true) }}
                
                ⚡ Last scan: ${threatLogs.firstOrNull()?.getFormattedTimestamp() ?: "Never"}
            """.trimIndent()
            
            // Update RecyclerView with real threat data converted to ProtectionLog format
            val protectionLogs = threatLogs.map { threat ->
                ProtectionLog(
                    id = threat.id.toString(),
                    action = if (threat.isHighRisk()) "THREAT_BLOCKED" else "URL_ANALYZED",
                    details = "${threat.riskLevel} detected: ${threat.message.take(50)}${if (threat.message.length > 50) "..." else ""}",
                    timestamp = threat.getFormattedTimestamp(),
                    severity = when(threat.riskLevel.lowercase()) {
                        "phishing" -> "HIGH"
                        "suspicious" -> "WARNING"
                        else -> "INFO"
                    }
                )
            }
            threatLogAdapter.updateLogs(protectionLogs)
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}