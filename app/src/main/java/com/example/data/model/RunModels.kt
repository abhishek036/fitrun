package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LatLongPoint(
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long = System.currentTimeMillis()
)

data class LiveRunStats(
    val isTracking: Boolean = false,
    val isPaused: Boolean = false,
    val timeElapsedSeconds: Long = 0L,
    val distanceMeters: Double = 0.0,
    val caloriesBurnt: Int = 0,
    val currentSpeedMps: Double = 0.0,
    val heartRate: Int = 0,
    val cadence: Int = 0,
    val points: List<LatLongPoint> = emptyList()
)

data class WeeklySummary(
    val weekStarting: String,
    val totalDistanceKm: Double,
    val totalDurationHours: Double,
    val totalRunsCount: Int,
    val avgPaceMinKm: Double
)

data class UserProfile(
    val name: String = "Elite Runner",
    val fitnessLevel: String = "Intermediate",
    val weeklyGoalKm: Double = 30.0,
    val streakDays: Int = 5,
    val levelPoints: Int = 1240,
    val totalKmRun: Double = 428.5
)
