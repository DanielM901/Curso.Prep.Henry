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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sistema8semanas.tracker.data.database.entities.DailyWorkflowEntity
import com.sistema8semanas.tracker.ui.components.*
import com.sistema8semanas.tracker.ui.theme.*
import com.sistema8semanas.tracker.viewmodel.AppViewModel

@Composable
fun DailyWorkflowScreen(vm: AppViewModel) {
    val todayWorkflow by vm.todayWorkflow.collectAsStateWithLifecycle()

    var p1 by remember { mutableStateOf(todayWorkflow?.priority1 ?: "") }
    var p2 by remember { mutableStateOf(todayWorkflow?.priority2 ?: "") }
    var p3 by remember { mutableStateOf(todayWorkflow?.priority3 ?: "") }
    var learningText by remember { mutableStateOf(todayWorkflow?.learningOfDay ?: "") }
    var energyLevel by remember { mutableIntStateOf(todayWorkflow?.energyLevel ?: 7) }
    var editingPriorities by remember { mutableStateOf(false) }
    var editingEvening by remember { mutableStateOf(false) }

    LaunchedEffect(todayWorkflow) {
        todayWorkflow?.let {
            if (p1.isEmpty()) p1 = it.priority1
            if (p2.isEmpty()) p2 = it.priority2
            if (p3.isEmpty()) p3 = it.priority3
            if (learningText.isEmpty()) learningText = it.learningOfDay
            if (it.energyLevel > 0) energyLevel = it.energyLevel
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
                Text("Ritual Diario", style = MaterialTheme.typography.displayMedium,
                    color = TextPrimary, fontWeight = FontWeight.Bold)
                Text("Workflow de 3 momentos · Semana 3+",
                    style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // ── INICIO DEL DÍA ───────────────────────────────────────────────
            WorkflowSection(
                title = "Inicio del Día",
                subtitle = "5–10 min · Antes de revisar el correo",
                icon = Icons.Filled.WbSunny,
                color = GoldAccent,
                done = todayWorkflow?.morningDone ?: false
            ) {
                if (!editingPriorities && todayWorkflow?.morningDone == true) {
                    Column {
                        Text("Mis 3 prioridades de hoy:", style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary)
                        Spacer(Modifier.height(8.dp))
                        listOf(
                            todayWorkflow?.priority1 ?: "",
                            todayWorkflow?.priority2 ?: "",
                            todayWorkflow?.priority3 ?: ""
                        ).forEachIndexed { i, priority ->
                            if (priority.isNotBlank()) {
                                val done = when (i) {
                                    0 -> todayWorkflow?.priority1Done ?: false
                                    1 -> todayWorkflow?.priority2Done ?: false
                                    else -> todayWorkflow?.priority3Done ?: false
                                }
                                CheckableTask(
                                    text = priority,
                                    checked = done,
                                    onChecked = { vm.togglePriorityDone(i, it) }
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        TextButton(onClick = { editingPriorities = true }) {
                            Icon(Icons.Filled.Edit, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Editar prioridades")
                        }
                    }
                } else {
                    Column {
                        Text("Define tus 3 prioridades del día (máx. 3, no más):",
                            style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        Spacer(Modifier.height(12.dp))
                        PriorityField(
                            number = 1,
                            value = p1,
                            onValueChange = { p1 = it },
                            color = GoldAccent
                        )
                        Spacer(Modifier.height(8.dp))
                        PriorityField(
                            number = 2,
                            value = p2,
                            onValueChange = { p2 = it },
                            color = GoldAccent.copy(alpha = 0.8f)
                        )
                        Spacer(Modifier.height(8.dp))
                        PriorityField(
                            number = 3,
                            value = p3,
                            onValueChange = { p3 = it },
                            color = GoldAccent.copy(alpha = 0.6f)
                        )
                        Spacer(Modifier.height(16.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(GoldAccent.copy(alpha = 0.08f))
                                .padding(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Filled.Lightbulb, null, tint = GoldAccent,
                                    modifier = Modifier.size(16.dp).padding(top = 2.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Regla: 80% ejecutado supera al 100% planeado. No pongas 8 horas en 6 horas disponibles.",
                                    style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = {
                                vm.setPriorities(p1.trim(), p2.trim(), p3.trim())
                                editingPriorities = false
                            },
                            enabled = p1.isNotBlank(),
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.CheckCircle, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Iniciar el día", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── DURANTE EL DÍA ───────────────────────────────────────────────
            WorkflowSection(
                title = "Durante el Día",
                subtitle = "Según necesidad · Sin revisar correo fuera del bloque",
                icon = Icons.Filled.WorkHistory,
                color = BluePrimary,
                done = todayWorkflow?.middayDone ?: false
            ) {
                DuringDayTips(
                    onCheckIn = { vm.updateWorkflowMidday(true) },
                    isDone = todayWorkflow?.middayDone ?: false
                )
            }

            Spacer(Modifier.height(16.dp))

            // ── CIERRE DEL DÍA ───────────────────────────────────────────────
            WorkflowSection(
                title = "Cierre del Día",
                subtitle = "10–15 min · Reflexión y preparación de mañana",
                icon = Icons.Filled.NightlightRound,
                color = BlueSecondary,
                done = todayWorkflow?.eveningDone ?: false
            ) {
                if (!editingEvening && todayWorkflow?.eveningDone == true) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, null, tint = GreenAccent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Cierre completado", style = MaterialTheme.typography.titleMedium,
                                color = GreenAccent, fontWeight = FontWeight.SemiBold)
                        }
                        if (todayWorkflow?.learningOfDay?.isNotBlank() == true) {
                            Spacer(Modifier.height(8.dp))
                            Text("Aprendizaje: ${todayWorkflow?.learningOfDay}",
                                style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Energía: ${todayWorkflow?.energyLevel}/10",
                            style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        TextButton(onClick = { editingEvening = true }) {
                            Icon(Icons.Filled.Edit, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Editar reflexión")
                        }
                    }
                } else {
                    Column {
                        Text("Reflexión del día", style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary)
                        Spacer(Modifier.height(8.dp))

                        // What completed
                        val p1Done = todayWorkflow?.priority1Done ?: false
                        val p2Done = todayWorkflow?.priority2Done ?: false
                        val p3Done = todayWorkflow?.priority3Done ?: false
                        val priorities = listOf(
                            (todayWorkflow?.priority1 ?: p1) to p1Done,
                            (todayWorkflow?.priority2 ?: p2) to p2Done,
                            (todayWorkflow?.priority3 ?: p3) to p3Done
                        ).filter { it.first.isNotBlank() }

                        if (priorities.isNotEmpty()) {
                            Text("Prioridades de hoy:", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            Spacer(Modifier.height(4.dp))
                            priorities.forEach { (task, done) ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        if (done) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                        null, tint = if (done) GreenAccent else TextMuted,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(task, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                Spacer(Modifier.height(2.dp))
                            }
                            Spacer(Modifier.height(12.dp))
                        }

                        OutlinedTextField(
                            value = learningText,
                            onValueChange = { learningText = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("¿Qué aprendiste o descubriste hoy?", color = TextMuted) },
                            minLines = 3,
                            maxLines = 5,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BlueSecondary,
                                unfocusedBorderColor = CardBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                cursorColor = BluePrimary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            label = { Text("Aprendizaje del día", color = TextSecondary) }
                        )
                        Spacer(Modifier.height(16.dp))
                        EnergySlider(value = energyLevel, onValueChange = { energyLevel = it })
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = {
                                vm.setEveningReview(learningText.trim(), energyLevel)
                                editingEvening = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = BlueSecondary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.NightlightRound, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Cerrar el día", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Tip card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(BluePrimary.copy(alpha = 0.06f))
                    .border(1.dp, BluePrimary.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Row {
                    Icon(Icons.Filled.Info, null, tint = BluePrimary,
                        modifier = Modifier.size(18.dp).padding(top = 2.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "En las primeras 2 semanas, pon una alarma para el inicio y cierre del día. Después de 14 días ya es automático.",
                        style = MaterialTheme.typography.bodySmall, color = TextMuted
                    )
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun WorkflowSection(
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    done: Boolean,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(NavyCard)
            .border(
                if (done) 1.5.dp else 1.dp,
                if (done) color.copy(alpha = 0.5f) else CardBorder,
                RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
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
                    null,
                    tint = color,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = DividerColor)
        content()
    }
}

@Composable
private fun PriorityField(number: Int, value: String, onValueChange: (String) -> Unit, color: Color) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Prioridad $number", color = TextSecondary) },
        placeholder = { Text("¿Qué es lo más importante hoy?", color = TextMuted) },
        leadingIcon = {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(color.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("$number", style = MaterialTheme.typography.labelLarge,
                    color = color, fontWeight = FontWeight.Bold)
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = color,
            unfocusedBorderColor = CardBorder,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = color
        ),
        shape = RoundedCornerShape(10.dp),
        maxLines = 2
    )
}

@Composable
private fun DuringDayTips(isDone: Boolean, onCheckIn: () -> Unit) {
    Column {
        val tips = listOf(
            "Usa prompts antes de cualquier tarea automatizable",
            "NO revises correo fuera de tu bloque fijo",
            "Itera los resultados de IA cuando sea necesario",
            "Documenta 1 cosa nueva que descubras"
        )
        tips.forEach { tip ->
            Row(
                modifier = Modifier.padding(vertical = 4.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(BluePrimary, androidx.compose.foundation.shape.CircleShape)
                        .padding(top = 7.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(tip, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }
        if (!isDone) {
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onCheckIn,
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, BluePrimary),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = BluePrimary)
            ) {
                Icon(Icons.Filled.CheckCircle, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Check-in de mitad de día", fontWeight = FontWeight.SemiBold)
            }
        } else {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.CheckCircle, null, tint = GreenAccent, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Check-in realizado", style = MaterialTheme.typography.bodySmall, color = GreenAccent)
            }
        }
    }
}
