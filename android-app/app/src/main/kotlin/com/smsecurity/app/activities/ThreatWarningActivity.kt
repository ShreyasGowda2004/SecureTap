package com.smsecurity.app.activities

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.smsecurity.app.R
import com.smsecurity.app.data.PersistentLogManager
import com.smsecurity.app.ml.LocalMLDetector
import com.smsecurity.app.models.ThreatLog
import com.smsecurity.app.utils.ProtectionLogManager
import com.smsecurity.app.utils.ThreatLogManager
import java.net.URL

/**
 * Enhanced Threat Warning Activity with ML-powered URL analysis
 * Intercepts URLs before opening in browser and provides security verification
 */
class ThreatWarningActivity : AppCompatActivity() {
    
    private lateinit var persistentLogManager: PersistentLogManager
    private lateinit var protectionLogManager: ProtectionLogManager
    private lateinit var threatLogManager: ThreatLogManager
    private lateinit var mlDetector: LocalMLDetector
    
    // UI Components
    private lateinit var headerCard: MaterialCardView
    private lateinit var statusIcon: ImageView
    private lateinit var titleText: TextView
    private lateinit var subtitleText: TextView
    private lateinit var urlText: TextView
    private lateinit var domainText: TextView
    private lateinit var threatLevelText: TextView
    private lateinit var confidenceText: TextView
    private lateinit var confidenceBar: ProgressBar
    private lateinit var riskFactorsLayout: LinearLayout
    private lateinit var proceedButton: MaterialButton
    private lateinit var blockButton: MaterialButton
    private lateinit var reportButton: MaterialButton
    private lateinit var loadingOverlay: View
    private lateinit var loadingText: TextView
    
    private var targetUrl: String = ""
    private var source: String = "browser"
    private var scanId: String = ""
    private var isMalicious: Boolean = false
    private var confidence: Float = 0f
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Make activity full screen with transparent status bar
        window.apply {
            addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            statusBarColor = Color.TRANSPARENT
        }
        
        setContentView(R.layout.activity_threat_warning)
        
        // Initialize managers
        persistentLogManager = PersistentLogManager.getInstance(this)
        protectionLogManager = ProtectionLogManager.getInstance(this)
        threatLogManager = ThreatLogManager.getInstance(this)
        mlDetector = LocalMLDetector(this)
        
        initializeViews()
        setupButtons()
        
