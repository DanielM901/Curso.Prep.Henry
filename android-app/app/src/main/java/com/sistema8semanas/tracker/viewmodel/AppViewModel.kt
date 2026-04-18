package com.sistema8semanas.tracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sistema8semanas.tracker.data.database.AppDatabase
import com.sistema8semanas.tracker.data.database.entities.*
import com.sistema8semanas.tracker.data.repository.AppRepository
import com.sistema8semanas.tracker.model.ALL_WEEKS
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = AppRepository(AppDatabase.getInstance(app))

    // ── State Flows ──────────────────────────────────────────────────────────

    val allMetrics = repo.allMetrics.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val allTasks = repo.allTasks.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val allWeekProgress = repo.allWeekProgress.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val allNotes = repo.allNotes.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val recentWorkflows = repo.recentWorkflows.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _todayWorkflow = MutableStateFlow<DailyWorkflowEntity?>(null)
    val todayWorkflow: StateFlow<DailyWorkflowEntity?> = _todayWorkflow

    private val _todayMetrics = MutableStateFlow<DailyMetricsEntity?>(null)
    val todayMetrics: StateFlow<DailyMetricsEntity?> = _todayMetrics

    private val _currentWeek = MutableStateFlow(1)
    val currentWeek: StateFlow<Int> = _currentWeek

    private val _weeklyAvg = MutableStateFlow(mapOf<String, Float>())
    val weeklyAvg: StateFlow<Map<String, Float>> = _weeklyAvg

    private val _streak = MutableStateFlow(0)
    val streak: StateFlow<Int> = _streak

    init {
        loadTodayData()
        loadCurrentWeek()
        loadWeeklyAvg()
        calculateStreak()
    }

    // ── Date Helpers ─────────────────────────────────────────────────────────

    fun todayStartMs(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun weekStartMs(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    // ── Loaders ──────────────────────────────────────────────────────────────

    private fun loadTodayData() {
        viewModelScope.launch {
            val today = todayStartMs()
            _todayWorkflow.value = repo.getTodayWorkflow(today)
            _todayMetrics.value = repo.getTodayMetrics(today)
        }
    }

    private fun loadCurrentWeek() {
        viewModelScope.launch {
            val active = repo.getActiveWeek()
            if (active != null) {
                _currentWeek.value = active.weekNumber
            } else {
                // Initialize week 1 as active
                repo.saveWeekProgress(
                    WeekProgressEntity(
                        weekNumber = 1,
                        isActive = true,
                        startedAt = System.currentTimeMillis()
                    )
                )
                _currentWeek.value = 1
            }
        }
    }

    private fun loadWeeklyAvg() {
        viewModelScope.launch {
            val start = weekStartMs()
            val end = start + 7 * 24 * 60 * 60 * 1000L
            _weeklyAvg.value = repo.weekAvgMetrics(start, end)
        }
    }

    private fun calculateStreak() {
        viewModelScope.launch {
            allMetrics.collect { metrics ->
                if (metrics.isEmpty()) { _streak.value = 0; return@collect }
                var count = 0
                val cal = Calendar.getInstance()
                cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
                val sortedDays = metrics.map { it.dateMillis }.sortedDescending()
                var expected = cal.timeInMillis
                for (day in sortedDays) {
                    if (day >= expected) { count++; expected -= 86_400_000L }
                    else break
                }
                _streak.value = count
            }
        }
    }

    // ── Workflow Actions ─────────────────────────────────────────────────────

    fun saveTodayWorkflow(entry: DailyWorkflowEntity) {
        viewModelScope.launch {
            repo.saveWorkflow(entry.copy(dateMillis = todayStartMs()))
            _todayWorkflow.value = entry
        }
    }

    fun updateWorkflowMorning(done: Boolean) {
        viewModelScope.launch {
            val current = _todayWorkflow.value ?: DailyWorkflowEntity(dateMillis = todayStartMs())
            val updated = current.copy(morningDone = done)
            repo.saveWorkflow(updated)
            _todayWorkflow.value = updated
        }
    }

    fun updateWorkflowMidday(done: Boolean) {
        viewModelScope.launch {
            val current = _todayWorkflow.value ?: DailyWorkflowEntity(dateMillis = todayStartMs())
            val updated = current.copy(middayDone = done)
            repo.saveWorkflow(updated)
            _todayWorkflow.value = updated
        }
    }

    fun updateWorkflowEvening(done: Boolean) {
        viewModelScope.launch {
            val current = _todayWorkflow.value ?: DailyWorkflowEntity(dateMillis = todayStartMs())
            val updated = current.copy(eveningDone = done)
            repo.saveWorkflow(updated)
            _todayWorkflow.value = updated
        }
    }

    fun setPriorities(p1: String, p2: String, p3: String) {
        viewModelScope.launch {
            val current = _todayWorkflow.value ?: DailyWorkflowEntity(dateMillis = todayStartMs())
            val updated = current.copy(priority1 = p1, priority2 = p2, priority3 = p3, morningDone = true)
            repo.saveWorkflow(updated)
            _todayWorkflow.value = updated
        }
    }

    fun togglePriorityDone(index: Int, done: Boolean) {
        viewModelScope.launch {
            val current = _todayWorkflow.value ?: return@launch
            val updated = when (index) {
                0 -> current.copy(priority1Done = done)
                1 -> current.copy(priority2Done = done)
                else -> current.copy(priority3Done = done)
            }
            repo.saveWorkflow(updated)
            _todayWorkflow.value = updated
        }
    }

    fun setEveningReview(learning: String, energy: Int) {
        viewModelScope.launch {
            val current = _todayWorkflow.value ?: DailyWorkflowEntity(dateMillis = todayStartMs())
            val updated = current.copy(learningOfDay = learning, energyLevel = energy, eveningDone = true)
            repo.saveWorkflow(updated)
            _todayWorkflow.value = updated
            // Also save energy to metrics
            val metrics = _todayMetrics.value ?: DailyMetricsEntity(dateMillis = todayStartMs())
            saveTodayMetrics(metrics.copy(energyLevel = energy))
        }
    }

    // ── Metrics Actions ──────────────────────────────────────────────────────

    fun saveTodayMetrics(entry: DailyMetricsEntity) {
        viewModelScope.launch {
            val saved = entry.copy(dateMillis = todayStartMs())
            repo.saveMetrics(saved)
            _todayMetrics.value = saved
            loadWeeklyAvg()
        }
    }

    // ── Task/Audit Actions ───────────────────────────────────────────────────

    fun addTask(task: TaskEntity) {
        viewModelScope.launch { repo.saveTask(classifyTask(task)) }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch { repo.deleteTask(task) }
    }

    fun updateTask(task: TaskEntity) {
        viewModelScope.launch { repo.updateTask(classifyTask(task)) }
    }

    private fun classifyTask(task: TaskEntity): TaskEntity {
        val quadrant = when {
            task.isRepetitive && task.isPredictable && !task.requiresUniqueExpertise -> "AUTOMATIZABLE_TOTAL"
            task.isRepetitive && task.isPredictable && task.requiresUniqueExpertise -> "AUTOMATIZABLE_PARCIAL"
            !task.isRepetitive && !task.requiresUniqueExpertise -> "DELEGAR"
            else -> "SOLO_TU"
        }
        return task.copy(quadrant = quadrant)
    }

    // ── Week Progress Actions ────────────────────────────────────────────────

    fun toggleWeekTask(weekNum: Int, taskIndex: Int, done: Boolean) {
        viewModelScope.launch {
            val current = repo.getWeekProgress(weekNum)
                ?: WeekProgressEntity(weekNumber = weekNum, isActive = weekNum == _currentWeek.value)
            val updated = when (taskIndex) {
                0 -> current.copy(task1Done = done)
                1 -> current.copy(task2Done = done)
                2 -> current.copy(task3Done = done)
                3 -> current.copy(task4Done = done)
                else -> current.copy(task5Done = done)
            }
            repo.saveWeekProgress(updated)
        }
    }

    fun activateWeek(weekNum: Int) {
        viewModelScope.launch {
            // Deactivate current
            val active = repo.getActiveWeek()
            if (active != null) repo.saveWeekProgress(active.copy(isActive = false))
            // Activate new
            val target = repo.getWeekProgress(weekNum)
                ?: WeekProgressEntity(weekNumber = weekNum)
            repo.saveWeekProgress(target.copy(isActive = true, startedAt = System.currentTimeMillis()))
            _currentWeek.value = weekNum
        }
    }

    fun completeWeek(weekNum: Int) {
        viewModelScope.launch {
            val current = repo.getWeekProgress(weekNum)
                ?: WeekProgressEntity(weekNumber = weekNum)
            repo.saveWeekProgress(current.copy(isCompleted = true, completedAt = System.currentTimeMillis(), isActive = false))
            if (weekNum < 8) activateWeek(weekNum + 1)
        }
    }

    // ── Knowledge Notes Actions ──────────────────────────────────────────────

    fun saveNote(note: KnowledgeNoteEntity) {
        viewModelScope.launch { repo.saveNote(note) }
    }

    fun deleteNote(note: KnowledgeNoteEntity) {
        viewModelScope.launch { repo.deleteNote(note) }
    }

    fun toggleNoteFavorite(note: KnowledgeNoteEntity) {
        viewModelScope.launch { repo.updateNote(note.copy(isFavorite = !note.isFavorite)) }
    }

    // ── Computed ─────────────────────────────────────────────────────────────

    fun weekTasksDone(progress: WeekProgressEntity?, weekNum: Int): Int {
        if (progress == null) return 0
        val total = ALL_WEEKS.getOrNull(weekNum - 1)?.tasks?.size ?: 0
        return listOf(progress.task1Done, progress.task2Done, progress.task3Done,
            progress.task4Done, progress.task5Done).take(total).count { it }
    }

    fun overallProgress(progressList: List<WeekProgressEntity>): Float {
        if (progressList.isEmpty()) return 0f
        val totalTasks = ALL_WEEKS.sumOf { it.tasks.size }
        val doneTasks = progressList.sumOf { p ->
            val week = ALL_WEEKS.getOrNull(p.weekNumber - 1) ?: return@sumOf 0
            listOf(p.task1Done, p.task2Done, p.task3Done, p.task4Done, p.task5Done)
                .take(week.tasks.size).count { it }
        }
        return doneTasks.toFloat() / totalTasks
    }
}
