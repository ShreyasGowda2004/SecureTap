package com.smsecurity.app.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import com.smsecurity.app.services.URLInterceptionService

object URLInterceptor {
    private const val TAG = "URLInterceptor"
    
    /**
     * Intercepts a URL click and analyzes it for threats before allowing navigation
     */
    fun interceptURL(context: Context, url: String, source: String = "Unknown"): Boolean {
        Log.d(TAG, "Intercepting URL: $url from $source")
        
        // Check if URL should be analyzed
        if (shouldInterceptURL(url)) {
            // Start URL interception service
            val serviceIntent = Intent(context, URLInterceptionService::class.java).apply {
                action = URLInterceptionService.ACTION_INTERCEPT_URL
                putExtra(URLInterceptionService.EXTRA_URL, url)
                putExtra(URLInterceptionService.EXTRA_SOURCE, source)
            }
            
            context.startService(serviceIntent)
            return true // URL was intercepted
        }
        
        return false // URL was not intercepted, allow normal navigation
    }
    
    /**
     * Determines if a URL should be intercepted for analysis
     */
    private fun shouldInterceptURL(url: String): Boolean {
        return when {
            url.startsWith("http://") -> true
            url.startsWith("https://") -> {
                // Analyze all HTTPS URLs except trusted domains
                !isTrustedDomain(url)
            }
            else -> false
        }
    }
    
    /**
     * Checks if a URL belongs to a trusted domain
     */
    private fun isTrustedDomain(url: String): Boolean {
        val trustedDomains = listOf(
            "google.com",
            "apple.com",
            "microsoft.com",
            "amazon.com",
            "facebook.com",
            "twitter.com",
            "instagram.com",
            "linkedin.com",
            "youtube.com",
            "github.com",
            "stackoverflow.com"
        )
        
        return try {
            val uri = Uri.parse(url)
            val host = uri.host?.lowercase() ?: return false
            
            trustedDomains.any { domain ->
                host == domain || host.endsWith(".$domain")
            }
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Creates an intent that will be intercepted by SecureTap
     */
    fun createInterceptedIntent(context: Context, url: String, source: String = "SMS"): Intent {
        return Intent(context, URLInterceptionService::class.java).apply {
            action = URLInterceptionService.ACTION_INTERCEPT_URL
            putExtra(URLInterceptionService.EXTRA_URL, url)
            putExtra(URLInterceptionService.EXTRA_SOURCE, source)
        }
    }
}