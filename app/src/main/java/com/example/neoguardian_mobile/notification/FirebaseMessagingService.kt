package com.example.neoguardian_mobile.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.neoguardian_mobile.MainActivity
import com.example.neoguardian_mobile.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import android.util.Log

class NeoGuardianMessagingService : FirebaseMessagingService() {

    companion object {
        private const val TAG = "NeoGuardianMessaging"
        private const val CHANNEL_ID = "collision_notifications"
        private const val NOTIFICATION_ID = 1
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        Log.d(TAG, "From: ${remoteMessage.from}")

        // Check if message contains a notification payload
        remoteMessage.notification?.let {
            Log.d(TAG, "Message Notification Body: ${it.body}")
            // Use direct notification sender instead
            NotificationSender.sendDirectNotification(
                this,
                it.title ?: "Collision Alert", 
                it.body ?: "New collision notification received"
            )
        }

        // Check if message contains data payload
        if (remoteMessage.data.isNotEmpty()) {
            Log.d(TAG, "Message data payload: ${remoteMessage.data}")
            
            val title = remoteMessage.data["title"] ?: "Collision Alert"
            val message = remoteMessage.data["message"] ?: "New collision notification received"
            val severity = remoteMessage.data["severity"] ?: "low"
            
            // Use direct notification sender instead
            NotificationSender.sendDirectNotification(this, title, message, severity)
        }
    }

    override fun onNewToken(token: String) {
        Log.d(TAG, "Refreshed token: $token")
        // Send token to your server if needed
    }

    // We've replaced this with NotificationSender.sendDirectNotification
}