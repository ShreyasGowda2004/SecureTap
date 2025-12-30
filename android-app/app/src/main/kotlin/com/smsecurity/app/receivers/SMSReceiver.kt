package com.smsecurity.app.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.telephony.SmsMessage
import android.util.Log
import com.smsecurity.app.ml.LocalMLDetector
import com.smsecurity.app.utils.URLExtractor
import com.smsecurity.app.utils.ProtectionLogManager
import com.smsecurity.app.utils.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * SMS receiver with integrated on-device ML threat detection
 * No backend required - 100% offline analysis
 */
class SMSReceiver : BroadcastReceiver() {
    companion object {
        private const val TAG = "SMSReceiver"
        private const val SMS_RECEIVED = "android.provider.Telephony.SMS_RECEIVED"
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
                        
                        Log.d(TAG, "📱 SMS received from: $sender")
                        
                        // Log SMS scanning activity
                        ProtectionLogManager.getInstance(context)
                            .logSMSScanned(sender ?: "Unknown", messageBody)
                        
                        // Initialize local ML detector
                        val mlDetector = LocalMLDetector(context)
                        
                        // Extract URLs from the message
                        val urls = URLExtractor.extractUrls(messageBody)
                        
                        if (urls.isNotEmpty()) {
                            Log.d(TAG, "🔍 Found ${urls.size} URLs in SMS - analyzing locally...")
                            
                            val notificationHelper = NotificationHelper(context)
                            
                            // Analyze each URL with on-device ML
                            urls.forEach { url ->
                                CoroutineScope(Dispatchers.IO).launch {
                                    try {
                                        val analysis = mlDetector.analyzeURL(url)
                                        
                                        CoroutineScope(Dispatchers.Main).launch {
                                            if (analysis.isMalicious) {
                                                notificationHelper.showThreatNotification(
                                                    url, 
                                                    sender ?: "Unknown", 
                                                    analysis.confidence / 100f
                                                )
                                                Log.w(TAG, "🚨 THREAT: $url (${analysis.confidence}% - ${analysis.threatLevel})")
                                                Log.w(TAG, "   Risk factors: ${analysis.riskFactors.joinToString(", ")}")
                                            } else {
                                                notificationHelper.showSafeUrlNotification(
                                                    url, 
                                                    sender ?: "Unknown"
                                                )
                                                Log.i(TAG, "✅ SAFE: $url (${analysis.confidence}%)")
                                            }
                                        }
                                        
                                        // Log URL analysis
                                        ProtectionLogManager.getInstance(context).logURLAnalyzed(
                                            url, 
                                            analysis.isMalicious, 
                                            analysis.threatLevel
                                        )
                                        
                                    } catch (e: Exception) {
                                        Log.e(TAG, "❌ Error analyzing URL: $url", e)
                                        CoroutineScope(Dispatchers.Main).launch {
                                            notificationHelper.showThreatNotification(
                                                url, 
                                                sender ?: "Unknown", 
                                                0.6f
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            // No URLs found - analyze SMS content for phishing patterns
                            CoroutineScope(Dispatchers.IO).launch {
                                try {
                                    val analysis = mlDetector.analyzeSMS(messageBody, sender ?: "Unknown")
                                    
                                    if (analysis.isMalicious && analysis.confidence > 70) {
                                        val notificationHelper = NotificationHelper(context)
                                        CoroutineScope(Dispatchers.Main).launch {
                                            notificationHelper.showThreatNotification(
                                                "SMS Content", 
                                                sender ?: "Unknown", 
                                                analysis.confidence / 100f
                                            )
                                        }
                                        Log.w(TAG, "🚨 SUSPICIOUS SMS from $sender: ${analysis.threatLevel}")
                                        Log.w(TAG, "   Risk factors: ${analysis.riskFactors.joinToString(", ")}")
                                    }
                                } catch (e: Exception) {
                                    Log.e(TAG, "❌ Error analyzing SMS content", e)
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "❌ Error processing SMS", e)
                }
            }
        }
    }
}