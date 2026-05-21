package com.example.data.repository

import android.content.Context
import com.example.data.db.AppDatabase
import com.example.data.db.RunEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RunRepository(private val context: Context) {
    private val runDao = AppDatabase.getDatabase(context).runDao()

    val allRuns: Flow<List<RunEntity>> = runDao.getAllRunsReactive()
    
    val totalDistanceMeters: Flow<Double> = runDao.getTotalDistanceReactive().map { it ?: 0.0 }
    val totalDurationMillis: Flow<Long> = runDao.getTotalDurationReactive().map { it ?: 0L }
    val longestRunMeters: Flow<Double> = runDao.getLongestRunReactive().map { it ?: 0.0 }
    val totalRunCount: Flow<Int> = runDao.getTotalRunCountReactive()

    suspend fun saveRun(run: RunEntity): Long {
        val id = runDao.insertRun(run)
        // Adjust users profile milestones
        UserRepository.addRunToTotal(run.distanceMeters)
        return id
    }

    suspend fun deleteRun(run: RunEntity) {
        runDao.deleteRun(run)
    }

    // Fetches runs and calculates personal records
    val personalRecordsFlow: Flow<Map<String, String>> = allRuns.map { runs ->
        val recordMap = mutableMapOf(
            "Longest Distance" to "0.00 km",
            "Best Pace" to "--:-- /km",
            "Highest Calories" to "0 kcal",
            "Total Runs Logged" to "0"
        )
        if (runs.isEmpty()) return@map recordMap

        val longest = runs.maxByOrNull { it.distanceMeters }
        longest?.let {
            recordMap["Longest Distance"] = String.format("%.2f km", it.distanceMeters / 1000.0)
        }

        val bestPaceRun = runs.filter { it.avgPaceMinutesPerKm > 1.0 }.minByOrNull { it.avgPaceMinutesPerKm }
        bestPaceRun?.let {
            val mins = it.avgPaceMinutesPerKm.toInt()
            val secs = ((it.avgPaceMinutesPerKm - mins) * 60).toInt()
            recordMap["Best Pace"] = String.format("%d:%02d /km", mins, secs)
        }

        val maxCalories = runs.maxByOrNull { it.caloriesBurnt }
        maxCalories?.let {
            recordMap["Highest Calories"] = "${it.caloriesBurnt} kcal"
        }

        recordMap["Total Runs Logged"] = runs.size.toString()
        recordMap
    }

    // Dynamic mock for "Offline Sync" activation
    suspend fun triggerServerSync(): Int {
        val runs = runDao.getAllRuns()
        var syncCount = 0
        runs.forEach { run ->
            if (!run.syncedWithServer) {
                val updated = run.copy(syncedWithServer = true)
                runDao.insertRun(updated)
                syncCount++
            }
        }
        return syncCount
    }
}
