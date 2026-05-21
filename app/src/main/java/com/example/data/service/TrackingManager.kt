package com.example.data.service

import android.content.Context
import android.content.Intent
import com.example.data.db.AppDatabase
import com.example.data.db.RunEntity
import com.example.data.model.LatLongPoint
import com.example.data.model.LiveRunStats
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.sin

object TrackingManager {
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var trackingJob: Job? = null
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val pointsAdapter = moshi.adapter<List<LatLongPoint>>(
        Types.newParameterizedType(List::class.java, LatLongPoint::class.java)
    )

    private val _liveStats = MutableStateFlow(LiveRunStats())
    val liveStats: StateFlow<LiveRunStats> = _liveStats.asStateFlow()

    // Central Park Reservoir starting lat/lng
    private const val START_LAT = 40.785091
    private const val START_LNG = -73.968285
    private var simulatedTickIndex = 0

    fun startTracking(context: Context) {
        if (_liveStats.value.isTracking) return

        _liveStats.update {
            LiveRunStats(
                isTracking = true,
                isPaused = false,
                timeElapsedSeconds = 0L,
                distanceMeters = 0.0,
                caloriesBurnt = 0,
                currentSpeedMps = 5.2, // ~5 m/s
                heartRate = 120,
                cadence = 165,
                points = listOf(LatLongPoint(START_LAT, START_LNG))
            )
        }

        simulatedTickIndex = 0

        // Start Foreground Service for system persistent location retention
        val serviceIntent = Intent(context, TrackingService::class.java).apply {
            action = TrackingService.ACTION_START
        }
        context.startService(serviceIntent)

        // Launch background loop to update runner stats and coordinate trail
        startTimer(context)
    }

    fun pauseTracking(context: Context) {
        if (!_liveStats.value.isTracking || _liveStats.value.isPaused) return
        _liveStats.update { it.copy(isPaused = true, currentSpeedMps = 0.0) }
        
        val serviceIntent = Intent(context, TrackingService::class.java).apply {
            action = TrackingService.ACTION_PAUSE
        }
        context.startService(serviceIntent)
        
        trackingJob?.cancel()
    }

    fun resumeTracking(context: Context) {
        if (!_liveStats.value.isTracking || !_liveStats.value.isPaused) return
        _liveStats.update { it.copy(isPaused = false, currentSpeedMps = 5.2) }
        
        val serviceIntent = Intent(context, TrackingService::class.java).apply {
            action = TrackingService.ACTION_RESUME
        }
        context.startService(serviceIntent)
        
        startTimer(context)
    }

    private fun startTimer(context: Context) {
        trackingJob?.cancel()
        trackingJob = scope.launch {
            while (isActive) {
                delay(1000)
                _liveStats.update { stats ->
                    val newTime = stats.timeElapsedSeconds + 1
                    
                    // Realistic runner speed variation (sine wave around 4.8 to 5.4 m/s)
                    val varyingSpeed = 5.1 + 0.3 * sin(newTime.toDouble() / 30.0)
                    
                    // Running distance = speed * elapsed_time. (Increase by speed per second)
                    val newDistance = stats.distanceMeters + varyingSpeed
                    
                    // Dynamic heart rate fluctuation matching speed (120 to 175 bpm)
                    val newHR = (135 + 15 * sin(newTime.toDouble() / 15.0) + (if (varyingSpeed > 5.2) 5 else -3)).toInt()
                    
                    // Dynamic cadence fluctuations (168 to 182 SPM)
                    val newCadence = (174 + 4 * sin(newTime.toDouble() / 8.0)).toInt()

                    // Burn roughly 0.12 calories per meter depending on intensity
                    val newCalories = (newDistance * 0.12).toInt()

                    // Generate coordinates along simulated loop representing Central Park reservoir
                    simulatedTickIndex++
                    val angleOffset = simulatedTickIndex * 0.003
                    val newLatitude = START_LAT + 0.006 * sin(angleOffset)
                    val newLongitude = START_LNG + 0.009 * kotlin.math.cos(angleOffset)

                    val newPoint = LatLongPoint(newLatitude, newLongitude)
                    val updatedPoints = stats.points + newPoint

                    stats.copy(
                        timeElapsedSeconds = newTime,
                        distanceMeters = newDistance,
                        caloriesBurnt = newCalories,
                        currentSpeedMps = varyingSpeed,
                        heartRate = newHR,
                        cadence = newCadence,
                        points = updatedPoints
                    )
                }
            }
        }
    }

    suspend fun stopAndSaveRun(context: Context, title: String = "Scenic Run"): Long = withContext(Dispatchers.IO) {
        val stats = _liveStats.value
        
        // Stop foreground service
        val serviceIntent = Intent(context, TrackingService::class.java).apply {
            action = TrackingService.ACTION_STOP
        }
        context.startService(serviceIntent)

        trackingJob?.cancel()
        _liveStats.value = LiveRunStats() // Reset stats

        if (stats.distanceMeters < 5) return@withContext 0L // Ignore overly short runs

        // Calculate Average Pace (minutes per kilometer)
        // Pace = Time (minutes) / Distance (kilometers)
        val distanceKm = stats.distanceMeters / 1000.0
        val durationMin = stats.timeElapsedSeconds / 60.0
        val avgPace = if (distanceKm > 0.0) durationMin / distanceKm else 0.0

        val runDao = AppDatabase.getDatabase(context).runDao()
        val runRecord = RunEntity(
            title = title,
            startTime = System.currentTimeMillis() - (stats.timeElapsedSeconds * 1000),
            durationMillis = stats.timeElapsedSeconds * 1000,
            distanceMeters = stats.distanceMeters,
            caloriesBurnt = stats.caloriesBurnt,
            avgPaceMinutesPerKm = avgPace,
            maxSpeedMetersPerSec = 5.8,
            pointsJson = pointsAdapter.toJson(stats.points),
            syncedWithServer = false,
            heartRateAvg = 145,
            cadenceAvg = 172
        )
        runDao.insertRun(runRecord)
    }

    fun discardRun(context: Context) {
        val serviceIntent = Intent(context, TrackingService::class.java).apply {
            action = TrackingService.ACTION_STOP
        }
        context.startService(serviceIntent)

        trackingJob?.cancel()
        _liveStats.value = LiveRunStats() // Reset stats
    }
}
