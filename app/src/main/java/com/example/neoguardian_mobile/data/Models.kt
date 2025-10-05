package com.example.neoguardian_mobile.data



import java.util.Date

/**
 * Main data model for collision notifications
 * Maps directly to Firebase Firestore document structure
 */
data class CollisionNotification(
    val id: String = "",
    val timestamp: String = "",
    val risk: RiskData = RiskData(),
    val read: Boolean = false,
    val nearestPlanet: String = "",
    val distanceFromEarth: Double = 0.0
)

data class RiskData(
    val object1: String = "",
    val object2: String = "",
    val prediction: PredictionData = PredictionData()
)

data class PredictionData(
    val collisionProbability: Double = 0.0,
    val riskCategory: String = "Low",
    val confidence: Double = 0.0,
    val minimumDistance: Double = 0.0,
    val timeToClosestApproach: Double = 0.0
)

data class RiskStatistics(
    val high: Int = 0,
    val medium: Int = 0,
    val low: Int = 0
)

data class PlanetStatistics(
    val planet: String,
    val count: Int
)

data class TimeSeriesData(
    val date: String,
    val count: Int,
    val avgProbability: Double
)