package com.smsecurity.app.utils

import android.content.Context
import com.smsecurity.app.models.ProtectionLog
import java.text.SimpleDateFormat
import java.util.*

class ProtectionLogManager private constructor(private val context: Context) {
    
    private val protectionLogs = mutableListOf<ProtectionLog>()
    
    companion object {
        @Volatile
        private var INSTANCE: ProtectionLogManager? = null
        
        fun getInstance(context: Context): ProtectionLogManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ProtectionLogManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    fun logSMSScanned(sender: String, message: String) {
        val log = ProtectionLog(
            id = generateId(),
            action = "SMS_SCANNED",
            details = "Scanned SMS from $sender: ${message.take(50)}${if (message.length > 50) "..." else ""}",
            timestamp = getCurrentTimeString(),
            severity = "INFO"
        )
        addLog(log)
    }
    
    fun logURLAnalyzed(url: String, isBlocked: Boolean, riskLevel: String) {
        val log = ProtectionLog(
            id = generateId(),
            action = "URL_ANALYZED",
            details = "Analyzed URL: $url (Risk: $riskLevel)",
            timestamp = getCurrentTimeString(),
            severity = if (isBlocked) "HIGH" else "WARNING"
        )
        addLog(log)
    }
    
    fun logThreatBlocked(url: String, threatType: String) {
        val log = ProtectionLog(
            id = generateId(),
            action = "THREAT_BLOCKED",
            details = "Blocked $threatType: $url",
            timestamp = getCurrentTimeString(),
            severity = "HIGH"
        )
        addLog(log)
    }
    
    fun logNotificationSent(message: String) {
        val log = ProtectionLog(
            id = generateId(),
            action = "NOTIFICATION_SENT",
            details = "Security notification: $message",
            timestamp = getCurrentTimeString(),
            severity = "INFO"
        )
        addLog(log)
    }
    
    private fun addLog(log: ProtectionLog) {
        protectionLogs.add(0, log) // Add to beginning for latest first
        
        // Keep only last 100 entries
        if (protectionLogs.size > 100) {
            protectionLogs.removeAt(protectionLogs.size - 1)
        }
    }
    
    fun getAllProtectionLogs(): List<ProtectionLog> {
        return protectionLogs.toList()
    }
    
    fun getRecentProtectionLogs(limit: Int = 10): List<ProtectionLog> {
        return protectionLogs.take(limit)
    }
    
    private fun generateId(): String {
        return System.currentTimeMillis().toString()
    }
    
    private fun getCurrentTimeString(): String {
        val dateFormat = SimpleDateFormat("MMM dd, HH:mm:ss", Locale.getDefault())
        return dateFormat.format(Date())
    }
}