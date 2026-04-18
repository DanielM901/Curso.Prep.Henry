package com.sistema8semanas.tracker.data.database.dao

import androidx.room.*
import com.sistema8semanas.tracker.data.database.entities.DailyMetricsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyMetricsDao {
    @Query("SELECT * FROM daily_metrics ORDER BY dateMillis DESC")
    fun getAll(): Flow<List<DailyMetricsEntity>>

    @Query("SELECT * FROM daily_metrics WHERE dateMillis BETWEEN :start AND :end ORDER BY dateMillis ASC")
    fun getByDateRange(start: Long, end: Long): Flow<List<DailyMetricsEntity>>

    @Query("SELECT * FROM daily_metrics WHERE dateMillis = :date LIMIT 1")
    suspend fun getByDate(date: Long): DailyMetricsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: DailyMetricsEntity): Long

    @Update
    suspend fun update(entry: DailyMetricsEntity)

    @Delete
    suspend fun delete(entry: DailyMetricsEntity)

    @Query("SELECT AVG(realWorkHours) FROM daily_metrics WHERE dateMillis BETWEEN :start AND :end")
    suspend fun avgRealWorkHours(start: Long, end: Long): Float?

    @Query("SELECT AVG(adminHours) FROM daily_metrics WHERE dateMillis BETWEEN :start AND :end")
    suspend fun avgAdminHours(start: Long, end: Long): Float?

    @Query("SELECT AVG(energyLevel) FROM daily_metrics WHERE dateMillis BETWEEN :start AND :end")
    suspend fun avgEnergy(start: Long, end: Long): Float?

    @Query("SELECT SUM(tasksCompleted) FROM daily_metrics WHERE dateMillis BETWEEN :start AND :end")
    suspend fun totalTasksCompleted(start: Long, end: Long): Int?
}
