package com.example.neoguardian_mobile.notification

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.neoguardian_mobile.MainActivity
import com.example.neoguardian_mobile.R
import com.google.firebase.database.*
import kotlinx.coroutines.*
import java.text.SimpleDateFormat
import java.util.*

/**
 * Service d'arrière-plan qui écoute les changements dans la base de données Firebase
 * et envoie des notifications locales lorsque de nouvelles alertes de collision sont détectées
 */
class FirebaseBackgroundService : Service() {
    private val TAG = "FirebaseBackgroundSvc"
    private val database = FirebaseDatabase.getInstance()
    private val notificationsRef = database.getReference("notifications")
    private var valueEventListener: ValueEventListener? = null
    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    // Stocke les IDs des notifications déjà traitées pour éviter les doublons
    private val processedNotifications = mutableSetOf<String>()
    
    // ID de notification pour le service de premier plan
    private val FOREGROUND_NOTIFICATION_ID = 1001
    private val FOREGROUND_CHANNEL_ID = "firebase_background_service"
    
    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Service créé")
        createNotificationChannel()
        startForeground()
        startListeningForNotifications()
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "Service démarré")
        
        // Assurez-vous que le service est en premier plan
        startForeground()
        
        // Si le service est tué, il sera redémarré avec l'intention initiale
        return START_STICKY
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Service de surveillance des collisions"
            val descriptionText = "Surveille les alertes de collision en arrière-plan"
            val importance = NotificationManager.IMPORTANCE_LOW
            val channel = NotificationChannel(FOREGROUND_CHANNEL_ID, name, importance).apply {
                description = descriptionText
                setShowBadge(false)
            }
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun startForeground() {
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, notificationIntent, 
            PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(this, FOREGROUND_CHANNEL_ID)
            .setContentTitle("NeoGuardian en cours d'exécution")
            .setContentText("Surveillance des alertes de collision en cours")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
        
        startForeground(FOREGROUND_NOTIFICATION_ID, notification)
    }
    
    private fun startListeningForNotifications() {
        Log.d(TAG, "Démarrage de l'écoute des notifications")
        
        valueEventListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                Log.d(TAG, "Données reçues. Snapshot existe: ${snapshot.exists()}")
                
                snapshot.children.forEach { childSnapshot ->
                    val id = childSnapshot.child("id").getValue(String::class.java)
                        ?: childSnapshot.key
                        ?: return@forEach
                    
                    // Vérifier si cette notification doit être envoyée au mobile et n'a pas déjà été traitée
                    val notifyMobile = childSnapshot.child("notifyMobile").getValue(Boolean::class.java) ?: false
                    
                    if (notifyMobile && !processedNotifications.contains(id)) {
                        Log.d(TAG, "Nouvelle notification à traiter: $id")
                        processedNotifications.add(id)
                        
                        // Extraire les informations de notification
                        val notificationInfo = childSnapshot.child("notificationInfo")
                        val title = notificationInfo.child("title").getValue(String::class.java) ?: "Alerte de collision"
                        val message = notificationInfo.child("message").getValue(String::class.java) ?: "Nouvelle alerte de collision détectée"
                        val severity = notificationInfo.child("severity").getValue(String::class.java) ?: "low"
                        
                        // Envoyer la notification locale
                        NotificationSender.sendDirectNotification(
                            applicationContext,
                            title,
                            message,
                            severity
                        )
                        
                        // Marquer comme traitée dans Firebase (optionnel)
                        serviceScope.launch {
                            try {
                                notificationsRef.child(id).child("notifyMobile").setValue(false)
                                Log.d(TAG, "Notification marquée comme traitée: $id")
                            } catch (e: Exception) {
                                Log.e(TAG, "Erreur lors de la mise à jour de la notification", e)
                            }
                        }
                    }
                }
            }
            
            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "Erreur de base de données Firebase", error.toException())
            }
        }
        
        notificationsRef.addValueEventListener(valueEventListener!!)
    }
    
    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Service détruit")
        
        // Nettoyer les ressources
        valueEventListener?.let {
            notificationsRef.removeEventListener(it)
        }
        
        serviceScope.cancel()
    }
    
    override fun onBind(intent: Intent?): IBinder? {
        return null // Ce service n'est pas lié
    }
}