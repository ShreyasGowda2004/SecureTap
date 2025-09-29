package com.smsecurity.app.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.smsecurity.app.R
import com.smsecurity.app.activities.ThreatWarningActivity

class NotificationHelper(private val context: Context) {
    
    companion object {
        private const val CHANNEL_ID_SAFE = "securetap_safe_urls"
        private const val CHANNEL_ID_THREAT = "securetap_threats"
        private const val NOTIFICATION_ID_BASE = 1000
    }
    
    init {
        createNotificationChannels()
    }
    
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            
            // Safe URLs channel
            val safeChannel = NotificationChannel(
                CHANNEL_ID_SAFE,
                "Safe URL Notifications",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications for legitimate URLs detected in SMS"
                setSound(null, null) // No sound for safe URLs
            }
            
            // Threat channel
            val threatChannel = NotificationChannel(
                CHANNEL_ID_THREAT,
                "Security Threats",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Critical security threat notifications"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 250, 500)
            }
            
            notificationManager.createNotificationChannel(safeChannel)
            notificationManager.createNotificationChannel(threatChannel)
        }
    }
    
    fun showSafeUrlNotification(url: String, sender: String) {
        val intent = Intent(context, ThreatWarningActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = android.net.Uri.parse(url)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            url.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID_SAFE)
            .setSmallIcon(R.drawable.ic_shield_check)
            .setContentTitle("✅ Safe URL Detected")
            .setContentText("Legitimate link from $sender: ${shortenUrl(url)}")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("SecureTap verified this URL is safe:\n$url\n\nFrom: $sender\n\nTap to review or open."))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setColor(0xFF4CAF50.toInt()) // Green color
            .addAction(
                R.drawable.ic_open_link,
                "Open Safe Link",
                pendingIntent
            )
            .build()
        
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID_BASE + url.hashCode(), notification)
    }
    
    fun showThreatNotification(url: String, sender: String, confidence: Float) {
        val intent = Intent(context, ThreatWarningActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = android.net.Uri.parse(url)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            url.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val threatLevel = when {
            confidence > 0.8 -> "HIGH RISK"
            confidence > 0.5 -> "MEDIUM RISK"
            else -> "LOW RISK"
        }
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID_THREAT)
            .setSmallIcon(R.drawable.ic_warning)
            .setContentTitle("🚨 THREAT DETECTED - $threatLevel")
            .setContentText("Malicious link blocked from $sender")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("⚠️ DANGER: SecureTap detected a malicious URL!\n\n$url\n\nFrom: $sender\nThreat Level: $threatLevel\nConfidence: ${(confidence * 100).toInt()}%\n\n🛡️ DO NOT CLICK! Tap here for details."))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setColor(0xFFFF5722.toInt()) // Red color
            .addAction(
                R.drawable.ic_shield,
                "Block & Report",
                pendingIntent
            )
            .build()
        
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID_BASE + url.hashCode(), notification)
    }
    
    private fun shortenUrl(url: String): String {
        return if (url.length > 30) {
            url.take(27) + "..."
        } else {
            url
        }
    }
}