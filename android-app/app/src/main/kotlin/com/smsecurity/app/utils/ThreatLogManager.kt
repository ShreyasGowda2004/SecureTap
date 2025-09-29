package com.smsecurity.app.utils

import android.content.Context
import com.smsecurity.app.models.ThreatLog

class ThreatLogManager private constructor(private val context: Context) {
    
    private val threatLogs = mutableListOf<ThreatLog>()
    private var nextId = 1L
    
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
        threatLog.id = nextId++
        threatLogs.add(0, threatLog) // Add to beginning of list
        
        // Keep only last 100 entries to prevent memory issues
        if (threatLogs.size > 100) {
            threatLogs.removeAt(threatLogs.size - 1)
        }
        
        // TODO: Persist to local database (Room or SQLite)
        // For now, keeping in memory for simplicity
    }
    
    fun getAllThreatLogs(): List<ThreatLog> {
        return threatLogs.toList()
    }
    
    fun getThreatLogById(id: Long): ThreatLog? {
        return threatLogs.find { it.id == id }
    }
    
    fun getHighRiskThreats(): List<ThreatLog> {
        return threatLogs.filter { it.isHighRisk() }
    }
    
    fun getThreatCount(): Int {
        return threatLogs.count { it.isHighRisk() }
    }
    
    fun getScannedMessageCount(): Int {
        return threatLogs.size
    }
    
    fun clearAllLogs() {
        threatLogs.clear()
        nextId = 1L
    }
    
    fun updateThreatLogFeedback(id: Long, feedback: String) {
        threatLogs.find { it.id == id }?.userFeedback = feedback
    }
}