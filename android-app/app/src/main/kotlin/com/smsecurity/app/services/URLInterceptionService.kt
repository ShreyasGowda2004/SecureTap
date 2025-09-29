package com.smsecurity.app.services

import android.app.Service
import android.content.Intent
import android.net.Uri
import android.os.IBinder
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.smsecurity.app.api.SecurityApiClient
import com.smsecurity.app.models.URLAnalysisRequest
import com.smsecurity.app.models.URLAnalysisResponse
import com.smsecurity.app.models.ThreatLog
import com.smsecurity.app.utils.ThreatLogManager
import com.smsecurity.app.utils.ProtectionLogManager
import com.smsecurity.app.activities.ThreatWarningActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class URLInterceptionService : Service() {
    companion object {
        private const val TAG = "URLInterceptionService"
        const val ACTION_INTERCEPT_URL = "com.smsecurity.app.INTERCEPT_URL"
        const val EXTRA_URL = "url"
        const val EXTRA_SOURCE = "source"
    }
    
    private lateinit var apiClient: SecurityApiClient
    private lateinit var protectionLogManager: ProtectionLogManager
    private lateinit var threatLogManager: ThreatLogManager
    
    override fun onCreate() {
        super.onCreate()
        apiClient = SecurityApiClient()
        protectionLogManager = ProtectionLogManager.getInstance(this)
        threatLogManager = ThreatLogManager.getInstance(this)
        Log.d(TAG, "URL Interception Service created")
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.let { serviceIntent ->
            if (ACTION_INTERCEPT_URL == serviceIntent.action) {
                val url = serviceIntent.getStringExtra(EXTRA_URL) ?: ""
                val source = serviceIntent.getStringExtra(EXTRA_SOURCE) ?: "Unknown"
                
                if (url.isNotEmpty()) {
                    interceptAndAnalyzeURL(url, source)
                }
            }
        }
        return START_NOT_STICKY
    }
    
    private fun interceptAndAnalyzeURL(url: String, source: String) {
        Log.d(TAG, "Intercepting URL click: $url from $source")
        
        // Log URL interception
        protectionLogManager.logURLAnalyzed(url, false, "ANALYZING")
        
        // Show analyzing toast
        Toast.makeText(this, "🔍 SecureTap: Analyzing link safety...", Toast.LENGTH_SHORT).show()
        
        val request = URLAnalysisRequest().apply {
            this.url = url
            smsContent = "URL clicked from $source"
            senderInfo = source
        }
        
        apiClient.securityApi.analyzeUrl(request).enqueue(object : Callback<URLAnalysisResponse> {
            override fun onResponse(call: Call<URLAnalysisResponse>, response: Response<URLAnalysisResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val result = response.body()!!
                    handleURLAnalysisResult(result, url, source)
                } else {
                    Log.e(TAG, "URL analysis failed with code: ${response.code()}")
                    showGenericWarning(url, source)
                }
            }
            
            override fun onFailure(call: Call<URLAnalysisResponse>, t: Throwable) {
                Log.e(TAG, "Network error analyzing URL", t)
                showGenericWarning(url, source)
            }
        })
    }
    
    private fun handleURLAnalysisResult(result: URLAnalysisResponse, url: String, source: String) {
        val riskLevel = when {
            result.isMalicious && result.confidence > 0.8 -> "HIGH"
            result.isMalicious && result.confidence > 0.5 -> "MEDIUM"
            result.isMalicious -> "LOW"
            else -> "SAFE"
        }
        
        // Update protection log with analysis result
        protectionLogManager.logURLAnalyzed(url, result.isMalicious, riskLevel)
        
        if (result.isMalicious) {
            // Log threat blocked
            protectionLogManager.logThreatBlocked(url, riskLevel)
            
            // Show threat warning dialog
            showThreatWarning(result, url, source)
        } else {
            // Show safe link notification
            showSafeLinkNotification(url)
        }
    }
    
    private fun showThreatWarning(result: URLAnalysisResponse, url: String, source: String) {
        val alertIntent = Intent(this, ThreatWarningActivity::class.java).apply {
            putExtra("url", url)
            putExtra("source", source)
            putExtra("isMalicious", result.isMalicious)
            putExtra("confidence", result.confidence)
            putExtra("riskFactors", result.riskFactors.joinToString(", "))
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        startActivity(alertIntent)
        
        // Log notification sent
        protectionLogManager.logNotificationSent("Threat warning shown for: $url")
    }
    
    private fun showSafeLinkNotification(url: String) {
        Toast.makeText(this, "✅ SecureTap: Link appears safe to visit", Toast.LENGTH_LONG).show()
    }
    
    private fun showGenericWarning(url: String, source: String) {
        Toast.makeText(this, "⚠️ SecureTap: Unable to verify link safety. Proceed with caution.", Toast.LENGTH_LONG).show()
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
}