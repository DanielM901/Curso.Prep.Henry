package com.sistema8semanas.tracker.data.database.dao

import androidx.room.*
import com.sistema8semanas.tracker.data.database.entities.WeekProgressEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WeekProgressDao {
    @Query("SELECT * FROM week_progress ORDER BY weekNumber ASC")
    fun getAll(): Flow<List<WeekProgressEntity>>

    @Query("SELECT * FROM week_progress WHERE weekNumber = :week LIMIT 1")
    suspend fun getByWeek(week: Int): WeekProgressEntity?

    @Query("SELECT * FROM week_progress WHERE isActive = 1 LIMIT 1")
    suspend fun getActive(): WeekProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(progress: WeekProgressEntity)

    @Update
    suspend fun update(progress: WeekProgressEntity)
}
