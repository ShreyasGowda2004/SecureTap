package com.smsecurity.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.smsecurity.app.data.PersistentLogManager
import com.smsecurity.app.utils.ProtectionLogManager

class MainActivity : AppCompatActivity() {
    companion object {
        private const val SMS_PERMISSION_REQUEST = 100
        private const val NOTIFICATION_PERMISSION_REQUEST = 101
    }
    
    // UI Components
    private lateinit var statusText: TextView
    private lateinit var statusDescription: TextView
    private lateinit var statusIcon: ImageView
    private lateinit var statusIndicator: View
    private lateinit var initializeButton: MaterialButton
    
    // Stats TextViews
    private lateinit var statSmsScanned: TextView
    private lateinit var statThreatsBlocked: TextView
    private lateinit var statUrlsAnalyzed: TextView
    private lateinit var statSafeUrls: TextView
    
    // Menu cards
    private lateinit var monitoringCard: MaterialCardView
    private lateinit var analysisCard: MaterialCardView
    private lateinit var settingsCard: MaterialCardView
    private lateinit var logsCard: MaterialCardView
    private lateinit var urlTestCard: MaterialCardView
    private lateinit var infoCard: MaterialCardView
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        initializeViews()
        setupClickListeners()
        checkPermissions()
        updateProtectionStatus()
        updateStatistics()
        logAppOpen()
    }
    
    private fun initializeViews() {
        // Status components
        statusText = findViewById(R.id.statusText)
        statusDescription = findViewById(R.id.statusDescription)
        statusIcon = findViewById(R.id.statusIcon)
        statusIndicator = findViewById(R.id.statusIndicator)
        
        // Buttons
        initializeButton = findViewById(R.id.initializeButton)
        
        // Stats TextViews
        statSmsScanned = findViewById(R.id.statSmsScanned)
        statThreatsBlocked = findViewById(R.id.statThreatsBlocked)
        statUrlsAnalyzed = findViewById(R.id.statUrlsAnalyzed)
        statSafeUrls = findViewById(R.id.statSafeUrls)
        
        // Menu cards
        monitoringCard = findViewById(R.id.monitoringCard)
        analysisCard = findViewById(R.id.analysisCard)
        settingsCard = findViewById(R.id.settingsCard)
        logsCard = findViewById(R.id.logsCard)
        urlTestCard = findViewById(R.id.urlTestCard)
        infoCard = findViewById(R.id.infoCard)
    }
    
    private fun updateStatistics() {
        val stats = PersistentLogManager.getInstance(this).getStatistics()
        statSmsScanned.text = stats.smsScanned.toString()
        statThreatsBlocked.text = stats.threatsBlocked.toString()
        statUrlsAnalyzed.text = stats.urlsAnalyzed.toString()
        statSafeUrls.text = stats.safeUrlsDetected.toString()
    }
    
    private fun logAppOpen() {
        PersistentLogManager.getInstance(this).incrementStat("app_open")
    }
    
    private fun setupClickListeners() {
        // Initialize Protection Button
        initializeButton.setOnClickListener {
            if (hasRequiredPermissions()) {
                startProtectionService()
            } else {
                requestPermissions()
            }
        }
        
        // Menu Cards
        monitoringCard.setOnClickListener {
            val intent = Intent(this, com.smsecurity.app.activities.RealTimeMonitoringActivity::class.java)
            startActivity(intent)
        }
        
        analysisCard.setOnClickListener {
            val intent = Intent(this, com.smsecurity.app.activities.ThreatAnalysisActivity::class.java)
            startActivity(intent)
        }
        
        settingsCard.setOnClickListener {
            val intent = Intent(this, com.smsecurity.app.activities.SecuritySettingsActivity::class.java)
            startActivity(intent)
        }
        
        logsCard.setOnClickListener {
            val intent = Intent(this, com.smsecurity.app.activities.ProtectionLogsActivity::class.java)
            startActivity(intent)
        }
        
        urlTestCard.setOnClickListener {
            val intent = Intent(this, com.smsecurity.app.activities.URLTestActivity::class.java)
            startActivity(intent)
        }
        
        // URL History Card
        findViewById<MaterialCardView>(R.id.urlHistoryCard)?.setOnClickListener {
            val intent = Intent(this, com.smsecurity.app.activities.URLHistoryActivity::class.java)
            startActivity(intent)
        }
        
        infoCard.setOnClickListener {
            showAppInfo()
        }
    }
    
    private fun hasRequiredPermissions(): Boolean {
        val smsPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS)
        val readSmsPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS)
        val notificationPermission = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
        } else {
            PackageManager.PERMISSION_GRANTED
        }
        
        return smsPermission == PackageManager.PERMISSION_GRANTED && 
               readSmsPermission == PackageManager.PERMISSION_GRANTED &&
               notificationPermission == PackageManager.PERMISSION_GRANTED
    }
    
    private fun checkPermissions() {
        if (!hasRequiredPermissions()) {
            updateProtectionStatus(false)
        } else {
            updateProtectionStatus(true)
        }
    }
    
    private fun requestPermissions() {
        val permissions = mutableListOf<String>()
        
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.RECEIVE_SMS)
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.READ_SMS)
        }
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        
        if (permissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, permissions.toTypedArray(), SMS_PERMISSION_REQUEST)
        }
    }
    
    private fun startProtectionService() {
        try {
            // Local ML is always active - no service needed
            updateProtectionStatus(true)
            showToast("🛡️ SecureTap protection activated (On-device ML)")
        } catch (e: Exception) {
            showToast("Failed to activate protection")
            updateProtectionStatus(false)
        }
    }
    
    private fun updateProtectionStatus(isActive: Boolean = hasRequiredPermissions()) {
        if (isActive) {
            statusText.text = getString(R.string.protection_active)
            statusDescription.text = getString(R.string.monitoring_sms)
            statusIcon.setImageResource(R.drawable.ic_shield_check)
            statusIcon.setColorFilter(getColor(R.color.cyber_success))
            statusIndicator.backgroundTintList = getColorStateList(R.color.cyber_success)
            initializeButton.text = "🔄 Refresh Status"
        } else {
            statusText.text = getString(R.string.protection_disabled)
            statusDescription.text = getString(R.string.grant_permissions)
            statusIcon.setImageResource(R.drawable.ic_security_shield)
            statusIcon.setColorFilter(getColor(R.color.cyber_accent))
            statusIndicator.backgroundTintList = getColorStateList(R.color.cyber_accent)
            initializeButton.text = getString(R.string.get_started)
        }
    }
    
    private fun showFeatureDialog(title: String, message: String) {
        MaterialAlertDialogBuilder(this, com.google.android.material.R.style.ThemeOverlay_Material3_MaterialAlertDialog)
            .setTitle("🔐 $title")
            .setMessage(message)
            .setIcon(R.drawable.ic_security_shield)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .setNeutralButton("Learn More") { _, _ -> 
                showToast("Feature documentation coming soon!")
            }
            .show()
    }
    
    private fun showAppInfo() {
        val stats = PersistentLogManager.getInstance(this).getStatistics()
        MaterialAlertDialogBuilder(this, com.google.android.material.R.style.ThemeOverlay_Material3_MaterialAlertDialog)
            .setTitle("🛡️ SecureTap v2.0")
            .setMessage("""
                Advanced SMS Security Protection
                
                ✨ What's New in v2.0:
                • Persistent log storage
                • Enhanced ML detection (97.7% accuracy)
                • Real-time URL scanning
                • Improved dark theme UI
                • Statistics dashboard
                
                📊 Your Stats:
                • App opened: ${stats.appOpenCount} times
                • SMS scanned: ${stats.smsScanned}
                • Threats blocked: ${stats.threatsBlocked}
                
                🔒 100% offline - your data never leaves your device
                
                "Tap Secure, Stay Safe"
            """.trimIndent())
            .setIcon(R.drawable.ic_security_shield)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .setNeutralButton("GitHub") { _, _ -> 
                showToast("GitHub: github.com/ShreyasGowda2004/SecureTap")
            }
            .show()
    }
    
    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
    
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        
        when (requestCode) {
            SMS_PERMISSION_REQUEST -> {
                if (grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                    startProtectionService()
                    showToast("✅ Permissions granted - Protection enabled")
                } else {
                    updateProtectionStatus(false)
                    showToast("⚠️ Permissions required for SMS protection")
                }
            }
        }
    }
    
    override fun onResume() {
        super.onResume()
        updateProtectionStatus()
        updateStatistics()
    }
}