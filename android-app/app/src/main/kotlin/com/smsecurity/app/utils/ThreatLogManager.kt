package com.smsecurity.app.utils

import android.content.Context
import com.smsecurity.app.data.PersistentLogManager
import com.smsecurity.app.models.ThreatLog

/**
 * Manager for threat detection logs
 * Uses PersistentLogManager for reliable storage across app restarts
 */
class ThreatLogManager private constructor(private val context: Context) {
    
    private val persistentManager = PersistentLogManager.getInstance(context)
    
    companion object {
        @Volatile
        private var INSTANCE: ThreatLogManager? = null
        
        fun getInstance(context: Context): ThreatLogManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ThreatLogManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    fun saveThreatLog(threatLog: ThreatLog) {
        if (threatLog.id == 0L) {
            threatLog.id = System.currentTimeMillis()
        }
        if (threatLog.timestamp == 0L) {
            threatLog.timestamp = System.currentTimeMillis()
        }
        persistentManager.saveThreatLog(threatLog)
    }
    
    fun getAllThreatLogs(): List<ThreatLog> {
        return persistentManager.getThreatLogs()
    }
    
    fun getThreatLogById(id: Long): ThreatLog? {
        return persistentManager.getThreatLogs().find { it.id == id }
    }
    
    fun getHighRiskThreats(): List<ThreatLog> {
        return persistentManager.getHighRiskThreats()
    }
    
    fun getThreatCount(): Int {
        return getHighRiskThreats().size
    }
    
    fun getScannedMessageCount(): Int {
        return persistentManager.getThreatLogs().size
    }
    
    fun clearAllLogs() {
        persistentManager.clearThreatLogs()
    }
    
    fun updateThreatLogFeedback(id: Long, feedback: String) {
        // For now, feedback is stored in memory
        // Could be enhanced to persist feedback
    }
}