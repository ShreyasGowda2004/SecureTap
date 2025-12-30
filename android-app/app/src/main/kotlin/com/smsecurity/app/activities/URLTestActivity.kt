package com.smsecurity.app.activities

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.android.material.button.MaterialButton
import com.smsecurity.app.R
import com.smsecurity.app.ml.LocalMLDetector
import com.smsecurity.app.utils.ProtectionLogManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Activity for manually testing URLs against the ML detector
 */
class URLTestActivity : AppCompatActivity() {
    
    private lateinit var urlInput: EditText
    private lateinit var scanButton: MaterialButton
    private lateinit var progressBar: ProgressBar
    private lateinit var resultCard: CardView
    private lateinit var resultIcon: ImageView
    private lateinit var resultTitle: TextView
    private lateinit var resultRiskLevel: TextView
    private lateinit var resultConfidence: TextView
    private lateinit var resultFactors: TextView
    private lateinit var quickTestSafe: Button
    private lateinit var quickTestPhishing: Button
    private lateinit var mlDetector: LocalMLDetector
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_url_test)
        
        setupToolbar()
        initializeViews()
        setupClickListeners()
        
        mlDetector = LocalMLDetector(this)
    }
    
    private fun setupToolbar() {
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "🔍 URL Scanner"
    }
    
    private fun initializeViews() {
        urlInput = findViewById(R.id.urlInput)
        scanButton = findViewById(R.id.scanButton)
        progressBar = findViewById(R.id.progressBar)
        resultCard = findViewById(R.id.resultCard)
        resultIcon = findViewById(R.id.resultIcon)
        resultTitle = findViewById(R.id.resultTitle)
        resultRiskLevel = findViewById(R.id.resultRiskLevel)
        resultConfidence = findViewById(R.id.resultConfidence)
        resultFactors = findViewById(R.id.resultFactors)
        quickTestSafe = findViewById(R.id.quickTestSafe)
        quickTestPhishing = findViewById(R.id.quickTestPhishing)
        
        // Initially hide result card
        resultCard.visibility = View.GONE
    }
    
    private fun setupClickListeners() {
        scanButton.setOnClickListener {
            val url = urlInput.text.toString().trim()
            if (url.isEmpty()) {
                Toast.makeText(this, "Please enter a URL to scan", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            // Add http:// if not present
            val fullUrl = if (!url.startsWith("http://") && !url.startsWith("https://")) {
                "https://$url"
            } else {
                url
            }
            
            scanURL(fullUrl)
        }
        
        quickTestSafe.setOnClickListener {
            urlInput.setText("https://www.google.com/search")
            scanURL("https://www.google.com/search")
        }
        
        quickTestPhishing.setOnClickListener {
            urlInput.setText("http://paypa1-secure.tk/login/verify")
            scanURL("http://paypa1-secure.tk/login/verify")
        }
    }
    
    private fun scanURL(url: String) {
        // Show loading state
        progressBar.visibility = View.VISIBLE
        resultCard.visibility = View.GONE
        scanButton.isEnabled = false
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val analysis = mlDetector.analyzeURL(url)
                
                // Log the analysis
                ProtectionLogManager.getInstance(this@URLTestActivity).logURLAnalyzed(
                    url,
                    analysis.isMalicious,
                    analysis.threatLevel
                )
                
                withContext(Dispatchers.Main) {
                    displayResult(url, analysis)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@URLTestActivity,
                        "Error scanning URL: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                    progressBar.visibility = View.GONE
                    scanButton.isEnabled = true
                }
            }
        }
    }
    
    private fun displayResult(url: String, analysis: LocalMLDetector.ThreatAnalysis) {
        progressBar.visibility = View.GONE
        resultCard.visibility = View.VISIBLE
        scanButton.isEnabled = true
        
        // Set result based on threat level
        when {
            !analysis.isMalicious && analysis.threatLevel == "SAFE" -> {
                resultCard.setCardBackgroundColor(getColor(R.color.cyber_safe))
                resultIcon.setImageResource(R.drawable.ic_shield_check)
                resultTitle.text = "✅ SAFE URL"
                resultTitle.setTextColor(getColor(R.color.white))
            }
            !analysis.isMalicious && analysis.threatLevel == "LOW" -> {
                resultCard.setCardBackgroundColor(getColor(R.color.cyber_info))
                resultIcon.setImageResource(R.drawable.ic_info)
                resultTitle.text = "ℹ️ LOW RISK"
                resultTitle.setTextColor(getColor(R.color.white))
            }
            analysis.isMalicious && analysis.threatLevel == "MEDIUM" -> {
                resultCard.setCardBackgroundColor(getColor(R.color.cyber_warning))
                resultIcon.setImageResource(R.drawable.ic_warning)
                resultTitle.text = "⚠️ SUSPICIOUS"
                resultTitle.setTextColor(getColor(R.color.cyber_bg_primary))
            }
            else -> {
                resultCard.setCardBackgroundColor(getColor(R.color.cyber_phishing))
                resultIcon.setImageResource(R.drawable.ic_security_warning)
                resultTitle.text = "🚨 PHISHING DETECTED"
                resultTitle.setTextColor(getColor(R.color.white))
            }
        }
        
        resultRiskLevel.text = "Threat Level: ${analysis.threatLevel}"
        resultConfidence.text = "Confidence: ${analysis.confidence.toInt()}%"
        
        val factorsText = if (analysis.riskFactors.isNotEmpty()) {
            "Risk Factors:\n" + analysis.riskFactors.joinToString("\n") { "• $it" }
        } else {
            "No risk factors detected"
        }
        resultFactors.text = factorsText
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
