package com.smsecurity.app.utils

import android.content.Context
import com.smsecurity.app.models.ThreatLog
import com.smsecurity.app.models.ProtectionLog
import java.text.SimpleDateFormat
import java.util.*

object SecurityDataManager {
    
    fun getInstance(context: Context): SecurityDataManager = this
    
    fun getThreatLogs(): List<ThreatLog> {
        // This method should not be called without context
        // Use getDetectedThreats(context) instead
        return emptyList()
    }
    
    fun getDetectedThreats(context: Context): List<ThreatLog> {
        // Get real threat logs from ThreatLogManager only
        val realLogs = ThreatLogManager.getInstance(context).getAllThreatLogs()
        
        // If no real logs exist, show a message but don't add fake data
        return if (realLogs.isEmpty()) {
            // Return empty list - the UI will show "No threats detected"
            emptyList()
        } else {
            realLogs.sortedByDescending { it.timestamp }
        }
    }
    
    fun getProtectionLogs(): List<ProtectionLog> {
        // This method should not be called without context
        return emptyList()
    }
    
    fun getProtectionLogs(context: Context): List<ProtectionLog> {
        // Get real protection logs from ProtectionLogManager only
        val realLogs = ProtectionLogManager.getInstance(context).getAllProtectionLogs()
        
        return if (realLogs.isEmpty()) {
            // Return empty list - the UI will show "No activity yet"
            emptyList()
        } else {
            realLogs
        }
    }
    
    private fun getCurrentTimeString(): String {
        val dateFormat = SimpleDateFormat("MMM dd, HH:mm:ss", Locale.getDefault())
        return dateFormat.format(Date())
    }
    
    private fun getTimeString(offsetMillis: Long): String {
        val dateFormat = SimpleDateFormat("MMM dd, HH:mm:ss", Locale.getDefault())
        return dateFormat.format(Date(System.currentTimeMillis() + offsetMillis))
    }
}