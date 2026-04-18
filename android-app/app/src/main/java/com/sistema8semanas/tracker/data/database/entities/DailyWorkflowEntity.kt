package com.sistema8semanas.tracker.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_workflow")
data class DailyWorkflowEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateMillis: Long,
    val priority1: String = "",
    val priority2: String = "",
    val priority3: String = "",
    val priority1Done: Boolean = false,
    val priority2Done: Boolean = false,
    val priority3Done: Boolean = false,
    val morningDone: Boolean = false,
    val middayDone: Boolean = false,
    val eveningDone: Boolean = false,
    val pendingFromYesterday: String = "",
    val learningOfDay: String = "",
    val energyLevel: Int = 5
)
