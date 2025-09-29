package com.smsecurity.app.services

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import com.smsecurity.app.api.SecurityApiClient
import com.smsecurity.app.models.URLAnalysisRequest
import com.smsecurity.app.models.URLAnalysisResponse
import com.smsecurity.app.models.ThreatLog
import com.smsecurity.app.utils.ThreatLogManager
import com.smsecurity.app.utils.ProtectionLogManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class URLAnalysisService : Service() {
    companion object {
        private const val TAG = "URLAnalysisService"
    }
    
    private lateinit var apiClient: SecurityApiClient
    private lateinit var threatLogManager: ThreatLogManager
    private lateinit var protectionLogManager: ProtectionLogManager
    
    override fun onCreate() {
        super.onCreate()
        apiClient = SecurityApiClient()
        threatLogManager = ThreatLogManager.getInstance(this)
        protectionLogManager = ProtectionLogManager.getInstance(this)
        Log.d(TAG, "URL Analysis Service created")
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.let { serviceIntent ->
            val urls = serviceIntent.getStringArrayExtra("urls")
            val sender = serviceIntent.getStringExtra("sender") ?: ""
            val message = serviceIntent.getStringExtra("message") ?: ""
            val timestamp = serviceIntent.getLongExtra("timestamp", System.currentTimeMillis())
            
            urls?.forEach { url ->
                analyzeURL(url, sender, message, timestamp)
            }
        }
        return START_NOT_STICKY
    }
    
    private fun analyzeURL(url: String, sender: String, message: String, timestamp: Long) {
        Log.d(TAG, "Analyzing URL: $url")
        
        val request = URLAnalysisRequest().apply {
            this.url = url
            smsContent = message
            senderInfo = sender
        }
        
        apiClient.securityApi.analyzeUrl(request).enqueue(object : Callback<URLAnalysisResponse> {
            override fun onResponse(call: Call<URLAnalysisResponse>, response: Response<URLAnalysisResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val analysisResult = response.body()!!
                    handleAnalysisResult(analysisResult, sender, message, timestamp)
                } else {
                    Log.e(TAG, "API call failed with code: ${response.code()}")
                    handleAnalysisFailure(url, sender, message, timestamp)
                }
            }
            
            override fun onFailure(call: Call<URLAnalysisResponse>, t: Throwable) {
                Log.e(TAG, "Network error analyzing URL", t)
                handleAnalysisFailure(url, sender, message, timestamp)
            }
        })
    }
    
    private fun handleAnalysisResult(
        result: URLAnalysisResponse, 
        sender: String, 
        message: String, 
        timestamp: Long
    ) {
        Log.d(TAG, "Analysis result - URL: ${result.url}, Malicious: ${result.isMalicious}")
        
        // Determine risk level from boolean result
        val riskLevel = when {
            result.isMalicious && result.confidence > 0.7 -> "Phishing"
            result.isMalicious && result.confidence > 0.4 -> "Suspicious"
            else -> "Safe"
        }
        
        // Log URL analysis activity
        protectionLogManager.logURLAnalyzed(result.url, result.isMalicious, riskLevel)
        
        // Create threat log entry
        val threatLog = ThreatLog().apply {
            url = result.url
            this.riskLevel = riskLevel
            confidence = result.confidence
            this.sender = sender
            this.message = message
            this.timestamp = timestamp
            recommendations = result.riskFactors // Use risk factors as recommendations
        }
        
        // Store in local database
        threatLogManager.saveThreatLog(threatLog)
        
        // Show notification if threat detected
        if (result.isMalicious) {
            // Log threat blocking activity
            protectionLogManager.logThreatBlocked(result.url, riskLevel)
            
            val notificationIntent = Intent(this, NotificationService::class.java).apply {
                putExtra("threatLog", threatLog)
            }
            startService(notificationIntent)
        }
    }
    
    private fun handleAnalysisFailure(url: String, sender: String, message: String, timestamp: Long) {
        // Create a basic threat log for failed analysis
        val threatLog = ThreatLog().apply {
            this.url = url
            riskLevel = "Unknown"
            confidence = 0.0f
            this.sender = sender
            this.message = message
            this.timestamp = timestamp
            error = "Analysis failed - network error"
        }
        
        threatLogManager.saveThreatLog(threatLog)
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
}