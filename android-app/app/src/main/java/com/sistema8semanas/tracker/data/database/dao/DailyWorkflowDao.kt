package com.sistema8semanas.tracker.data.database.dao

import androidx.room.*
import com.sistema8semanas.tracker.data.database.entities.DailyWorkflowEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyWorkflowDao {
    @Query("SELECT * FROM daily_workflow ORDER BY dateMillis DESC LIMIT 30")
    fun getRecent(): Flow<List<DailyWorkflowEntity>>

    @Query("SELECT * FROM daily_workflow WHERE dateMillis = :date LIMIT 1")
    suspend fun getByDate(date: Long): DailyWorkflowEntity?

    @Query("SELECT * FROM daily_workflow ORDER BY dateMillis DESC LIMIT 1")
    suspend fun getLatest(): DailyWorkflowEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: DailyWorkflowEntity): Long

    @Update
    suspend fun update(entry: DailyWorkflowEntity)
}
