package com.example.neoguardian_mobile.notification

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.neoguardian_mobile.MainActivity
import com.example.neoguardian_mobile.R

object NotificationSender {
    private const val NOTIFICATION_ID = 100

    fun sendDirectNotification(context: Context, title: String, message: String, severity: String = "low") {
        // Use NotificationManagerCompat for better compatibility
        val notificationManager = androidx.core.app.NotificationManagerCompat.from(context)
        
        // Ensure notification channel exists (critical for Android 8.0+)
        NotificationHelper.createNotificationChannel(context)
        
        // Create intent for when notification is tapped
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("notification", true)
        }
        
        // Generate a unique request code for each notification
        val requestCode = System.currentTimeMillis().toInt()
        
        val pendingIntent = PendingIntent.getActivity(
            context, requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // Build the notification with full alert capabilities
        val builder = NotificationCompat.Builder(context, NotificationHelper.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_MAX) // Maximum priority
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setFullScreenIntent(pendingIntent, true) // Force heads-up notification
            .setVibrate(longArrayOf(0, 250, 250, 250)) // Custom vibration pattern
        
        // Set color based on severity
        when (severity.lowercase()) {
            "high" -> builder.setColor(context.getColor(android.R.color.holo_red_dark))
            "medium" -> builder.setColor(context.getColor(android.R.color.holo_orange_dark))
            else -> builder.setColor(context.getColor(android.R.color.holo_green_dark))
        }
        
        // Use a unique ID for each notification to ensure multiple notifications can appear
        val notificationId = System.currentTimeMillis().toInt()
        
        // Show the notification
        notificationManager.notify(notificationId, builder.build())
    }
}