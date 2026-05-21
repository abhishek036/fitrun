package com.example.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RunDao {
    @Query("SELECT * FROM runs ORDER BY startTime DESC")
    fun getAllRunsReactive(): Flow<List<RunEntity>>

    @Query("SELECT * FROM runs ORDER BY startTime DESC")
    suspend fun getAllRuns(): List<RunEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRun(run: RunEntity): Long

    @Delete
    suspend fun deleteRun(run: RunEntity)

    @Query("SELECT SUM(distanceMeters) FROM runs")
    fun getTotalDistanceReactive(): Flow<Double?>

    @Query("SELECT SUM(durationMillis) FROM runs")
    fun getTotalDurationReactive(): Flow<Long?>

    @Query("SELECT MAX(distanceMeters) FROM runs")
    fun getLongestRunReactive(): Flow<Double?>

    @Query("SELECT COUNT(*) FROM runs")
    fun getTotalRunCountReactive(): Flow<Int>
}
