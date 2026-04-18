package com.sistema8semanas.tracker.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sistema8semanas.tracker.data.database.entities.DailyMetricsEntity
import com.sistema8semanas.tracker.ui.components.*
import com.sistema8semanas.tracker.ui.theme.*
import com.sistema8semanas.tracker.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MetricsScreen(vm: AppViewModel) {
    val todayMetrics by vm.todayMetrics.collectAsStateWithLifecycle()
    val weeklyAvg by vm.weeklyAvg.collectAsStateWithLifecycle()
    val allMetrics by vm.allMetrics.collectAsStateWithLifecycle()

    var realWork by remember { mutableFloatStateOf(todayMetrics?.realWorkHours ?: 0f) }
    var adminWork by remember { mutableFloatStateOf(todayMetrics?.adminHours ?: 0f) }
    var tasksCompleted by remember { mutableIntStateOf(todayMetrics?.tasksCompleted ?: 0) }
    var energy by remember { mutableIntStateOf(todayMetrics?.energyLevel ?: 7) }
    var saved by remember { mutableStateOf(false) }

    LaunchedEffect(todayMetrics) {
        todayMetrics?.let {
            realWork = it.realWorkHours
            adminWork = it.adminHours
            tasksCompleted = it.tasksCompleted
            energy = it.energyLevel
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDark)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(NavyMedium, NavyDark)))
                .padding(top = 48.dp, start = 20.dp, end = 20.dp, bottom = 20.dp)
        ) {
            Column {
                Text("Métricas", style = MaterialTheme.typography.displayMedium,
                    color = TextPrimary, fontWeight = FontWeight.Bold)
                Text("4 métricas · 5 min diarios · Semana 7+",
                    style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // ── Resumen semanal ──────────────────────────────────────────────
            if (weeklyAvg.isNotEmpty()) {
                SectionTitle("Promedio esta semana")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MetricCircle(
                        value = String.format("%.1f", weeklyAvg["realWork"] ?: 0f),
                        label = "Horas\nTrabajo Real",
                        color = TealAccent,
                        size = 72.dp
                    )
                    MetricCircle(
                        value = String.format("%.1f", weeklyAvg["admin"] ?: 0f),
                        label = "Horas\nAdmin",
                        color = RedAccent,
                        size = 72.dp
                    )
                    MetricCircle(
                        value = "${weeklyAvg["tasks"]?.toInt() ?: 0}/15",
                        label = "Tareas\nCompletas",
                        color = BluePrimary,
                        size = 72.dp
                    )
                    MetricCircle(
                        value = String.format("%.1f", weeklyAvg["energy"] ?: 0f),
                        label = "Energía\nPromedio",
                        color = GoldAccent,
                        size = 72.dp
                    )
                }
                Spacer(Modifier.height(20.dp))
            }

            // ── Registro de hoy ──────────────────────────────────────────────
            val today = SimpleDateFormat("EEEE d", Locale("es")).format(Date()).replaceFirstChar { it.uppercase() }
            SectionTitle("Registro de hoy · $today")

            AppCard {
                // Métrica 1: Horas trabajo real
                MetricSection(
                    title = "1. Horas de Trabajo Real",
                    description = "Horas en lo que SOLO TÚ puedes hacer: criterio, expertise, relaciones.",
                    color = TealAccent
                ) {
                    HoursInput(
                        label = "Horas dedicadas a trabajo real:",
                        value = realWork,
                        onValueChange = { realWork = it; saved = false },
                        color = TealAccent
                    )
                }

                AppDivider()

                // Métrica 2: Horas admin/repetitivo
                MetricSection(
                    title = "2. Tiempo en Admin / Repetitivo",
                    description = "Correos, reportes de estado, tareas automatizables.",
                    color = RedAccent
                ) {
                    HoursInput(
                        label = "Horas en tareas administrativas:",
                        value = adminWork,
                        onValueChange = { adminWork = it; saved = false },
                        color = RedAccent
                    )
                }

                AppDivider()

                // Métrica 3: Prioridades completadas
                MetricSection(
                    title = "3. Tareas Completadas",
                    description = "¿Cuántas de tus 3 prioridades diarias terminaste?",
                    color = BluePrimary
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        listOf(0, 1, 2, 3).forEach { count ->
                            val selected = tasksCompleted == count
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (selected) BluePrimary.copy(alpha = 0.2f) else NavyLight
                                    )
                                    .border(
                                        if (selected) 2.dp else 1.dp,
                                        if (selected) BluePrimary else CardBorder,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { tasksCompleted = count; saved = false }
                                    .padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "$count",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = if (selected) BluePrimary else TextSecondary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    when (count) { 0 -> "Ninguna"; 1 -> "1"; 2 -> "2"; else -> "Todas" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (selected) BluePrimary else TextMuted
                                )
                            }
                        }
                    }
                }

                AppDivider()

                // Métrica 4: Energía
                MetricSection(
                    title = "4. Energía al Cierre",
                    description = "Tu nivel de energía y satisfacción al terminar la jornada.",
                    color = GoldAccent
                ) {
                    EnergySlider(value = energy, onValueChange = { energy = it; saved = false })
                }

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = {
                        vm.saveTodayMetrics(
                            DailyMetricsEntity(
                                dateMillis = vm.todayStartMs(),
                                realWorkHours = realWork,
                                adminHours = adminWork,
                                tasksCompleted = tasksCompleted,
                                energyLevel = energy
                            )
                        )
                        saved = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (saved) GreenAccent else BluePrimary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(if (saved) Icons.Filled.CheckCircle else Icons.Filled.Save, null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (saved) "Guardado" else "Guardar métricas de hoy",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Historial reciente ───────────────────────────────────────────
            if (allMetrics.isNotEmpty()) {
                SectionTitle("Historial reciente")
                val recent = allMetrics.take(7)
                val sdf = SimpleDateFormat("EEE d/M", Locale("es"))

                AppCard {
                    // Mini bar chart for energy
                    Text("Energía por día (últimos ${recent.size} días)",
                        style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        recent.reversed().forEach { entry ->
                            val barHeight = (entry.energyLevel / 10f * 60).dp
                            val barColor = when {
                                entry.energyLevel >= 7 -> GreenAccent
                                entry.energyLevel >= 4 -> GoldAccent
                                else -> RedAccent
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "${entry.energyLevel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = barColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(2.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(barHeight)
                                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                        .background(barColor.copy(alpha = 0.7f))
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    sdf.format(Date(entry.dateMillis)).split(" ").firstOrNull()?.take(3) ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }

                    AppDivider()

                    // Tabla rápida
                    recent.take(5).forEach { entry ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                sdf.format(Date(entry.dateMillis)).replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                modifier = Modifier.weight(1.5f)
                            )
                            Row(modifier = Modifier.weight(2.5f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                InfoChip("${entry.realWorkHours.toInt()}h real", TealAccent)
                                InfoChip("${entry.adminHours.toInt()}h admin", RedAccent)
                                InfoChip("${entry.tasksCompleted}/3", BluePrimary)
                            }
                            Text(
                                "⚡${entry.energyLevel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = GoldAccent
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Guía de las 4 métricas ───────────────────────────────────────
            SectionTitle("Guía de las 4 métricas")
            listOf(
                Triple("Horas de Trabajo Real", "Horas en lo que solo tú puedes hacer: criterio, expertise, relaciones personales.", TealAccent),
                Triple("Tiempo en Admin / Repetitivo", "Tu jornada total menos las horas de Trabajo Real.", RedAccent),
                Triple("Tareas Completadas", "1 punto por prioridad completada. Máx. 15 puntos/semana.", BluePrimary),
                Triple("Energía al Cierre", "Escala 1–10 cada día. Primera impresión, sin pensarlo mucho.", GoldAccent)
            ).forEach { (title, desc, color) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(color, androidx.compose.foundation.shape.CircleShape)
                            .padding(top = 6.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(title, style = MaterialTheme.typography.labelLarge, color = color, fontWeight = FontWeight.SemiBold)
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun MetricSection(
    title: String,
    description: String,
    color: Color,
    content: @Composable ColumnScope.() -> Unit
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(color, androidx.compose.foundation.shape.CircleShape)
            )
            Spacer(Modifier.width(8.dp))
            Text(title, style = MaterialTheme.typography.titleMedium,
                color = TextPrimary, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(2.dp))
        Text(description, style = MaterialTheme.typography.bodySmall, color = TextSecondary,
            modifier = Modifier.padding(start = 16.dp))
        Spacer(Modifier.height(10.dp))
        content()
    }
}
