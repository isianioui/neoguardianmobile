package com.example.neoguardian_mobile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.neoguardian_mobile.data.*
import com.example.neoguardian_mobile.repository.CollisionRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * ViewModel managing UI state and business logic
 * Processes Firebase data into analytics for dashboard
 */
class CollisionViewModel : ViewModel() {
    private val repository = CollisionRepository()

    // State flow for notifications
    val notifications: StateFlow<List<CollisionNotification>> = repository
        .getCollisionNotifications()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /**
     * Calculate risk statistics for pie chart
     */
    val riskStatistics: StateFlow<RiskStatistics> = notifications
        .map { list ->
            RiskStatistics(
                high = list.count { it.risk.prediction.riskCategory == "High" },
                medium = list.count { it.risk.prediction.riskCategory == "Medium" },
                low = list.count { it.risk.prediction.riskCategory == "Low" }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = RiskStatistics()
        )

    /**
     * Calculate planet statistics for bar chart
     */
    val planetStatistics: StateFlow<List<PlanetStatistics>> = notifications
        .map { list ->
            list.groupBy { it.nearestPlanet }
                .map { (planet, items) ->
                    PlanetStatistics(planet, items.size)
                }
                .sortedByDescending { it.count }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /**
     * Calculate time series data for line chart
     * Groups notifications by date
     */
    val timeSeriesData: StateFlow<List<TimeSeriesData>> = notifications
        .map { list ->
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            list.groupBy { notification ->
                try {
                    val date = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
                        .parse(notification.timestamp)
                    dateFormat.format(date ?: Date())
                } catch (e: Exception) {
                    dateFormat.format(Date())
                }
            }.map { (date, items) ->
                TimeSeriesData(
                    date = date,
                    count = items.size,
                    avgProbability = items.map { it.risk.prediction.collisionProbability }.average()
                )
            }.sortedBy { it.date }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /**
     * Count of unread notifications
     */
    val unreadCount: StateFlow<Int> = notifications
        .map { list -> list.count { !it.read } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    /**
     * Summary statistics
     */
    val summaryStats: StateFlow<Map<String, String>> = notifications
        .map { list ->
            mapOf(
                "Total Collisions" to list.size.toString(),
                "High Risk" to list.count { it.risk.prediction.riskCategory == "High" }.toString(),
                "Avg Distance" to String.format("%.2f km",
                    list.map { it.distanceFromEarth }.average().takeIf { !it.isNaN() } ?: 0.0),
                "Avg Probability" to String.format("%.1f%%",
                    (list.map { it.risk.prediction.collisionProbability }.average() * 100)
                        .takeIf { !it.isNaN() } ?: 0.0)
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    // Actions - temporarily disabled
    fun markAsRead(notificationId: String) {
        // Temporarily disabled
    }

    fun deleteNotification(notificationId: String) {
        // Temporarily disabled
    }

    fun markAllAsRead() {
        // Temporarily disabled
    }
}