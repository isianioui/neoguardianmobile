package com.example.neoguardian_mobile.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log

/**
 * Récepteur qui démarre le service d'arrière-plan Firebase lors du démarrage de l'appareil
 */
class BootReceiver : BroadcastReceiver() {
    private val TAG = "BootReceiver"

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.d(TAG, "Appareil démarré, lancement du service Firebase")
            
            // Démarrer le service d'arrière-plan
            val serviceIntent = Intent(context, FirebaseBackgroundService::class.java)
            
            // Sur Android 8.0 (API 26) et versions ultérieures, nous devons utiliser startForegroundService
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent)
            } else {
                context.startService(serviceIntent)
            }
        }
    }
}