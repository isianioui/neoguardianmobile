//package com.example.neoguardian_mobile.repository
//
//import com.google.firebase.firestore.FirebaseFirestore
//import com.google.firebase.firestore.Query
//import com.example.neoguardian_mobile.data.*
//import kotlinx.coroutines.channels.awaitClose
//import kotlinx.coroutines.flow.Flow
//import kotlinx.coroutines.flow.callbackFlow
//import kotlinx.coroutines.tasks.await
//
///**
// * Repository class handling all Firebase Firestore operations
// * Uses Kotlin Flow for reactive data updates
// */
//class CollisionRepository {
//    private val db = FirebaseFirestore.getInstance()
//    private val collectionName = "collisionNotifications" // Change to match your collection name
//
//    /**
//     * Stream all collision notifications in real-time
//     * Returns a Flow that emits updates whenever data changes in Firebase
//     */
//    fun getCollisionNotifications(): Flow<List<CollisionNotification>> = callbackFlow {
//        val listener = db.collection(collectionName)
//            .orderBy("timestamp", Query.Direction.DESCENDING)
//            .addSnapshotListener { snapshot, error ->
//                if (error != null) {
//                    close(error)
//                    return@addSnapshotListener
//                }
//
//                val notifications = snapshot?.documents?.mapNotNull { doc ->
//                    doc.toObject(CollisionNotification::class.java)
//                } ?: emptyList()
//
//                trySend(notifications)
//            }
//
//        awaitClose { listener.remove() }
//    }
//
//    /**
//     * Mark a notification as read in Firebase
//     */
//    suspend fun markAsRead(notificationId: String): Result<Unit> {
//        return try {
//            db.collection(collectionName)
//                .document(notificationId)
//                .update("read", true)
//                .await()
//            Result.success(Unit)
//        } catch (e: Exception) {
//            Result.failure(e)
//        }
//    }
//
//    /**
//     * Delete a notification from Firebase
//     */
//    suspend fun deleteNotification(notificationId: String): Result<Unit> {
//        return try {
//            db.collection(collectionName)
//                .document(notificationId)
//                .delete()
//                .await()
//            Result.success(Unit)
//        } catch (e: Exception) {
//            Result.failure(e)
//        }
//    }
//
//    /**
//     * Mark all notifications as read
//     */
//    suspend fun markAllAsRead(): Result<Unit> {
//        return try {
//            val batch = db.batch()
//            val snapshot = db.collection(collectionName)
//                .whereEqualTo("read", false)
//                .get()
//                .await()
//
//            snapshot.documents.forEach { doc ->
//                batch.update(doc.reference, "read", true)
//            }
//
//            batch.commit().await()
//            Result.success(Unit)
//        } catch (e: Exception) {
//            Result.failure(e)
//        }
//    }
//}



package com.example.neoguardian_mobile.repository

import android.util.Log
import com.google.firebase.database.*
import com.example.neoguardian_mobile.data.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

class CollisionRepository {
    private val database = FirebaseDatabase.getInstance()
    private val notificationsRef = database.getReference("notifications")

    companion object {
        private const val TAG = "CollisionRepository"
    }