        // Handle back button
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                showExitConfirmation()
            }
        })
        
        // Check if this is a URL intent (clicked from Messages app)
        val incomingUrl = intent.data?.toString()
        if (incomingUrl != null) {
            source = "browser"
            analyzeAndDisplayURL(incomingUrl)
        } else {
            // Called from within app with extras
            targetUrl = intent.getStringExtra("url") ?: ""
            source = intent.getStringExtra("source") ?: "manual"
            if (targetUrl.isNotEmpty()) {
                analyzeAndDisplayURL(targetUrl)
            } else {
                finish()
            }
        }
    }
    
    private fun initializeViews() {
        headerCard = findViewById(R.id.headerCard)
        statusIcon = findViewById(R.id.statusIcon)
        titleText = findViewById(R.id.titleText)
        subtitleText = findViewById(R.id.subtitleText)
        urlText = findViewById(R.id.urlText)
        domainText = findViewById(R.id.domainText)
        threatLevelText = findViewById(R.id.threatLevelText)
        confidenceText = findViewById(R.id.confidenceText)
        confidenceBar = findViewById(R.id.confidenceBar)
        riskFactorsLayout = findViewById(R.id.riskFactorsLayout)
        proceedButton = findViewById(R.id.proceedButton)
        blockButton = findViewById(R.id.blockButton)
        reportButton = findViewById(R.id.reportButton)
        loadingOverlay = findViewById(R.id.loadingOverlay)
        loadingText = findViewById(R.id.loadingText)
    }
    
    private fun showLoading(show: Boolean, message: String = "Analyzing URL...") {
        loadingOverlay.visibility = if (show) View.VISIBLE else View.GONE
        loadingText.text = message
    }
    
    private fun analyzeAndDisplayURL(url: String) {
        targetUrl = url
        showLoading(true, "🔍 Analyzing URL with AI...")
        
        // Run analysis on background thread
        Thread {
            val analysis = mlDetector.analyzeURL(url)
            
            // Extract domain
            val domain = try {
                URL(url).host
            } catch (e: Exception) {
                url
            }
            
            // Save to persistent storage (URL Scan History)
            val scanEntry = PersistentLogManager.URLScanEntry(
                url = url,
                domain = domain,
                isMalicious = analysis.isMalicious,
                confidence = analysis.confidence,
                threatLevel = analysis.threatLevel,
                riskFactors = analysis.riskFactors,
                source = source
            )
            scanId = scanEntry.id
            persistentLogManager.saveURLScan(scanEntry)
            
            // Also save to Protection Logs (for Real-Time Monitoring & Protection Logs)
            protectionLogManager.logURLAnalyzed(url, analysis.isMalicious, analysis.threatLevel)
            
            // If malicious, save to Threat Logs (for Threat Analysis)
            if (analysis.isMalicious) {
                val threatLog = ThreatLog(
                    id = System.currentTimeMillis(),
                    url = url,
                    riskLevel = analysis.threatLevel,
                    confidence = analysis.confidence,
                    sender = domain,
                    message = "Malicious URL detected: $url",
                    timestamp = System.currentTimeMillis(),
                    recommendations = analysis.riskFactors
                )
                threatLogManager.saveThreatLog(threatLog)
                
                // Also log threat blocked to protection logs
                protectionLogManager.logThreatBlocked(url, analysis.threatLevel)
            }
            
            // Update UI on main thread
            runOnUiThread {
                showLoading(false)
                displayAnalysisResult(url, domain, analysis)
            }
        }.start()
    }
    
    private fun displayAnalysisResult(
        url: String, 
        domain: String, 
        analysis: LocalMLDetector.ThreatAnalysis
    ) {
        isMalicious = analysis.isMalicious
        confidence = analysis.confidence
        
        // Display URL info
        urlText.text = url
        domainText.text = "Domain: $domain"
        
        // Update confidence display
        confidenceText.text = "${analysis.confidence.toInt()}%"
        confidenceBar.progress = analysis.confidence.toInt()
        
        // Update UI based on threat level
        when (analysis.threatLevel) {
            "SAFE" -> {
                setUIForSafe()
                threatLevelText.text = "✅ SAFE"
            }
            "LOW" -> {
                setUIForLowRisk()
                threatLevelText.text = "⚠️ LOW RISK"
            }
            "MEDIUM" -> {
                setUIForMediumRisk()
                threatLevelText.text = "⚠️ MEDIUM RISK"
            }
            "HIGH" -> {
                setUIForHighRisk()
                threatLevelText.text = "🚨 HIGH RISK"
            }
            else -> {
                setUIForUnknown()
                threatLevelText.text = "❓ UNKNOWN"
            }
        }
        
        // Display risk factors
        displayRiskFactors(analysis.riskFactors)
    }
    
    private fun setUIForSafe() {
        val safeColor = ContextCompat.getColor(this, R.color.cyber_safe)
        headerCard.setCardBackgroundColor(ContextCompat.getColor(this, R.color.cyber_bg_card))
        statusIcon.setImageResource(R.drawable.ic_shield_check)
        statusIcon.setColorFilter(safeColor)
        titleText.text = "Verified Safe Link"
        titleText.setTextColor(safeColor)
        subtitleText.text = "This URL has been verified as safe by SecureTap AI"
        confidenceBar.progressTintList = android.content.res.ColorStateList.valueOf(safeColor)
        
        proceedButton.text = "✅ Open in Browser"
        proceedButton.setBackgroundColor(safeColor)
        blockButton.text = "Cancel"
    }
    
    private fun setUIForLowRisk() {
        val warningColor = ContextCompat.getColor(this, R.color.cyber_info)
        headerCard.setCardBackgroundColor(ContextCompat.getColor(this, R.color.cyber_bg_card))
        statusIcon.setImageResource(R.drawable.ic_security_shield)
        statusIcon.setColorFilter(warningColor)
        titleText.text = "Low Risk Detected"
        titleText.setTextColor(warningColor)
        subtitleText.text = "Minor concerns detected. Proceed with caution."
        confidenceBar.progressTintList = android.content.res.ColorStateList.valueOf(warningColor)
        
        proceedButton.text = "⚠️ Proceed Anyway"
        proceedButton.setBackgroundColor(warningColor)
        blockButton.text = "🛡️ Stay Safe"
    }
    
    private fun setUIForMediumRisk() {
        val warningColor = ContextCompat.getColor(this, R.color.cyber_warning)
        headerCard.setCardBackgroundColor(ContextCompat.getColor(this, R.color.cyber_bg_card))
        statusIcon.setImageResource(R.drawable.ic_warning)
        statusIcon.setColorFilter(warningColor)
        titleText.text = "⚠️ Suspicious Link"
        titleText.setTextColor(warningColor)
        subtitleText.text = "This URL shows suspicious patterns. We recommend blocking."
        confidenceBar.progressTintList = android.content.res.ColorStateList.valueOf(warningColor)
        
        proceedButton.text = "⚠️ Proceed Anyway"
        proceedButton.setBackgroundColor(warningColor)
        blockButton.text = "🛡️ Block & Protect"
    }
    
    private fun setUIForHighRisk() {
        val dangerColor = ContextCompat.getColor(this, R.color.cyber_danger)
        headerCard.setCardBackgroundColor(ContextCompat.getColor(this, R.color.cyber_bg_card))
        statusIcon.setImageResource(R.drawable.ic_warning)
        statusIcon.setColorFilter(dangerColor)
        titleText.text = "🚨 DANGER: Malicious Link!"
        titleText.setTextColor(dangerColor)
        subtitleText.text = "HIGH RISK - Potential phishing/scam detected!"
        confidenceBar.progressTintList = android.content.res.ColorStateList.valueOf(dangerColor)
        
        proceedButton.text = "⚠️ Proceed (Dangerous)"
        proceedButton.setBackgroundColor(dangerColor)
        blockButton.text = "🛡️ BLOCK NOW"
    }
    
    private fun setUIForUnknown() {
        val unknownColor = ContextCompat.getColor(this, R.color.cyber_text_secondary)
        headerCard.setCardBackgroundColor(ContextCompat.getColor(this, R.color.cyber_bg_card))
        statusIcon.setImageResource(R.drawable.ic_security_shield)
        statusIcon.setColorFilter(unknownColor)
        titleText.text = "Unable to Verify"
        titleText.setTextColor(unknownColor)
        subtitleText.text = "Could not analyze this URL. Proceed with caution."
        confidenceBar.progressTintList = android.content.res.ColorStateList.valueOf(unknownColor)
        
        proceedButton.text = "Proceed"
        blockButton.text = "Cancel"
    }
    
    private fun displayRiskFactors(factors: List<String>) {
        riskFactorsLayout.removeAllViews()
        
        factors.forEach { factor ->
            val factorView = TextView(this).apply {
                text = "• $factor"
                setTextColor(ContextCompat.getColor(context, R.color.cyber_text_secondary))
                textSize = 14f
                setPadding(0, 8, 0, 8)
            }
            riskFactorsLayout.addView(factorView)
        }
    }
    
    private fun setupButtons() {
        blockButton.setOnClickListener {
            // Update action in persistent storage
            if (scanId.isNotEmpty()) {
                persistentLogManager.updateURLScanAction(scanId, "blocked")
            }
            finish()
        }
        
        proceedButton.setOnClickListener {
            if (isMalicious && confidence > 70f) {
                // Show strong warning for high-risk URLs
                showHighRiskWarning()
            } else if (isMalicious) {
                // Show moderate warning
                showModerateRiskWarning()
            } else {
                // Safe URL - open directly
                openURLInBrowser()
            }
        }
        
        reportButton.setOnClickListener {
            showReportDialog()
        }
    }
    
    private fun showHighRiskWarning() {
        AlertDialog.Builder(this)
            .setTitle("🚨 DANGER - Are You Sure?")
            .setMessage(
                "SecureTap AI has detected this as a HIGH RISK malicious link.\n\n" +
                "⚠️ This could be a phishing site\n" +
                "⚠️ Your data may be stolen\n" +
                "⚠️ Malware could be installed\n\n" +
                "Are you absolutely sure you want to continue?"
            )
            .setPositiveButton("Yes, I understand the risk") { _, _ ->
                if (scanId.isNotEmpty()) {
                    persistentLogManager.updateURLScanAction(scanId, "allowed_risky")
                }
                openURLInBrowser()
            }
            .setNegativeButton("No, keep me safe") { _, _ ->
                if (scanId.isNotEmpty()) {
                    persistentLogManager.updateURLScanAction(scanId, "blocked")
                }
                finish()
            }
            .setCancelable(false)
            .show()
    }
    
    private fun showModerateRiskWarning() {
        AlertDialog.Builder(this)
            .setTitle("⚠️ Proceed with Caution")
            .setMessage(
                "This URL shows some suspicious patterns.\n\n" +
                "Do you want to continue?"
            )
            .setPositiveButton("Yes, proceed") { _, _ ->
                if (scanId.isNotEmpty()) {
                    persistentLogManager.updateURLScanAction(scanId, "allowed")
                }
                openURLInBrowser()
            }
            .setNegativeButton("Cancel") { _, _ -> }
            .show()
    }
    
    private fun showReportDialog() {
        AlertDialog.Builder(this)
            .setTitle("📝 Report this URL")
            .setMessage("Help improve SecureTap by reporting your feedback:")
            .setPositiveButton("Report as Safe") { _, _ ->
                if (scanId.isNotEmpty()) {
                    persistentLogManager.updateURLScanAction(scanId, "reported_safe")
                }
                showToast("Thank you for your feedback!")
            }
            .setNegativeButton("Confirm Malicious") { _, _ ->
                if (scanId.isNotEmpty()) {
                    persistentLogManager.updateURLScanAction(scanId, "reported_malicious")
                }
                showToast("Thank you for your feedback!")
            }
            .setNeutralButton("Cancel") { _, _ -> }
            .show()
    }
    
    private fun showExitConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Exit Security Check?")
            .setMessage("Are you sure you want to dismiss this security warning?")
            .setPositiveButton("Yes") { _, _ ->
                if (scanId.isNotEmpty()) {
                    persistentLogManager.updateURLScanAction(scanId, "dismissed")
                }
                finish()
            }
            .setNegativeButton("No") { _, _ -> }
            .show()
    }
    
    private fun openURLInBrowser() {
        try {
            // Create intent to open in browser, excluding our app
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl))
            browserIntent.addCategory(Intent.CATEGORY_BROWSABLE)
            
            // Exclude our app from the chooser
            browserIntent.setPackage(null)
            
            // Start activity
            startActivity(browserIntent)
        } catch (e: Exception) {
            showToast("Unable to open URL")
        }
        finish()
    }
    
    private fun showToast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }
}
