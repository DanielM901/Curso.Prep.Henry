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
import com.sistema8semanas.tracker.data.database.entities.TaskEntity
import com.sistema8semanas.tracker.ui.components.*
import com.sistema8semanas.tracker.ui.theme.*
import com.sistema8semanas.tracker.viewmodel.AppViewModel

private const val AUTOMATIZABLE_TOTAL = "AUTOMATIZABLE_TOTAL"
private const val AUTOMATIZABLE_PARCIAL = "AUTOMATIZABLE_PARCIAL"
private const val DELEGAR = "DELEGAR"
private const val SOLO_TU = "SOLO_TU"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuditScreen(vm: AppViewModel) {
    val tasks by vm.allTasks.collectAsStateWithLifecycle()
    var showAddSheet by remember { mutableStateOf(false) }

    val byQuadrant = tasks.groupBy { it.quadrant }
    val recoverableHours = tasks
        .filter { it.quadrant != SOLO_TU }
        .sumOf { it.estimatedHoursWeekly.toDouble() }
        .toFloat()
    val totalHours = tasks.sumOf { it.estimatedHoursWeekly.toDouble() }.toFloat()

    if (showAddSheet) {
        AddTaskSheet(
            onDismiss = { showAddSheet = false },
            onAdd = { name, hours, repetitive, predictable, expertise ->
                vm.addTask(name, hours, repetitive, predictable, expertise)
                showAddSheet = false
            }
        )
        return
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
                Text(
                    "Auditoría de Tiempo",
                    style = MaterialTheme.typography.displayMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Semana 1 · Clasifica cada tarea con 3 preguntas",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Summary card
            if (tasks.isNotEmpty()) {
                item {
                    RecoverySummaryCard(
                        recoverableHours = recoverableHours,
                        totalHours = totalHours,
                        taskCount = tasks.size
                    )
                }
            }

            // Add task button
            item {
                Button(
                    onClick = { showAddSheet = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.Add, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Agregar tarea", fontWeight = FontWeight.SemiBold)
                }
            }

            // Empty state
            if (tasks.isEmpty()) {
                item {
                    EmptyAuditState()
                }
            }

            // Quadrants
            val quadrantOrder = listOf(SOLO_TU, AUTOMATIZABLE_PARCIAL, DELEGAR, AUTOMATIZABLE_TOTAL)
            quadrantOrder.forEach { quadrant ->
                val quadrantTasks = byQuadrant[quadrant] ?: emptyList()
                if (quadrantTasks.isNotEmpty()) {
                    item {
                        QuadrantHeader(quadrant)
                    }
                    items(quadrantTasks) { task ->
                        TaskAuditCard(task = task, onDelete = { vm.deleteTask(task) })
                    }
                }
            }

            // 3-question guide
            item {
                Spacer(Modifier.height(8.dp))
                SectionTitle("Las 3 preguntas clave")
                AuditGuideCard()
            }

            item { Spacer(Modifier.height(32.dp)) }
        }
    }
}

@Composable
private fun RecoverySummaryCard(recoverableHours: Float, totalHours: Float, taskCount: Int) {
    val recoverablePercent = if (totalHours > 0) recoverableHours / totalHours else 0f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(TealAccent.copy(alpha = 0.15f), BluePrimary.copy(alpha = 0.1f))))
            .border(1.dp, TealAccent.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.TrendingUp, null, tint = TealAccent, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    "Horas recuperables",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MetricCircle(
                    value = String.format("%.1f", recoverableHours),
                    label = "Horas\nrecuperables",
                    color = TealAccent,
                    size = 68.dp
                )
                MetricCircle(
                    value = String.format("%.1f", totalHours),
                    label = "Horas\ntotales",
                    color = BluePrimary,
                    size = 68.dp
                )
                MetricCircle(
                    value = "${(recoverablePercent * 100).toInt()}%",
                    label = "Del tiempo\nrecuperable",
                    color = GreenAccent,
                    size = 68.dp
                )
            }
            Spacer(Modifier.height(10.dp))
            ProgressBar(progress = recoverablePercent, color = TealAccent, height = 8.dp)
            Spacer(Modifier.height(6.dp))
            Text(
                "$taskCount tareas analizadas",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun EmptyAuditState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Filled.Analytics,
            null,
            tint = BluePrimary.copy(alpha = 0.5f),
            modifier = Modifier.size(56.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "Aún no hay tareas",
            style = MaterialTheme.typography.titleMedium,
            color = TextSecondary
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Agrega las tareas de tu semana\npara descubrir cuáles puedes recuperar",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
    }
}

