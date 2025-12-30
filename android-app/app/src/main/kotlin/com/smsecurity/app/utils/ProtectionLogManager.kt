package com.smsecurity.app.utils

import android.content.Context
import com.smsecurity.app.data.PersistentLogManager
import com.smsecurity.app.models.ProtectionLog
import java.text.SimpleDateFormat
import java.util.*

/**
 * Manager for protection activity logs
 * Uses PersistentLogManager for reliable storage across app restarts
 */
class ProtectionLogManager private constructor(private val context: Context) {
    
    private val persistentManager = PersistentLogManager.getInstance(context)
    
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
        persistentManager.saveProtectionLog(log)
    }
    
    fun logURLAnalyzed(url: String, isBlocked: Boolean, riskLevel: String) {
        val severity = when {
            isBlocked -> "HIGH"
            riskLevel.lowercase() in listOf("medium", "suspicious") -> "WARNING"
            else -> "INFO"
        }
        
        val log = ProtectionLog(
            id = generateId(),
            action = "URL_ANALYZED",
            details = "Analyzed URL: $url (Risk: $riskLevel, Blocked: $isBlocked)",
            timestamp = getCurrentTimeString(),
            severity = severity
        )
        persistentManager.saveProtectionLog(log)
        
        // Also increment safe URL counter if not blocked
        if (!isBlocked) {
            persistentManager.incrementStat("safe_urls")
        }
    }
    
    fun logThreatBlocked(url: String, threatType: String) {
        val log = ProtectionLog(
            id = generateId(),
            action = "THREAT_BLOCKED",
            details = "⚠️ Blocked $threatType threat: $url",
            timestamp = getCurrentTimeString(),
            severity = "HIGH"
        )
        persistentManager.saveProtectionLog(log)
    }
    
    fun logNotificationSent(message: String) {
        val log = ProtectionLog(
            id = generateId(),
            action = "NOTIFICATION_SENT",
            details = "Security notification: $message",
            timestamp = getCurrentTimeString(),
            severity = "INFO"
        )
        persistentManager.saveProtectionLog(log)
    }
    
    fun logAppEvent(event: String, details: String, severity: String = "INFO") {
        val log = ProtectionLog(
            id = generateId(),
            action = event,
            details = details,
            timestamp = getCurrentTimeString(),
            severity = severity
        )
        persistentManager.saveProtectionLog(log)
    }
    
    fun getAllProtectionLogs(): List<ProtectionLog> {
        return persistentManager.getProtectionLogs()
    }
    
    fun getRecentProtectionLogs(limit: Int = 10): List<ProtectionLog> {
        return persistentManager.getRecentProtectionLogs(limit)
    }
    
    fun clearLogs() {
        persistentManager.clearProtectionLogs()
    }
    
    private fun generateId(): String {
        return System.currentTimeMillis().toString()
    }
    
    private fun getCurrentTimeString(): String {
        val dateFormat = SimpleDateFormat("MMM dd, HH:mm:ss", Locale.getDefault())
        return dateFormat.format(Date())
    }
}