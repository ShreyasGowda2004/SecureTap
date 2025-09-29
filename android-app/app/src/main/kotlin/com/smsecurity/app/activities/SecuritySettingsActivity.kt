package com.smsecurity.app.activities

import android.os.Bundle
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.smsecurity.app.R
import com.smsecurity.app.utils.SecurityPreferences

class SecuritySettingsActivity : AppCompatActivity() {
    
    private lateinit var realTimeSwitch: Switch
    private lateinit var notificationSwitch: Switch
    private lateinit var autoBlockSwitch: Switch
    private lateinit var threatLevelSpinner: androidx.appcompat.widget.AppCompatSpinner
    private lateinit var statusText: TextView
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_security_settings)
        
        setupToolbar()
        initializeViews()
        loadSettings()
        setupListeners()
    }
    
    private fun setupToolbar() {
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "⚙️ Security Settings"
    }
    
    private fun initializeViews() {
        realTimeSwitch = findViewById(R.id.realTimeSwitch)
        notificationSwitch = findViewById(R.id.notificationSwitch)
        autoBlockSwitch = findViewById(R.id.autoBlockSwitch)
        statusText = findViewById(R.id.statusText)
    }
    
    private fun loadSettings() {
        val prefs = SecurityPreferences.getInstance(this)
        
        realTimeSwitch.isChecked = prefs.isRealTimeProtectionEnabled()
        notificationSwitch.isChecked = prefs.areNotificationsEnabled()
        autoBlockSwitch.isChecked = prefs.isAutoBlockEnabled()
        
        updateStatusText()
    }
    
    private fun setupListeners() {
        val prefs = SecurityPreferences.getInstance(this)
        
        realTimeSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.setRealTimeProtection(isChecked)
            updateStatusText()
        }
        
        notificationSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.setNotificationsEnabled(isChecked)
            updateStatusText()
        }
        
        autoBlockSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.setAutoBlockEnabled(isChecked)
            updateStatusText()
        }
    }
    
    private fun updateStatusText() {
        val protectionLevel = when {
            realTimeSwitch.isChecked && autoBlockSwitch.isChecked -> "🛡️ Maximum Protection"
            realTimeSwitch.isChecked -> "🔍 Active Monitoring"
            else -> "⚠️ Basic Protection"
        }
        
        statusText.text = """
            Current Protection Level: $protectionLevel
            
            Settings Status:
            • Real-time Scanning: ${if (realTimeSwitch.isChecked) "Enabled" else "Disabled"}
            • Threat Notifications: ${if (notificationSwitch.isChecked) "Enabled" else "Disabled"}  
            • Auto-block URLs: ${if (autoBlockSwitch.isChecked) "Enabled" else "Disabled"}
        """.trimIndent()
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}