@Composable
private fun QuadrantHeader(quadrant: String) {
    val (title, description, color, icon) = when (quadrant) {
        SOLO_TU -> QuadrantInfo(
            "Solo Tú",
            "Criterio único · Expertise · Relaciones personales",
            TealAccent,
            Icons.Filled.Person
        )
        AUTOMATIZABLE_PARCIAL -> QuadrantInfo(
            "Automatizable Parcialmente",
            "IA puede hacer el 80% · Tú revisas y ajustas",
            BluePrimary,
            Icons.Filled.AutoAwesome
        )
        DELEGAR -> QuadrantInfo(
            "Delegar",
            "Otro puede hacerlo completamente",
            GoldAccent,
            Icons.Filled.GroupWork
        )
        AUTOMATIZABLE_TOTAL -> QuadrantInfo(
            "Automatizable Totalmente",
            "IA o herramientas pueden hacerlo sin supervisión",
            GreenAccent,
            Icons.Filled.SmartToy
        )
        else -> QuadrantInfo("Otro", "", TextMuted, Icons.Filled.Help)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.1f))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Column {
            Text(title, style = MaterialTheme.typography.labelLarge, color = color, fontWeight = FontWeight.Bold)
            Text(description, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
    }
}

private data class QuadrantInfo(
    val title: String,
    val description: String,
    val color: androidx.compose.ui.graphics.Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
private fun TaskAuditCard(task: TaskEntity, onDelete: () -> Unit) {
    val quadrantColor = when (task.quadrant) {
        SOLO_TU -> TealAccent
        AUTOMATIZABLE_PARCIAL -> BluePrimary
        DELEGAR -> GoldAccent
        AUTOMATIZABLE_TOTAL -> GreenAccent
        else -> TextMuted
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(NavyCard)
            .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(40.dp)
                .background(quadrantColor, RoundedCornerShape(2.dp))
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                task.name,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (task.isRepetitive) SmallTag("Repetitiva", NavyLight)
                if (task.isPredictable) SmallTag("Predecible", NavyLight)
                if (!task.requiresUniqueExpertise) SmallTag("Sin expertise único", NavyLight)
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                "${task.estimatedHoursWeekly}h/sem",
                style = MaterialTheme.typography.labelMedium,
                color = quadrantColor,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Filled.DeleteOutline, null, tint = TextMuted, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun SmallTag(text: String, bgColor: androidx.compose.ui.graphics.Color) {
    Box(
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}

@Composable
private fun AuditGuideCard() {
    AppCard {
        listOf(
            Triple(
                "¿Es repetitiva?",
                "¿La haces más de una vez con el mismo proceso?",
                BluePrimary
            ),
            Triple(
                "¿Es predecible?",
                "¿Sabes de antemano cómo hacerla paso a paso?",
                GoldAccent
            ),
            Triple(
                "¿Requiere expertise único?",
                "¿Solo TÚ puedes hacerla con tu criterio/relaciones?",
                TealAccent
            )
        ).forEachIndexed { index, (q, desc, color) ->
            if (index > 0) AppDivider()
            Row(
                modifier = Modifier.padding(vertical = 8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(color.copy(alpha = 0.15f), RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "${index + 1}",
                        style = MaterialTheme.typography.labelMedium,
                        color = color,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(q, style = MaterialTheme.typography.labelLarge, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    Text(desc, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }

        AppDivider()
        Spacer(Modifier.height(4.dp))
        Text(
            "Clasificación automática",
            style = MaterialTheme.typography.labelLarge,
            color = TextSecondary,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(8.dp))
        listOf(
            Triple("Solo Tú", "Requiere expertise único → irremplazable", TealAccent),
            Triple("Automatizable Parcial", "Repetitiva + predecible, sin expertise", BluePrimary),
            Triple("Delegar", "No repetitiva pero no requiere tu expertise", GoldAccent),
            Triple("Automatizable Total", "Repetitiva + predecible + sin expertise", GreenAccent)
        ).forEach { (title, rule, color) ->
            Row(
                modifier = Modifier.padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(color, androidx.compose.foundation.shape.CircleShape)
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(title, style = MaterialTheme.typography.labelMedium, color = color, fontWeight = FontWeight.SemiBold)
                    Text(rule, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddTaskSheet(
    onDismiss: () -> Unit,
    onAdd: (String, Float, Boolean, Boolean, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var hours by remember { mutableFloatStateOf(1f) }
    var repetitive by remember { mutableStateOf(false) }
    var predictable by remember { mutableStateOf(false) }
    var expertise by remember { mutableStateOf(true) }

    val quadrant = when {
        expertise -> SOLO_TU
        repetitive && predictable -> AUTOMATIZABLE_TOTAL
        repetitive || predictable -> AUTOMATIZABLE_PARCIAL
        else -> DELEGAR
    }
    val quadrantColor = when (quadrant) {
        SOLO_TU -> TealAccent
        AUTOMATIZABLE_TOTAL -> GreenAccent
        AUTOMATIZABLE_PARCIAL -> BluePrimary
        else -> GoldAccent
    }
    val quadrantLabel = when (quadrant) {
        SOLO_TU -> "Solo Tú"
        AUTOMATIZABLE_TOTAL -> "Automatizable Total"
        AUTOMATIZABLE_PARCIAL -> "Automatizable Parcial"
        else -> "Delegar"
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.ArrowBack, null, tint = TextPrimary)
                    }
                    Text(
                        "Nueva tarea",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Task name
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nombre de la tarea", color = TextMuted) },
                placeholder = { Text("Ej: Redactar reportes semanales", color = TextMuted) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BluePrimary,
                    unfocusedBorderColor = CardBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = BluePrimary,
                    focusedContainerColor = NavyCard,
                    unfocusedContainerColor = NavyCard,
                    focusedLabelColor = BluePrimary
                ),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Hours
            AppCard {
                Text(
                    "Horas semanales estimadas",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
                Spacer(Modifier.height(10.dp))
                HoursInput(
                    label = "Horas que dedicas a esta tarea:",
                    value = hours,
                    onValueChange = { hours = it },
                    color = BluePrimary
                )
            }

            // 3 questions
            AppCard {
                Text(
                    "Las 3 preguntas clave",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(12.dp))

                QuestionToggle(
                    question = "¿Es repetitiva?",
                    description = "La haces más de una vez con el mismo proceso",
                    checked = repetitive,
                    color = BluePrimary,
                    onToggle = { repetitive = it }
                )
                AppDivider()
                QuestionToggle(
                    question = "¿Es predecible?",
                    description = "Sabes de antemano cómo hacerla paso a paso",
                    checked = predictable,
                    color = GoldAccent,
                    onToggle = { predictable = it }
                )
                AppDivider()
                QuestionToggle(
                    question = "¿Requiere expertise único?",
                    description = "Solo tú puedes hacerla con tu criterio o relaciones",
                    checked = expertise,
                    color = TealAccent,
                    onToggle = { expertise = it }
                )
            }

            // Auto classification preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(quadrantColor.copy(alpha = 0.1f))
                    .border(1.dp, quadrantColor.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AutoAwesome, null, tint = quadrantColor, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            "Clasificación automática",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMuted
                        )
                        Text(
                            quadrantLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = quadrantColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Save button
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onAdd(name.trim(), hours, repetitive, predictable, expertise)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.Check, null)
                Spacer(Modifier.width(8.dp))
                Text("Agregar tarea", fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun QuestionToggle(
    question: String,
    description: String,
    checked: Boolean,
    color: androidx.compose.ui.graphics.Color,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onToggle(!checked) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(question, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = androidx.compose.ui.graphics.Color.White,
                checkedTrackColor = color,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = NavyLight
            )
        )
    }
}
