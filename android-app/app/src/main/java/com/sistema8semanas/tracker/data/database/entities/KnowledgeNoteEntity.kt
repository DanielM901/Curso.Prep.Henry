package com.sistema8semanas.tracker.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "knowledge_notes")
data class KnowledgeNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val category: String,   // MIS_PROMPTS, MIS_PROCESOS, LO_QUE_FUNCIONA, RECURSOS
    val createdAt: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false
)
