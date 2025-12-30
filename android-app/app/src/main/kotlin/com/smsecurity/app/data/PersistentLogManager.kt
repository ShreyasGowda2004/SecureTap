package com.smsecurity.app.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.smsecurity.app.models.ProtectionLog
import com.smsecurity.app.models.ThreatLog
import java.text.SimpleDateFormat
import java.util.*

/**
 * Persistent storage manager for all app logs and statistics
 * Uses SharedPreferences with JSON serialization for reliable persistence
 */
class PersistentLogManager private constructor(private val context: Context) {
    
    private val gson = Gson()
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    
    companion object {
        private const val PREFS_NAME = "securetap_logs"
        private const val KEY_PROTECTION_LOGS = "protection_logs"
        private const val KEY_THREAT_LOGS = "threat_logs"
        private const val KEY_URL_SCAN_HISTORY = "url_scan_history"
        private const val KEY_STATS = "app_statistics"
        private const val KEY_SETTINGS = "app_settings"
        private const val MAX_LOGS = 1000
        private const val MAX_URL_HISTORY = 500
        
        @Volatile
        private var INSTANCE: PersistentLogManager? = null
        
        fun getInstance(context: Context): PersistentLogManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: PersistentLogManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    // ==================== URL Scan History ====================
    
    data class URLScanEntry(
        val id: String = UUID.randomUUID().toString(),
        val url: String,
        val domain: String,
        val timestamp: Long = System.currentTimeMillis(),
        val isMalicious: Boolean,
        val confidence: Float,
        val threatLevel: String,
        val riskFactors: List<String>,
        val source: String, // "sms", "browser", "manual"
        val userAction: String = "pending" // "allowed", "blocked", "pending"
    )
    
    fun saveURLScan(entry: URLScanEntry) {
        val history = getURLScanHistory().toMutableList()
        history.add(0, entry)
        
        if (history.size > MAX_URL_HISTORY) {
            history.removeAt(history.size - 1)
        }
        
        val json = gson.toJson(history)
        prefs.edit().putString(KEY_URL_SCAN_HISTORY, json).apply()
        
        // Update stats
        incrementStat("urls_analyzed")
        if (!entry.isMalicious) {
            incrementStat("safe_urls")
        } else {
            incrementStat("threats_blocked")
        }
    }
    
    fun getURLScanHistory(): List<URLScanEntry> {
        val json = prefs.getString(KEY_URL_SCAN_HISTORY, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<URLScanEntry>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    fun getRecentURLScans(limit: Int = 50): List<URLScanEntry> {
        return getURLScanHistory().take(limit)
    }
    
    fun getMaliciousURLs(): List<URLScanEntry> {
        return getURLScanHistory().filter { it.isMalicious }
    }
    
    fun getSafeURLs(): List<URLScanEntry> {
        return getURLScanHistory().filter { !it.isMalicious }
    }
    
    fun updateURLScanAction(id: String, action: String) {
        val history = getURLScanHistory().toMutableList()
        val index = history.indexOfFirst { it.id == id }
        if (index != -1) {
            val entry = history[index]
            history[index] = entry.copy(userAction = action)
            val json = gson.toJson(history)
            prefs.edit().putString(KEY_URL_SCAN_HISTORY, json).apply()
        }
    }
    
    fun clearURLHistory() {
        prefs.edit().remove(KEY_URL_SCAN_HISTORY).apply()
    }
    
    // ==================== Protection Logs ====================
    
    fun saveProtectionLog(log: ProtectionLog) {
        val logs = getProtectionLogs().toMutableList()
        logs.add(0, log) // Add to beginning
        
        // Keep only recent logs
        if (logs.size > MAX_LOGS) {
            logs.removeAt(logs.size - 1)
        }
        
        val json = gson.toJson(logs)
        prefs.edit().putString(KEY_PROTECTION_LOGS, json).apply()
        
        // Update statistics
        incrementStat("total_actions")
        when (log.action) {
            "SMS_SCANNED" -> incrementStat("sms_scanned")
            "URL_ANALYZED" -> incrementStat("urls_analyzed")
            "THREAT_BLOCKED" -> incrementStat("threats_blocked")
            "NOTIFICATION_SENT" -> incrementStat("notifications_sent")
        }
    }
    
    fun getProtectionLogs(): List<ProtectionLog> {
        val json = prefs.getString(KEY_PROTECTION_LOGS, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<ProtectionLog>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    fun getRecentProtectionLogs(limit: Int = 50): List<ProtectionLog> {
        return getProtectionLogs().take(limit)
    }
    
    fun clearProtectionLogs() {
        prefs.edit().remove(KEY_PROTECTION_LOGS).apply()
    }
    
    // ==================== Threat Logs ====================
    
    fun saveThreatLog(log: ThreatLog) {
        val logs = getThreatLogs().toMutableList()
        logs.add(0, log)
        
        if (logs.size > MAX_LOGS) {
            logs.removeAt(logs.size - 1)
        }
        
        val json = gson.toJson(logs)
        prefs.edit().putString(KEY_THREAT_LOGS, json).apply()
        
        // Update threat statistics
        if (log.isHighRisk()) {
            incrementStat("high_risk_threats")
        }
    }
    
    fun getThreatLogs(): List<ThreatLog> {
        val json = prefs.getString(KEY_THREAT_LOGS, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<ThreatLog>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    fun getHighRiskThreats(): List<ThreatLog> {
        return getThreatLogs().filter { it.isHighRisk() }
    }
    
    fun clearThreatLogs() {
        prefs.edit().remove(KEY_THREAT_LOGS).apply()
    }
    
    // ==================== Statistics ====================
    
    data class AppStatistics(
        var totalActions: Int = 0,
        var smsScanned: Int = 0,
        var urlsAnalyzed: Int = 0,
        var threatsBlocked: Int = 0,
        var notificationsSent: Int = 0,
        var highRiskThreats: Int = 0,
        var safeUrlsDetected: Int = 0,
        var lastScanTime: Long = 0,
        var appOpenCount: Int = 0,
        var protectionDays: Int = 0
    )
    
    fun getStatistics(): AppStatistics {
        val json = prefs.getString(KEY_STATS, null) ?: return AppStatistics()
        return try {
            gson.fromJson(json, AppStatistics::class.java) ?: AppStatistics()
        } catch (e: Exception) {
            AppStatistics()
        }
    }
    
    fun incrementStat(statName: String) {
        val stats = getStatistics()
        when (statName) {
            "total_actions" -> stats.totalActions++
            "sms_scanned" -> stats.smsScanned++
            "urls_analyzed" -> stats.urlsAnalyzed++
            "threats_blocked" -> stats.threatsBlocked++
            "notifications_sent" -> stats.notificationsSent++
            "high_risk_threats" -> stats.highRiskThreats++
            "safe_urls" -> stats.safeUrlsDetected++
            "app_open" -> stats.appOpenCount++
        }
        stats.lastScanTime = System.currentTimeMillis()
        saveStatistics(stats)
    }
    
    fun saveStatistics(stats: AppStatistics) {
        val json = gson.toJson(stats)
        prefs.edit().putString(KEY_STATS, json).apply()
    }
    
    fun resetStatistics() {
        prefs.edit().remove(KEY_STATS).apply()
    }
    
    // ==================== Utility Methods ====================
    
    fun clearAllData() {
        prefs.edit().clear().apply()
    }
    
    fun getLastActivityTime(): String {
        val stats = getStatistics()
        return if (stats.lastScanTime > 0) {
            val dateFormat = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
            dateFormat.format(Date(stats.lastScanTime))
        } else {
            "No activity yet"
        }
    }
    
    fun getCurrentTimestamp(): String {
        val dateFormat = SimpleDateFormat("MMM dd, HH:mm:ss", Locale.getDefault())
        return dateFormat.format(Date())
    }
    
    fun generateLogId(): String {
        return System.currentTimeMillis().toString()
    }
}
