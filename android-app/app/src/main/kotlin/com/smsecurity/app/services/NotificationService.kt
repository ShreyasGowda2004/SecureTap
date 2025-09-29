package com.smsecurity.app.services

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.smsecurity.app.MainActivity
import com.smsecurity.app.R
import com.smsecurity.app.models.ThreatLog
import com.smsecurity.app.utils.ProtectionLogManager

class NotificationService : Service() {
    companion object {
        private const val CHANNEL_ID = "sms_security_channel"
        private const val NOTIFICATION_ID = 1001
    }
    
    private lateinit var protectionLogManager: ProtectionLogManager
    
    override fun onCreate() {
        super.onCreate()
        protectionLogManager = ProtectionLogManager.getInstance(this)
        createNotificationChannel()
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.let { serviceIntent ->
            val threatLog = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                serviceIntent.getSerializableExtra("threatLog", ThreatLog::class.java)
            } else {
                @Suppress("DEPRECATION")
                serviceIntent.getSerializableExtra("threatLog") as? ThreatLog
            }
            
            threatLog?.let { showThreatNotification(it) }
        }
        
        return START_NOT_STICKY
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "SecureTap Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for detected threats in SMS messages"
                enableVibration(true)
                setShowBadge(true)
            }
            
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun showThreatNotification(threatLog: ThreatLog) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            this, 
            0, 
            intent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val title = when (threatLog.riskLevel) {
            "Phishing" -> "⚠️ PHISHING DETECTED"
            "Suspicious" -> "⚠️ Suspicious URL Found"
            else -> "Security Alert"
        }
        
        val message = "URL in SMS from ${threatLog.sender}: ${threatLog.url}"
        
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_security_warning)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .build()
        
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notification)
        
        // Log notification sent activity
        protectionLogManager.logNotificationSent("$title from ${threatLog.sender}")
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
}