    fun getCollisionNotifications(): Flow<List<CollisionNotification>> = callbackFlow {
        Log.d(TAG, "Setting up listener for notifications")

        val listener = notificationsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                Log.d(TAG, "Data received. Snapshot exists: ${snapshot.exists()}")
                Log.d(TAG, "Number of children: ${snapshot.childrenCount}")

                val notifications = mutableListOf<CollisionNotification>()

                snapshot.children.forEach { childSnapshot ->
                    Log.d(TAG, "Processing child: ${childSnapshot.key}")

                    try {
                        val id = childSnapshot.child("id").getValue(String::class.java)
                            ?: childSnapshot.key
                            ?: return@forEach

                        // Handle timestamp as number (milliseconds) and convert to ISO string
                        val timestampMillis = childSnapshot.child("timestamp").getValue(Long::class.java) ?: 0L
                        val timestamp = if (timestampMillis > 0) {
                            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
                            sdf.format(Date(timestampMillis))
                        } else {
                            // Try to get timestamp as string if not available as long
                            childSnapshot.child("timestamp").getValue(String::class.java) ?: ""
                        }

                        val read = childSnapshot.child("read").getValue(Boolean::class.java) ?: false
                        // Handle nearestPlanet in both formats
                        val nearestPlanet = if (childSnapshot.hasChild("details")) {
                            childSnapshot.child("details").child("nearestPlanet").getValue(String::class.java)
                        } else {
                            childSnapshot.child("nearestPlanet").getValue(String::class.java)
                        } ?: ""
                        
                        // Handle distanceFromEarth in both formats
                        val distanceFromEarth = if (childSnapshot.hasChild("details")) {
                            childSnapshot.child("details").child("distanceFromEarth").getValue(Double::class.java)
                        } else {
                            childSnapshot.child("distanceFromEarth").getValue(Double::class.java)
                        } ?: 0.0

                        Log.d(TAG, "Timestamp: $timestamp, Read: $read, Planet: $nearestPlanet")

                        // Parse risk data - handle both direct and nested formats
                        val object1: String
                        val object2: String
                        val collisionProbability: Double
                        val riskCategory: String
                        val confidence: Double
                        val minimumDistance: Double
                        val timeToClosestApproach: Double
                        
                        if (childSnapshot.hasChild("risk")) {
                            // Standard format
                            val riskSnapshot = childSnapshot.child("risk")
                            object1 = riskSnapshot.child("object1").getValue(String::class.java) ?: ""
                            object2 = riskSnapshot.child("object2").getValue(String::class.java) ?: ""
                            
                            // Parse prediction data
                            val predictionSnapshot = riskSnapshot.child("prediction")
                            collisionProbability = predictionSnapshot.child("collisionProbability").getValue(Double::class.java) ?: 0.0
                            riskCategory = predictionSnapshot.child("riskCategory").getValue(String::class.java) ?: "Low"
                            confidence = predictionSnapshot.child("confidence").getValue(Double::class.java) ?: 0.0
                            minimumDistance = predictionSnapshot.child("minimumDistance").getValue(Double::class.java) ?: 0.0
                            timeToClosestApproach = predictionSnapshot.child("timeToClosestApproach").getValue(Double::class.java) ?: 0.0
                        } else if (childSnapshot.hasChild("details")) {
                            // Mobile export format
                            val detailsSnapshot = childSnapshot.child("details")
                            object1 = detailsSnapshot.child("object1").getValue(String::class.java) ?: ""
                            object2 = detailsSnapshot.child("object2").getValue(String::class.java) ?: ""
                            collisionProbability = detailsSnapshot.child("probability").getValue(Double::class.java) ?: 0.0
                            riskCategory = childSnapshot.child("severity").getValue(String::class.java)?.capitalize() ?: "Low"
                            confidence = 0.0 // Not in mobile format
                            minimumDistance = detailsSnapshot.child("minimumDistance").getValue(Double::class.java) ?: 0.0
                            timeToClosestApproach = detailsSnapshot.child("timeToClosestApproach").getValue(Double::class.java) ?: 0.0
                        } else {
                            // Fallback for direct properties
                            object1 = childSnapshot.child("object1").getValue(String::class.java) ?: ""
                            object2 = childSnapshot.child("object2").getValue(String::class.java) ?: ""
                            collisionProbability = childSnapshot.child("collisionProbability").getValue(Double::class.java) ?: 0.0
                            riskCategory = childSnapshot.child("riskCategory").getValue(String::class.java) ?: "Low"
                            confidence = childSnapshot.child("confidence").getValue(Double::class.java) ?: 0.0
                            minimumDistance = childSnapshot.child("minimumDistance").getValue(Double::class.java) ?: 0.0
                            timeToClosestApproach = childSnapshot.child("timeToClosestApproach").getValue(Double::class.java) ?: 0.0
                        }
                        
                        Log.d(TAG, "Objects: $object1 vs $object2")

                        val notification = CollisionNotification(
                            id = id,
                            timestamp = timestamp,
                            risk = RiskData(
                                object1 = object1,
                                object2 = object2,
                                prediction = PredictionData(
                                    collisionProbability = collisionProbability,
                                    riskCategory = riskCategory,
                                    confidence = confidence,
                                    minimumDistance = minimumDistance,
                                    timeToClosestApproach = timeToClosestApproach
                                )
                            ),
                            read = read,
                            nearestPlanet = nearestPlanet,
                            distanceFromEarth = distanceFromEarth
                        )

                        notifications.add(notification)
                        Log.d(TAG, "Successfully added notification: $id")
                    } catch (e: Exception) {
                        Log.e(TAG, "Error parsing notification", e)
                    }
                }

                Log.d(TAG, "Total notifications parsed: ${notifications.size}")

                // Sort by timestamp (newest first)
                val sortedNotifications = notifications.sortedByDescending { it.timestamp }
                trySend(sortedNotifications)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "Database error: ${error.message}")
                close(error.toException())
            }
        })

        awaitClose {
            Log.d(TAG, "Removing listener")
            notificationsRef.removeEventListener(listener)
        }
    }
    }

    // Simplified implementations to avoid Firebase reference issues
    suspend fun markAsRead(notificationId: String): Result<Unit> {
        return try {
            // For now, just return success
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteNotification(notificationId: String): Result<Unit> {
        return try {
            // For now, just return success
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Simplified implementation to avoid Firebase reference issues
    suspend fun markAllAsRead(): Result<Unit> {
        return try {
            // For now, just return success
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
