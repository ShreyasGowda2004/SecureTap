package com.smsecurity.app.utils

import android.content.Context
import android.content.SharedPreferences

class SecurityPreferences private constructor(private val context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    
    companion object {
        private const val PREFS_NAME = "security_preferences"
        private const val REAL_TIME_PROTECTION = "real_time_protection"
        private const val NOTIFICATIONS_ENABLED = "notifications_enabled"
        private const val AUTO_BLOCK_ENABLED = "auto_block_enabled"
        private const val THREAT_LEVEL_THRESHOLD = "threat_level_threshold"
        
        @Volatile
        private var INSTANCE: SecurityPreferences? = null
        
        fun getInstance(context: Context): SecurityPreferences {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SecurityPreferences(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    fun isRealTimeProtectionEnabled(): Boolean {
        return prefs.getBoolean(REAL_TIME_PROTECTION, true)
    }
    
    fun setRealTimeProtection(enabled: Boolean) {
        prefs.edit().putBoolean(REAL_TIME_PROTECTION, enabled).apply()
    }
    
    fun areNotificationsEnabled(): Boolean {
        return prefs.getBoolean(NOTIFICATIONS_ENABLED, true)
    }
    
    fun setNotificationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(NOTIFICATIONS_ENABLED, enabled).apply()
    }
    
    fun isAutoBlockEnabled(): Boolean {
        return prefs.getBoolean(AUTO_BLOCK_ENABLED, false)
    }
    
    fun setAutoBlockEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(AUTO_BLOCK_ENABLED, enabled).apply()
    }
    
    fun getThreatLevelThreshold(): Float {
        return prefs.getFloat(THREAT_LEVEL_THRESHOLD, 0.7f)
    }
    
    fun setThreatLevelThreshold(threshold: Float) {
        prefs.edit().putFloat(THREAT_LEVEL_THRESHOLD, threshold).apply()
    }
}