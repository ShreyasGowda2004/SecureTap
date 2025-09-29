package com.smsecurity.app.services

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log

class URLInterceptorService : Service() {
    
    companion object {
        private const val TAG = "SecureTap_URLInterceptor"
    }
    
    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
    
    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "URL Interceptor Service Created")
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "URL Interceptor Service Started")
        
        // Check if this is a URL intent
        if (intent?.action == Intent.ACTION_VIEW && intent.data != null) {
            val url = intent.data.toString()
            Log.d(TAG, "Intercepted URL: $url")
            
            // Launch threat warning activity
            val warningIntent = Intent(this, com.smsecurity.app.activities.ThreatWarningActivity::class.java).apply {
                data = intent.data
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(warningIntent)
            
            // Stop self after handling the URL
            stopSelf()
            return START_NOT_STICKY
        }
        
        return START_STICKY
    }
    
    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "URL Interceptor Service Destroyed")
    }
}