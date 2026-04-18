package com.sistema8semanas.tracker.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val isRepetitive: Boolean = false,
    val isPredictable: Boolean = false,
    val requiresUniqueExpertise: Boolean = false,
    val estimatedHoursWeekly: Float = 0f,
    val quadrant: String = "",   // AUTOMATIZABLE_TOTAL, AUTOMATIZABLE_PARCIAL, DELEGAR, SOLO_TU
    val createdAt: Long = System.currentTimeMillis()
)
