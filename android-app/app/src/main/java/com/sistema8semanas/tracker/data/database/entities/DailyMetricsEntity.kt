package com.sistema8semanas.tracker.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_metrics")
data class DailyMetricsEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateMillis: Long,
    val realWorkHours: Float = 0f,
    val adminHours: Float = 0f,
    val tasksCompleted: Int = 0,     // 0-3
    val energyLevel: Int = 5,        // 1-10
    val notes: String = ""
)
