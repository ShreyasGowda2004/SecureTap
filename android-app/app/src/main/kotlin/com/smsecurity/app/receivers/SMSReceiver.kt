package com.smsecurity.app.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.telephony.SmsMessage
import android.util.Log
import com.smsecurity.app.services.URLAnalysisService
import com.smsecurity.app.utils.URLExtractor
import com.smsecurity.app.utils.ProtectionLogManager
import com.smsecurity.app.utils.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.net.URL
import java.net.HttpURLConnection
import org.json.JSONObject

class SMSReceiver : BroadcastReceiver() {
    companion object {
        private const val TAG = "SMSReceiver"
        private const val SMS_RECEIVED = "android.provider.Telephony.SMS_RECEIVED"
        private const val ML_BACKEND_URL = "http://10.0.2.2:8000/analyze" // Android emulator host access
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (SMS_RECEIVED == intent.action) {
            val bundle = intent.extras
            bundle?.let { extras ->
                try {
                    val pdus = extras.get("pdus") as Array<*>?
                    val format = extras.getString("format")
                    pdus?.forEach { pdu ->
                        val smsMessage = if (format != null) {
                            SmsMessage.createFromPdu(pdu as ByteArray, format)
                        } else {
                            @Suppress("DEPRECATION")
                            SmsMessage.createFromPdu(pdu as ByteArray)
                        }
                        val sender = smsMessage.displayOriginatingAddress
                        val messageBody = smsMessage.displayMessageBody
                        
                        Log.d(TAG, "SMS received from: $sender")
                        Log.d(TAG, "Message: $messageBody")
                        
                        // Log SMS scanning activity
                        ProtectionLogManager.getInstance(context)
                            .logSMSScanned(sender ?: "Unknown", messageBody)
                        
                        // Extract URLs from the message
                        val urls = URLExtractor.extractUrls(messageBody)
                        
                        if (urls.isNotEmpty()) {
                            Log.d(TAG, "Found ${urls.size} URLs in SMS")
                            
                            // Analyze each URL and show notifications
                            val notificationHelper = NotificationHelper(context)
                            
                            urls.forEach { url ->
                                // Use coroutine for network call
                                CoroutineScope(Dispatchers.IO).launch {
                                    try {
                                        val analysisResult = analyzeUrlWithBackend(url, messageBody)
                                        
                                        CoroutineScope(Dispatchers.Main).launch {
                                            if (analysisResult.isMalicious) {
                                                notificationHelper.showThreatNotification(
                                                    url, 
                                                    sender ?: "Unknown", 
                                                    analysisResult.confidence
                                                )
                                                Log.w(TAG, "🚨 THREAT DETECTED: $url (${(analysisResult.confidence * 100).toInt()}%)")
                                            } else {
                                                notificationHelper.showSafeUrlNotification(
                                                    url, 
                                                    sender ?: "Unknown"
                                                )
                                                Log.i(TAG, "✅ SAFE URL: $url")
                                            }
                                        }
                                        
                                        // Log URL analysis
                                        ProtectionLogManager.getInstance(context).logURLAnalyzed(
                                            url, 
                                            analysisResult.isMalicious, 
                                            if (analysisResult.isMalicious) "HIGH" else "SAFE"
                                        )
                                        
                                    } catch (e: Exception) {
                                        Log.e(TAG, "Error analyzing URL: $url", e)
                                        // Fallback: treat as potentially suspicious
                                        CoroutineScope(Dispatchers.Main).launch {
                                            notificationHelper.showThreatNotification(url, sender ?: "Unknown", 0.7f)
                                        }
                                    }
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error processing SMS", e)
                }
            }
        }
    }
    
    private data class AnalysisResult(val isMalicious: Boolean, val confidence: Float)
    
    private fun analyzeUrlWithBackend(url: String, smsContent: String): AnalysisResult {
        Log.d(TAG, "🌐 Attempting backend analysis for: $url")
        return try {
            val connection = URL(ML_BACKEND_URL).openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.connectTimeout = 5000 // 5 second timeout
            connection.readTimeout = 10000 // 10 second read timeout
            connection.doOutput = true
            
            val requestData = JSONObject().apply {
                put("url", url)
                put("sms_content", smsContent)
            }
            
            Log.d(TAG, "📤 Sending request to backend: ${requestData}")
            
            connection.outputStream.use { os ->
                os.write(requestData.toString().toByteArray())
            }
            
            val responseCode = connection.responseCode
            Log.d(TAG, "📥 Backend response code: $responseCode")
            
            if (responseCode == 200) {
                val response = connection.inputStream.bufferedReader().readText()
                val jsonResponse = JSONObject(response)
                
                Log.d(TAG, "📥 Backend response: $response")
                
                val result = AnalysisResult(
                    isMalicious = jsonResponse.getBoolean("is_malicious"),
                    confidence = jsonResponse.getDouble("confidence").toFloat()
                )
                
                Log.d(TAG, "✅ Backend analysis complete: malicious=${result.isMalicious}, confidence=${result.confidence}")
                result
            } else {
                Log.e(TAG, "❌ Backend returned error: $responseCode")
                // Fallback analysis
                Log.d(TAG, "🔄 Falling back to local analysis")
                analyzeUrlLocally(url)
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Backend analysis failed: ${e.message}", e)
            // Fallback analysis
            Log.d(TAG, "🔄 Falling back to local analysis")
            analyzeUrlLocally(url)
        }
    }
    
    private fun analyzeUrlLocally(url: String): AnalysisResult {
        Log.d(TAG, "🔍 Local analysis for URL: $url")
        
        // Basic local analysis using the same logic as the app
        val legitimateDomains = setOf(
            "google.com", "youtube.com", "facebook.com", "amazon.com", "wikipedia.org",
            "twitter.com", "instagram.com", "linkedin.com", "reddit.com", "apple.com",
            "microsoft.com", "github.com", "stackoverflow.com", "netflix.com", "spotify.com",
            "ebay.com", "paypal.com", "dropbox.com", "adobe.com", "salesforce.com",
            "chase.com", "bankofamerica.com", "wellsfargo.com", "visa.com", "mastercard.com"
        )
        
        val urlLower = url.lowercase().trim()
        Log.d(TAG, "🔍 Checking URL (cleaned): $urlLower")
        
        // Check if it's a legitimate domain - improved logic
        val isLegitimate = legitimateDomains.any { domain ->
            val checks = listOf(
                urlLower.contains("www.$domain"),
                urlLower.contains("://$domain"),
                urlLower.contains(".$domain/"),
                urlLower.contains("://$domain/"),
                urlLower.contains("www.$domain/"),
                // Handle cases like https://www.apple.com/support
                urlLower.matches(Regex(".*[:/]www\\.$domain[/].*")),
                urlLower.matches(Regex(".*[:/]$domain[/].*"))
            )
            val result = checks.any { it }
            if (result) {
                Log.d(TAG, "✅ Found legitimate domain: $domain in $urlLower")
            }
            result
        }
        
        if (isLegitimate) {
            Log.d(TAG, "✅ SAFE - Legitimate domain detected")
            return AnalysisResult(isMalicious = false, confidence = 0.05f)
        }
        
        // Check for suspicious patterns
        val suspiciousPatterns = listOf(
            "urgent-", "fake-", "secure-verify", "suspended-", "alert-",
            "paypa1", "arnazon", "app1e", "microsooft", "goog1e", "facebok",
            "phishing", "scam", "urgent-verify", "account-suspended"
        )
        
        val phishingScore = suspiciousPatterns.count { urlLower.contains(it) }
        val hasUrgentWords = listOf("urgent", "suspended", "verify", "confirm", "alert").any { urlLower.contains(it) }
        
        return if (phishingScore > 0 || hasUrgentWords) {
            Log.w(TAG, "🚨 THREAT - Suspicious patterns detected")
            AnalysisResult(isMalicious = true, confidence = 0.9f)
        } else {
            Log.i(TAG, "⚠️ UNKNOWN - No clear indicators")
            AnalysisResult(isMalicious = false, confidence = 0.3f)
        }
    }
}