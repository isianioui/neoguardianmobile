//package com.example.neoguardian_mobile
//
//import android.os.Bundle
//import android.util.Log
//import androidx.activity.ComponentActivity
//import androidx.activity.compose.setContent
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.Surface
//import androidx.compose.ui.Modifier
//import com.google.firebase.FirebaseApp
//import com.example.neoguardian_mobile.navigation.NeoOrreryNavigation
//import com.example.neoguardian_mobile.notification.NotificationHelper
//import com.example.neoguardian_mobile.ui.theme.NeoOrreryTheme
//
///**
// * Main Activity - Entry point of the application
// * Initializes Firebase and sets up Compose UI
// */
//class MainActivity : ComponentActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//
//        // Initialize Firebase
//        FirebaseApp.initializeApp(this)
//
//        // Initialize notification system
//        initializeNotifications()
//
//        // Remove automatic test notification
//
//        setContent {
//            NeoOrreryTheme {
//                Surface(
//                    modifier = Modifier.fillMaxSize(),
//                    color = MaterialTheme.colorScheme.background
//                ) {
//                    NeoOrreryNavigation()
//                }
//            }
//        }
//    }
//
//    private fun initializeNotifications() {
//        // Create notification channel
//        NotificationHelper.createNotificationChannel(this)
//
//        // Subscribe to collision alerts topic
//        NotificationHelper.subscribeToTopic("collision_alerts")
//
//        // Get and log FCM token
//        NotificationHelper.getFirebaseToken { token ->
//            Log.d("MainActivity", "FCM Token: $token")
//        }
//    }
//}

package com.example.neoguardian_mobile

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.example.neoguardian_mobile.navigation.NeoOrreryNavigation
import com.example.neoguardian_mobile.notification.FirebaseBackgroundService
import com.example.neoguardian_mobile.notification.NotificationHelper
import com.example.neoguardian_mobile.ui.theme.NeoOrreryTheme
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {

    // Request notification permission for Android 13+
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // Permission granted, notifications will work
        } else {
            // Permission denied, notifications won't show
        }
    }
    
    /**
     * Démarre le service d'arrière-plan pour les notifications Firebase
     */
    private fun startFirebaseBackgroundService() {
        val serviceIntent = Intent(this, FirebaseBackgroundService::class.java)
        
        // Sur Android 8.0 (API 26) et versions ultérieures, nous devons utiliser startForegroundService
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize Firebase
        FirebaseApp.initializeApp(this)

        // Create notification channel
        NotificationHelper.createNotificationChannel(this)

        // Subscribe to collision alerts topic
        NotificationHelper.subscribeToTopic("collision_alerts")

        // Get FCM token (useful for debugging)
        NotificationHelper.getFirebaseToken { token ->
            // You can log this or send to your server
        }
        
        // Démarrer le service d'arrière-plan pour les notifications
        startFirebaseBackgroundService()

        // Request notification permission for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            NeoOrreryTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NeoOrreryNavigation()
                }
            }
        }
    }
}