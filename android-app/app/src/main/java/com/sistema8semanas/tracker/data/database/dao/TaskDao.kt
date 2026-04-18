package com.sistema8semanas.tracker.data.database.dao

import androidx.room.*
import com.sistema8semanas.tracker.data.database.entities.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY quadrant ASC, estimatedHoursWeekly DESC")
    fun getAll(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE quadrant = :quadrant")
    fun getByQuadrant(quadrant: String): Flow<List<TaskEntity>>

    @Query("SELECT SUM(estimatedHoursWeekly) FROM tasks WHERE quadrant IN ('AUTOMATIZABLE_TOTAL','AUTOMATIZABLE_PARCIAL')")
    suspend fun totalRecoverableHours(): Float?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: TaskEntity): Long

    @Update
    suspend fun update(task: TaskEntity)

    @Delete
    suspend fun delete(task: TaskEntity)

    @Query("DELETE FROM tasks")
    suspend fun deleteAll()
}
