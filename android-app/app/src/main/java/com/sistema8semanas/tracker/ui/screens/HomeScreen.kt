package com.sistema8semanas.tracker.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sistema8semanas.tracker.model.ALL_WEEKS
import com.sistema8semanas.tracker.ui.components.*
import com.sistema8semanas.tracker.ui.theme.*
import com.sistema8semanas.tracker.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    vm: AppViewModel,
    onNavigateToWeek: (Int) -> Unit,
    onNavigateToWorkflow: () -> Unit,
    onNavigateToMetrics: () -> Unit,
    onNavigateToAudit: () -> Unit
) {
    val currentWeek by vm.currentWeek.collectAsStateWithLifecycle()
    val streak by vm.streak.collectAsStateWithLifecycle()
    val todayWorkflow by vm.todayWorkflow.collectAsStateWithLifecycle()
    val weeklyAvg by vm.weeklyAvg.collectAsStateWithLifecycle()
    val allWeekProgress by vm.allWeekProgress.collectAsStateWithLifecycle()

    val weekData = ALL_WEEKS.getOrNull(currentWeek - 1)
    val todayLabel = SimpleDateFormat("EEEE, d 'de' MMMM", Locale("es")).format(Date())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDark)
            .verticalScroll(rememberScrollState())
    ) {
        // ── Header ──────────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(NavyMedium, NavyDark))
                )
                .padding(top = 48.dp, start = 20.dp, end = 20.dp, bottom = 24.dp)
        ) {
            Column {
                Text(
                    text = todayLabel.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Sistema 8 Semanas",
                    style = MaterialTheme.typography.displayMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Productividad con IA · Semana $currentWeek de 8",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BluePrimary
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        Column(modifier = Modifier.padding(horizontal = 20.dp)) {

            // ── Semana actual Hero Card ──────────────────────────────────────
            weekData?.let { week ->
                val weekCol = weekColor(currentWeek)
                GradientCard(
                    gradient = Brush.linearGradient(
                        listOf(weekCol.copy(alpha = 0.9f), weekCol.copy(alpha = 0.4f), NavyCard)
                    ),
                    onClick = { onNavigateToWeek(currentWeek) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            InfoChip("SEMANA $currentWeek ACTIVA", weekCol)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = week.title,
                                style = MaterialTheme.typography.headlineLarge,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = week.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary.copy(alpha = 0.8f)
                            )
                        }
                        Icon(
                            Icons.Filled.ArrowForwardIos,
                            contentDescription = null,
                            tint = TextPrimary.copy(alpha = 0.6f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    val progress = allWeekProgress.firstOrNull { it.weekNumber == currentWeek }
                    val doneTasks = vm.weekTasksDone(progress, currentWeek)
                    val totalTasks = week.tasks.size
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "$doneTasks/$totalTasks tareas completadas",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary.copy(alpha = 0.8f)
                        )
                        Text(
                            "${(doneTasks * 100f / totalTasks).toInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = weekCol,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    ProgressBar(
                        progress = doneTasks.toFloat() / totalTasks,
                        color = weekCol
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Stats rápidos ────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    label = "Racha",
                    value = "${streak}d",
                    icon = Icons.Filled.LocalFire,
                    color = GoldAccent,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Semana",
                    value = "$currentWeek/8",
                    icon = Icons.Filled.Timeline,
                    color = BluePrimary,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Energía",
                    value = "${weeklyAvg["energy"]?.toInt() ?: "-"}/10",
                    icon = Icons.Filled.BatteryChargingFull,
                    color = GreenAccent,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(20.dp))

            // ── Acciones rápidas ────────────────────────────────────────────
            SectionTitle("Acciones de hoy")

            val workflowMorning = todayWorkflow?.morningDone ?: false
            val workflowEvening = todayWorkflow?.eveningDone ?: false

            QuickActionCard(
                title = "Inicio del día",
                subtitle = if (workflowMorning) "Completado · 3 prioridades definidas" else "Define tus 3 prioridades · 5-10 min",
                icon = Icons.Filled.WbSunny,
                color = GoldAccent,
                done = workflowMorning,
                onClick = onNavigateToWorkflow
            )
            Spacer(Modifier.height(8.dp))
            QuickActionCard(
                title = "Métricas del día",
                subtitle = "Registra tus 4 métricas · 2 min",
                icon = Icons.Filled.BarChart,
                color = TealAccent,
                done = false,
                onClick = onNavigateToMetrics
            )
            Spacer(Modifier.height(8.dp))
            QuickActionCard(
                title = "Cierre del día",
                subtitle = if (workflowEvening) "Completado · Reflexión guardada" else "Reflexión y prioridades de mañana · 10-15 min",
                icon = Icons.Filled.NightlightRound,
                color = BlueSecondary,
                done = workflowEvening,
                onClick = onNavigateToWorkflow
            )

            Spacer(Modifier.height(20.dp))

            // ── Progreso global 8 semanas ────────────────────────────────────
            SectionTitle("Progreso general")

            AppCard {
                val overall = vm.overallProgress(allWeekProgress)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("8 semanas · ${(overall * 100).toInt()}% completado",
                        style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("${allWeekProgress.count { it.isCompleted }}/8 sem",
                        style = MaterialTheme.typography.labelLarge, color = TealAccent, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                ProgressBar(progress = overall, color = TealAccent, height = 10.dp)
                Spacer(Modifier.height(16.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ALL_WEEKS) { week ->
                        val progress = allWeekProgress.firstOrNull { it.weekNumber == week.number }
                        val wColor = weekColor(week.number)
                        val isActive = week.number == currentWeek
                        val isCompleted = progress?.isCompleted ?: false
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(
                                    when {
                                        isCompleted -> wColor
                                        isActive -> wColor.copy(alpha = 0.3f)
                                        else -> NavyLight
                                    },
                                    RoundedCornerShape(10.dp)
                                )
                                .border(
                                    if (isActive) 2.dp else 1.dp,
                                    if (isActive || isCompleted) wColor else CardBorder,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { onNavigateToWeek(week.number) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isCompleted) {
                                Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(20.dp))
                            } else {
                                Text(
                                    "${week.number}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isActive) wColor else TextMuted,
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Promesa del sistema ──────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(listOf(NavyCard, NavyLight))
                    )
                    .border(1.dp, BluePrimary.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Star, null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Promesa verificada", style = MaterialTheme.typography.labelLarge,
                            color = GoldAccent, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Si aplicas exactamente este sistema durante 8 semanas consecutivas, recuperarás un mínimo de 8 horas semanales de trabajo improductivo.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        lineHeight = 20.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Respaldado por Harvard Business School · McKinsey & Company · DHR Global",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    done: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(NavyCard)
            .border(
                1.dp,
                if (done) color.copy(alpha = 0.4f) else CardBorder,
                RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(
                    if (done) color.copy(alpha = 0.2f) else NavyLight,
                    RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (done) Icons.Filled.CheckCircle else icon,
                contentDescription = null,
                tint = if (done) color else TextSecondary,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Icon(Icons.Filled.ChevronRight, null, tint = TextMuted, modifier = Modifier.size(18.dp))
    }
}
