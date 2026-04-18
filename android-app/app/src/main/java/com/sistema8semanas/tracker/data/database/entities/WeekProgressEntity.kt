package com.sistema8semanas.tracker.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "week_progress")
data class WeekProgressEntity(
    @PrimaryKey val weekNumber: Int,
    val startedAt: Long = 0L,
    val completedAt: Long = 0L,
    val isActive: Boolean = false,
    val isCompleted: Boolean = false,
    val task1Done: Boolean = false,
    val task2Done: Boolean = false,
    val task3Done: Boolean = false,
    val task4Done: Boolean = false,
    val task5Done: Boolean = false,
    val weekNotes: String = "",
    val hoursRecovered: Float = 0f
)
