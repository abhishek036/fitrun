package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "runs")
data class RunEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val startTime: Long,
    val durationMillis: Long,
    val distanceMeters: Double,
    val caloriesBurnt: Int,
    val avgPaceMinutesPerKm: Double,
    val maxSpeedMetersPerSec: Double,
    val pointsJson: String, // Stringified list of lat,lng coordinates
    val syncedWithServer: Boolean = false,
    val heartRateAvg: Int = 0,
    val cadenceAvg: Int = 0,
    val terrainType: String = "Road",
    val weatherCondition: String = "Sunny"
)
