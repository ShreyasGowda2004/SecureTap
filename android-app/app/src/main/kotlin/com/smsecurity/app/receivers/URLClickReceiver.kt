package com.smsecurity.app.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import com.smsecurity.app.services.URLInterceptionService

class URLClickReceiver : BroadcastReceiver() {
    companion object {
        private const val TAG = "URLClickReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "URL click intercepted: ${intent.action}")
        
        when (intent.action) {
            Intent.ACTION_VIEW -> {
                val url = intent.dataString
                if (url != null && (url.startsWith("http://") || url.startsWith("https://"))) {
                    Log.d(TAG, "Intercepting URL: $url")
                    
                    // Start URL interception service
                    val serviceIntent = Intent(context, URLInterceptionService::class.java).apply {
                        action = URLInterceptionService.ACTION_INTERCEPT_URL
                        putExtra(URLInterceptionService.EXTRA_URL, url)
                        putExtra(URLInterceptionService.EXTRA_SOURCE, "SMS App")
                    }
                    
                    context.startService(serviceIntent)
                    
                    // Abort the original intent to prevent immediate navigation
                    abortBroadcast()
                }
            }
        }
    }
}