package com.sistema8semanas.tracker.data.database.dao

import androidx.room.*
import com.sistema8semanas.tracker.data.database.entities.KnowledgeNoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface KnowledgeNoteDao {
    @Query("SELECT * FROM knowledge_notes ORDER BY createdAt DESC")
    fun getAll(): Flow<List<KnowledgeNoteEntity>>

    @Query("SELECT * FROM knowledge_notes WHERE category = :category ORDER BY createdAt DESC")
    fun getByCategory(category: String): Flow<List<KnowledgeNoteEntity>>

    @Query("SELECT * FROM knowledge_notes WHERE isFavorite = 1 ORDER BY createdAt DESC")
    fun getFavorites(): Flow<List<KnowledgeNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: KnowledgeNoteEntity): Long

    @Update
    suspend fun update(note: KnowledgeNoteEntity)

    @Delete
    suspend fun delete(note: KnowledgeNoteEntity)
}
