package com.sistema8semanas.tracker.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.sistema8semanas.tracker.data.database.dao.*
import com.sistema8semanas.tracker.data.database.entities.*

@Database(
    entities = [
        DailyMetricsEntity::class,
        DailyWorkflowEntity::class,
        TaskEntity::class,
        WeekProgressEntity::class,
        KnowledgeNoteEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dailyMetricsDao(): DailyMetricsDao
    abstract fun dailyWorkflowDao(): DailyWorkflowDao
    abstract fun taskDao(): TaskDao
    abstract fun weekProgressDao(): WeekProgressDao
    abstract fun knowledgeNoteDao(): KnowledgeNoteDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sistema8semanas.db"
                ).build().also { INSTANCE = it }
            }
    }
}
