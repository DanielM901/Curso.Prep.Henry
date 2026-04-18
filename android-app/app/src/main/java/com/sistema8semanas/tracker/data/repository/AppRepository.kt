package com.sistema8semanas.tracker.data.repository

import com.sistema8semanas.tracker.data.database.AppDatabase
import com.sistema8semanas.tracker.data.database.entities.*
import kotlinx.coroutines.flow.Flow

class AppRepository(private val db: AppDatabase) {

    // Daily Metrics
    val allMetrics: Flow<List<DailyMetricsEntity>> = db.dailyMetricsDao().getAll()

    fun metricsByRange(start: Long, end: Long) = db.dailyMetricsDao().getByDateRange(start, end)

    suspend fun getTodayMetrics(todayMs: Long) = db.dailyMetricsDao().getByDate(todayMs)

    suspend fun saveMetrics(entry: DailyMetricsEntity) {
        val existing = db.dailyMetricsDao().getByDate(entry.dateMillis)
        if (existing == null) db.dailyMetricsDao().insert(entry)
        else db.dailyMetricsDao().update(entry.copy(id = existing.id))
    }

    suspend fun weekAvgMetrics(start: Long, end: Long) = mapOf(
        "realWork" to (db.dailyMetricsDao().avgRealWorkHours(start, end) ?: 0f),
        "admin" to (db.dailyMetricsDao().avgAdminHours(start, end) ?: 0f),
        "energy" to (db.dailyMetricsDao().avgEnergy(start, end) ?: 0f),
        "tasks" to (db.dailyMetricsDao().totalTasksCompleted(start, end) ?: 0).toFloat()
    )

    // Daily Workflow
    val recentWorkflows: Flow<List<DailyWorkflowEntity>> = db.dailyWorkflowDao().getRecent()

    suspend fun getTodayWorkflow(todayMs: Long) = db.dailyWorkflowDao().getByDate(todayMs)

    suspend fun getLatestWorkflow() = db.dailyWorkflowDao().getLatest()

    suspend fun saveWorkflow(entry: DailyWorkflowEntity) {
        val existing = db.dailyWorkflowDao().getByDate(entry.dateMillis)
        if (existing == null) db.dailyWorkflowDao().insert(entry)
        else db.dailyWorkflowDao().update(entry.copy(id = existing.id))
    }

    // Tasks (Audit)
    val allTasks: Flow<List<TaskEntity>> = db.taskDao().getAll()

    suspend fun saveTask(task: TaskEntity) = db.taskDao().insert(task)
    suspend fun updateTask(task: TaskEntity) = db.taskDao().update(task)
    suspend fun deleteTask(task: TaskEntity) = db.taskDao().delete(task)
    suspend fun totalRecoverableHours() = db.taskDao().totalRecoverableHours() ?: 0f

    // Week Progress
    val allWeekProgress: Flow<List<WeekProgressEntity>> = db.weekProgressDao().getAll()

    suspend fun getWeekProgress(week: Int) = db.weekProgressDao().getByWeek(week)
    suspend fun getActiveWeek() = db.weekProgressDao().getActive()
    suspend fun saveWeekProgress(progress: WeekProgressEntity) = db.weekProgressDao().insert(progress)
    suspend fun updateWeekProgress(progress: WeekProgressEntity) = db.weekProgressDao().update(progress)

    // Knowledge Notes
    val allNotes: Flow<List<KnowledgeNoteEntity>> = db.knowledgeNoteDao().getAll()

    fun notesByCategory(category: String) = db.knowledgeNoteDao().getByCategory(category)
    val favoriteNotes: Flow<List<KnowledgeNoteEntity>> = db.knowledgeNoteDao().getFavorites()

    suspend fun saveNote(note: KnowledgeNoteEntity) = db.knowledgeNoteDao().insert(note)
    suspend fun updateNote(note: KnowledgeNoteEntity) = db.knowledgeNoteDao().update(note)
    suspend fun deleteNote(note: KnowledgeNoteEntity) = db.knowledgeNoteDao().delete(note)
}
