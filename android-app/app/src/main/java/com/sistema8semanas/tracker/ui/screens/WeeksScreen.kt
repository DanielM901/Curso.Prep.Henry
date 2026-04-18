package com.sistema8semanas.tracker.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sistema8semanas.tracker.data.database.entities.WeekProgressEntity
import com.sistema8semanas.tracker.model.ALL_WEEKS
import com.sistema8semanas.tracker.model.WeekData
import com.sistema8semanas.tracker.ui.components.*
import com.sistema8semanas.tracker.ui.theme.*
import com.sistema8semanas.tracker.viewmodel.AppViewModel

@Composable
fun WeeksScreen(vm: AppViewModel, onWeekClick: (Int) -> Unit) {
    val currentWeek by vm.currentWeek.collectAsStateWithLifecycle()
    val allProgress by vm.allWeekProgress.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDark)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(NavyMedium, NavyDark)))
                .padding(top = 48.dp, start = 20.dp, end = 20.dp, bottom = 20.dp)
        ) {
            Column {
                Text("Hoja de Ruta", style = MaterialTheme.typography.displayMedium,
                    color = TextPrimary, fontWeight = FontWeight.Bold)
                Text("8 semanas · 1 semana · 1 prioridad",
                    style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(ALL_WEEKS) { week ->
                val progress = allProgress.firstOrNull { it.weekNumber == week.number }
                WeekRowCard(
                    week = week,
                    progress = progress,
                    isActive = week.number == currentWeek,
                    doneTasks = vm.weekTasksDone(progress, week.number),
                    onClick = { onWeekClick(week.number) }
                )
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun WeekRowCard(
    week: WeekData,
    progress: WeekProgressEntity?,
    isActive: Boolean,
    doneTasks: Int,
    onClick: () -> Unit
) {
    val color = weekColor(week.number)
    val isCompleted = progress?.isCompleted ?: false
    val totalTasks = week.tasks.size
    val weekProgress = doneTasks.toFloat() / totalTasks

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(NavyCard)
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) color else CardBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Week number circle
        Box(
            modifier = Modifier
                .size(52.dp)
                .background(
                    when {
                        isCompleted -> color
                        isActive -> color.copy(alpha = 0.2f)
                        else -> NavyLight
                    },
                    RoundedCornerShape(14.dp)
                )
                .border(
                    2.dp,
                    if (isCompleted || isActive) color else CardBorder,
                    RoundedCornerShape(14.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isCompleted) {
                Icon(Icons.Filled.Check, null, tint = androidx.compose.ui.graphics.Color.White,
                    modifier = Modifier.size(24.dp))
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("S", style = MaterialTheme.typography.bodySmall, color = if (isActive) color else TextMuted)
                    Text("${week.number}", style = MaterialTheme.typography.headlineSmall,
                        color = if (isActive) color else TextSecondary, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(week.title, style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary, fontWeight = FontWeight.SemiBold)
                if (isActive) {
                    Spacer(Modifier.width(8.dp))
                    InfoChip("ACTIVA", color)
                }
            }
            Text(week.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Spacer(Modifier.height(8.dp))
            ProgressBar(progress = weekProgress, color = color, height = 5.dp)
            Spacer(Modifier.height(4.dp))
            Text("$doneTasks/$totalTasks tareas", style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }

        Spacer(Modifier.width(12.dp))
        Icon(Icons.Filled.ChevronRight, null, tint = TextMuted, modifier = Modifier.size(20.dp))
    }
}

// ── Week Detail Screen ────────────────────────────────────────────────────────

@Composable
fun WeekDetailScreen(
    weekNum: Int,
    vm: AppViewModel,
    onBack: () -> Unit,
    onNavigateToAudit: () -> Unit,
    onNavigateToPrompts: () -> Unit
) {
    val week = ALL_WEEKS.getOrNull(weekNum - 1) ?: return
    val allProgress by vm.allWeekProgress.collectAsStateWithLifecycle()
    val progress = allProgress.firstOrNull { it.weekNumber == weekNum }
    val color = weekColor(weekNum)
    val currentWeek by vm.currentWeek.collectAsStateWithLifecycle()
    val isActive = weekNum == currentWeek

    val taskDone = listOf(
        progress?.task1Done ?: false,
        progress?.task2Done ?: false,
        progress?.task3Done ?: false,
        progress?.task4Done ?: false,
        progress?.task5Done ?: false
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDark)
    ) {
        // Top bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(color.copy(alpha = 0.3f), NavyDark)))
                .padding(top = 48.dp, start = 20.dp, end = 20.dp, bottom = 24.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, null, tint = TextPrimary)
                    }
                    Spacer(Modifier.width(4.dp))
                    WeekBadge(weekNum)
                    if (isActive) {
                        Spacer(Modifier.width(8.dp))
                        InfoChip("ACTIVA", color)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(week.title, style = MaterialTheme.typography.displayMedium,
                    color = TextPrimary, fontWeight = FontWeight.Bold)
                Text(week.subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // Objective
            AppCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.TrackChanges, null, tint = color, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Objetivo de la semana", style = MaterialTheme.typography.labelLarge,
                        color = color, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                Text(week.objective, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }

            Spacer(Modifier.height(16.dp))

            // Tasks
            AppCard {
                Text("Tareas de la semana", style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(12.dp))
                week.tasks.forEachIndexed { index, task ->
                    CheckableTask(
                        text = task,
                        checked = taskDone.getOrElse(index) { false },
                        onChecked = { done -> vm.toggleWeekTask(weekNum, index, done) }
                    )
                    if (index < week.tasks.size - 1) {
                        HorizontalDivider(color = DividerColor, thickness = 1.dp)
                    }
                }

                Spacer(Modifier.height(12.dp))
                val doneTasks = taskDone.take(week.tasks.size).count { it }
                ProgressBar(progress = doneTasks.toFloat() / week.tasks.size, color = color)
                Spacer(Modifier.height(4.dp))
                Text("$doneTasks de ${week.tasks.size} completadas",
                    style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }

            Spacer(Modifier.height(16.dp))

            // Expected result
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(color.copy(alpha = 0.08f))
                    .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.EmojiEvents, null, tint = color, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Resultado esperado", style = MaterialTheme.typography.labelLarge,
                            color = color, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(week.expectedResult, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            }

            if (week.tip.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(GoldAccent.copy(alpha = 0.06f))
                        .border(1.dp, GoldAccent.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Row {
                        Icon(Icons.Filled.Lightbulb, null, tint = GoldAccent,
                            modifier = Modifier.size(18.dp).padding(top = 2.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(week.tip, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Week-specific shortcuts
            when (weekNum) {
                1 -> {
                    Text("Herramienta de esta semana", style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = onNavigateToAudit,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = color),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Analytics, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Abrir Auditoría de Tiempo", fontWeight = FontWeight.SemiBold)
                    }
                }
                2, 3, 4, 5, 6 -> {
                    Button(
                        onClick = onNavigateToPrompts,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = color),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.AutoAwesome, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Ver Prompts de esta semana", fontWeight = FontWeight.SemiBold)
                    }
                }
                else -> {}
            }

            // Complete week button
            if (isActive && !( progress?.isCompleted ?: false)) {
                val doneTasks = taskDone.take(week.tasks.size).count { it }
                if (doneTasks == week.tasks.size) {
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { vm.completeWeek(weekNum) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = GreenAccent),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.CheckCircle, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Completar Semana $weekNum", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}
