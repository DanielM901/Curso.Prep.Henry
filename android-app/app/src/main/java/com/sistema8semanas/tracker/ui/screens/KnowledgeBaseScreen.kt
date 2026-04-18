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
import com.sistema8semanas.tracker.data.database.entities.KnowledgeNoteEntity
import com.sistema8semanas.tracker.ui.components.*
import com.sistema8semanas.tracker.ui.theme.*
import com.sistema8semanas.tracker.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.*

private const val CAT_MIS_PROMPTS = "MIS_PROMPTS"
private const val CAT_MIS_PROCESOS = "MIS_PROCESOS"
private const val CAT_LO_QUE_FUNCIONA = "LO_QUE_FUNCIONA"
private const val CAT_RECURSOS = "RECURSOS"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KnowledgeBaseScreen(vm: AppViewModel) {
    val notes by vm.allNotes.collectAsStateWithLifecycle()
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var showOnlyFavorites by remember { mutableStateOf(false) }
    var showAddScreen by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<KnowledgeNoteEntity?>(null) }

    val filteredNotes = notes.filter { note ->
        (selectedCategory == null || note.category == selectedCategory) &&
        (!showOnlyFavorites || note.isFavorite)
    }

    if (showAddScreen || editingNote != null) {
        NoteEditorScreen(
            existing = editingNote,
            onBack = { showAddScreen = false; editingNote = null },
            onSave = { title, content, category ->
                if (editingNote != null) {
                    vm.saveNote(editingNote!!.copy(title = title, content = content, category = category))
                } else {
                    vm.saveNote(KnowledgeNoteEntity(title = title, content = content, category = category))
                }
                showAddScreen = false
                editingNote = null
            }
        )
        return
    }

    val categories = listOf(
        null to "Todos",
        CAT_MIS_PROMPTS to "Mis Prompts",
        CAT_MIS_PROCESOS to "Mis Procesos",
        CAT_LO_QUE_FUNCIONA to "Lo que Funciona",
        CAT_RECURSOS to "Recursos"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDark)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(NavyMedium, NavyDark)))
                .padding(top = 48.dp, start = 20.dp, end = 20.dp, bottom = 16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            "Base de Conocimiento",
                            style = MaterialTheme.typography.displayMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "${notes.size} notas · ${notes.count { it.isFavorite }} favoritas",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    IconButton(
                        onClick = { showOnlyFavorites = !showOnlyFavorites },
                        modifier = Modifier
                            .background(
                                if (showOnlyFavorites) GoldAccent.copy(alpha = 0.15f) else NavyCard,
                                RoundedCornerShape(10.dp)
                            )
                    ) {
                        Icon(
                            if (showOnlyFavorites) Icons.Filled.Star else Icons.Filled.StarBorder,
                            null,
                            tint = if (showOnlyFavorites) GoldAccent else TextMuted
                        )
                    }
                }
            }
        }

        // Category tabs
        ScrollableTabRow(
            selectedTabIndex = categories.indexOfFirst { it.first == selectedCategory }.coerceAtLeast(0),
            containerColor = NavyDark,
            contentColor = BluePrimary,
            edgePadding = 16.dp,
            divider = { HorizontalDivider(color = DividerColor, thickness = 1.dp) }
        ) {
            categories.forEachIndexed { index, (catKey, catLabel) ->
                val selected = selectedCategory == catKey
                Tab(
                    selected = selected,
                    onClick = { selectedCategory = catKey },
                    text = {
                        Text(
                            catLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Add button
            item {
                Button(
                    onClick = { showAddScreen = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.Add, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Nueva nota", fontWeight = FontWeight.SemiBold)
                }
            }

            if (filteredNotes.isEmpty()) {
                item { EmptyNotesState(selectedCategory) }
            }

            items(filteredNotes) { note ->
                NoteCard(
                    note = note,
                    onEdit = { editingNote = note },
                    onDelete = { vm.deleteNote(note) },
                    onFavorite = { vm.toggleNoteFavorite(note) }
                )
            }

            // Onboarding tips when no notes
            if (notes.isEmpty()) {
                item {
                    Spacer(Modifier.height(8.dp))
                    KnowledgeOnboardingCard()
                }
            }

            item { Spacer(Modifier.height(32.dp)) }
        }
    }
}

@Composable
private fun EmptyNotesState(category: String?) {
    val label = when (category) {
        CAT_MIS_PROMPTS -> "Mis Prompts"
        CAT_MIS_PROCESOS -> "Mis Procesos"
        CAT_LO_QUE_FUNCIONA -> "Lo que Funciona"
        CAT_RECURSOS -> "Recursos"
        else -> null
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Filled.LibraryBooks,
            null,
            tint = BluePrimary.copy(alpha = 0.4f),
            modifier = Modifier.size(52.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            if (label != null) "Sin notas en $label" else "Sin notas todavía",
            style = MaterialTheme.typography.titleMedium,
            color = TextSecondary
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Crea tu primera nota para capturar\nlo que aprendes del sistema",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
    }
}

@Composable
private fun NoteCard(
    note: KnowledgeNoteEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onFavorite: () -> Unit
) {
    val catColor = noteCategoryColor(note.category)
    val sdf = SimpleDateFormat("d MMM", Locale("es"))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(NavyCard)
            .border(1.dp, if (note.isFavorite) catColor.copy(alpha = 0.4f) else CardBorder, RoundedCornerShape(14.dp))
            .clickable { onEdit() }
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(catColor.copy(alpha = 0.08f))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(noteCategoryIcon(note.category), null, tint = catColor, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text(noteCategoryLabel(note.category), style = MaterialTheme.typography.labelSmall, color = catColor, fontWeight = FontWeight.Bold)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(sdf.format(Date(note.createdAt)), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Spacer(Modifier.width(8.dp))
                IconButton(onClick = onFavorite, modifier = Modifier.size(24.dp)) {
                    Icon(
                        if (note.isFavorite) Icons.Filled.Star else Icons.Filled.StarBorder,
                        null,
                        tint = if (note.isFavorite) GoldAccent else TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Filled.DeleteOutline, null, tint = TextMuted, modifier = Modifier.size(16.dp))
                }
            }
        }

        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                note.title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold
            )
            if (note.content.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    note.content.take(120) + if (note.content.length > 120) "..." else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun KnowledgeOnboardingCard() {
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Lightbulb, null, tint = GoldAccent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("¿Qué guardar aquí?", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(10.dp))
        listOf(
            Triple("Mis Prompts", "Versiones personalizadas de los prompts que ya probaste y funcionan", BluePrimary),
            Triple("Mis Procesos", "SOPs y checklists de tareas que ya automatizaste", TealAccent),
            Triple("Lo que Funciona", "Aprendizajes y hábitos que están dando resultado en tu sistema", GreenAccent),
            Triple("Recursos", "Links, herramientas, plantillas y referencias útiles", GoldAccent)
        ).forEach { (cat, desc, color) ->
            Row(modifier = Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(color, androidx.compose.foundation.shape.CircleShape)
                        .padding(top = 4.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(cat, style = MaterialTheme.typography.labelMedium, color = color, fontWeight = FontWeight.SemiBold)
                    Text(desc, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NoteEditorScreen(
    existing: KnowledgeNoteEntity?,
    onBack: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var content by remember { mutableStateOf(existing?.content ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: CAT_MIS_PROMPTS) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDark)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(NavyMedium, NavyDark)))
                .padding(top = 48.dp, start = 20.dp, end = 20.dp, bottom = 16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Filled.ArrowBack, null, tint = TextPrimary)
                        }
                        Text(
                            if (existing != null) "Editar nota" else "Nueva nota",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    TextButton(
                        onClick = {
                            if (title.isNotBlank()) onSave(title.trim(), content.trim(), category)
                        },
                        enabled = title.isNotBlank()
                    ) {
                        Text("Guardar", color = BluePrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Category selector
            Text("Categoría", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    CAT_MIS_PROMPTS to "Prompts",
                    CAT_MIS_PROCESOS to "Procesos"
                ).forEach { (cat, label) ->
                    val selected = category == cat
                    val color = noteCategoryColor(cat)
                    FilterChip(
                        selected = selected,
                        onClick = { category = cat },
                        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = color.copy(alpha = 0.2f),
                            selectedLabelColor = color,
                            containerColor = NavyCard,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = CardBorder,
                            selectedBorderColor = color
                        )
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    CAT_LO_QUE_FUNCIONA to "Funciona",
                    CAT_RECURSOS to "Recursos"
                ).forEach { (cat, label) ->
                    val selected = category == cat
                    val color = noteCategoryColor(cat)
                    FilterChip(
                        selected = selected,
                        onClick = { category = cat },
                        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = color.copy(alpha = 0.2f),
                            selectedLabelColor = color,
                            containerColor = NavyCard,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = CardBorder,
                            selectedBorderColor = color
                        )
                    )
                }
            }

            // Title field
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Título", color = TextMuted) },
                placeholder = { Text("Título de la nota", color = TextMuted) },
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

            // Content field
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp),
                label = { Text("Contenido", color = TextMuted) },
                placeholder = { Text("Escribe aquí tus notas, prompts, procesos...", color = TextMuted) },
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
                shape = RoundedCornerShape(12.dp)
            )

            Button(
                onClick = {
                    if (title.isNotBlank()) onSave(title.trim(), content.trim(), category)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.Save, null)
                Spacer(Modifier.width(8.dp))
                Text("Guardar nota", fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

fun noteCategoryColor(category: String) = when (category) {
    CAT_MIS_PROMPTS -> BluePrimary
    CAT_MIS_PROCESOS -> TealAccent
    CAT_LO_QUE_FUNCIONA -> GreenAccent
    CAT_RECURSOS -> GoldAccent
    else -> TextMuted
}

fun noteCategoryLabel(category: String) = when (category) {
    CAT_MIS_PROMPTS -> "Mis Prompts"
    CAT_MIS_PROCESOS -> "Mis Procesos"
    CAT_LO_QUE_FUNCIONA -> "Lo que Funciona"
    CAT_RECURSOS -> "Recursos"
    else -> category
}

fun noteCategoryIcon(category: String) = when (category) {
    CAT_MIS_PROMPTS -> Icons.Filled.AutoAwesome
    CAT_MIS_PROCESOS -> Icons.Filled.AccountTree
    CAT_LO_QUE_FUNCIONA -> Icons.Filled.EmojiEvents
    CAT_RECURSOS -> Icons.Filled.Link
    else -> Icons.Filled.Note
}
