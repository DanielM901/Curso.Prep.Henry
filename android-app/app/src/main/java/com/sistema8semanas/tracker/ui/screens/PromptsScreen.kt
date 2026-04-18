package com.sistema8semanas.tracker.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sistema8semanas.tracker.model.*
import com.sistema8semanas.tracker.ui.components.*
import com.sistema8semanas.tracker.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PromptsScreen() {
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedPrompt by remember { mutableStateOf<Prompt?>(null) }

    val categories = listOf(
        null to "Todos",
        PromptCategories.AUDITORIA to "Auditoría",
        PromptCategories.CORREO to "Correo",
        PromptCategories.REUNIONES to "Reuniones",
        PromptCategories.ANALISIS to "Análisis",
        PromptCategories.PLANIFICACION to "Planificación",
        PromptCategories.CREATIVIDAD to "Creatividad",
        PromptCategories.APRENDIZAJE to "Aprendizaje"
    )

    val filteredPrompts = ALL_PROMPTS.filter { prompt ->
        (selectedCategory == null || prompt.category == selectedCategory) &&
        (searchQuery.isEmpty() || prompt.title.contains(searchQuery, ignoreCase = true) ||
                prompt.template.contains(searchQuery, ignoreCase = true))
    }

    if (selectedPrompt != null) {
        PromptDetailSheet(
            prompt = selectedPrompt!!,
            onBack = { selectedPrompt = null }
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
                .padding(top = 48.dp, start = 20.dp, end = 20.dp, bottom = 16.dp)
        ) {
            Column {
                Text("Biblioteca de Prompts", style = MaterialTheme.typography.displayMedium,
                    color = TextPrimary, fontWeight = FontWeight.Bold)
                Text("${ALL_PROMPTS.size} prompts listos para usar",
                    style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }

        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            placeholder = { Text("Buscar prompts...", color = TextMuted) },
            leadingIcon = { Icon(Icons.Filled.Search, null, tint = TextMuted) },
            trailingIcon = if (searchQuery.isNotEmpty()) {
                { IconButton(onClick = { searchQuery = "" }) {
                    Icon(Icons.Filled.Clear, null, tint = TextMuted) } }
            } else null,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BluePrimary,
                unfocusedBorderColor = CardBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                cursorColor = BluePrimary,
                focusedContainerColor = NavyCard,
                unfocusedContainerColor = NavyCard
            ),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        // Category filter chips
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { (catKey, catLabel) ->
                val selected = selectedCategory == catKey
                FilterChip(
                    selected = selected,
                    onClick = { selectedCategory = catKey },
                    label = { Text(catLabel, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BluePrimary,
                        selectedLabelColor = androidx.compose.ui.graphics.Color.White,
                        containerColor = NavyCard,
                        labelColor = TextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = CardBorder,
                        selectedBorderColor = BluePrimary
                    )
                )
            }
        }

        // Prompts list
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredPrompts) { prompt ->
                PromptCard(
                    prompt = prompt,
                    onClick = { selectedPrompt = prompt }
                )
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun PromptCard(prompt: Prompt, onClick: () -> Unit) {
    val context = LocalContext.current
    val catColor = categoryColor(prompt.category)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(NavyCard)
            .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(catColor.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(categoryIcon(prompt.category), null, tint = catColor, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(prompt.title, style = MaterialTheme.typography.titleMedium,
                color = TextPrimary, fontWeight = FontWeight.SemiBold)
            Text(prompt.category, style = MaterialTheme.typography.bodySmall, color = catColor)
        }
        Spacer(Modifier.width(8.dp))
        IconButton(
            onClick = {
                copyToClipboard(context, prompt.template)
                Toast.makeText(context, "Prompt copiado", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.size(36.dp)
        ) {
            Icon(Icons.Filled.ContentCopy, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
        }
        Icon(Icons.Filled.ChevronRight, null, tint = TextMuted, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun PromptDetailSheet(prompt: Prompt, onBack: () -> Unit) {
    val context = LocalContext.current
    val catColor = categoryColor(prompt.category)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDark)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(catColor.copy(alpha = 0.2f), NavyDark)))
                .padding(top = 48.dp, start = 20.dp, end = 20.dp, bottom = 20.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, null, tint = TextPrimary)
                    }
                    InfoChip(prompt.category, catColor)
                }
                Spacer(Modifier.height(8.dp))
                Text(prompt.title, style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary, fontWeight = FontWeight.Bold)
                Text("Semana ${prompt.weekIntroduced}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // Prompt template
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NavyCard)
                    .border(1.dp, catColor.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(catColor.copy(alpha = 0.1f))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Code, null, tint = catColor, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("PROMPT", style = MaterialTheme.typography.labelMedium,
                                color = catColor, fontWeight = FontWeight.Bold)
                        }
                        IconButton(
                            onClick = {
                                copyToClipboard(context, prompt.template)
                                Toast.makeText(context, "Prompt copiado al portapapeles", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Filled.ContentCopy, null, tint = catColor, modifier = Modifier.size(18.dp))
                        }
                    }
                    Text(
                        text = prompt.template,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            fontSize = 13.sp,
                            lineHeight = 20.sp
                        ),
                        color = TextSecondary,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Instructions
            AppCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Info, null, tint = BluePrimary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Cómo usar este prompt", style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(10.dp))
                listOf(
                    "Copia el prompt con el botón de arriba",
                    "Pégalo en ChatGPT, Claude u otra IA",
                    "Reemplaza los campos entre [CORCHETES] con tu información específica",
                    "Revisa el resultado e itera si es necesario",
                    "Guarda la versión personalizada en tu biblioteca"
                ).forEachIndexed { index, tip ->
                    Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .background(BluePrimary.copy(alpha = 0.15f), RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${index + 1}", style = MaterialTheme.typography.bodySmall,
                                color = BluePrimary, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(tip, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Copy button
            Button(
                onClick = {
                    copyToClipboard(context, prompt.template)
                    Toast.makeText(context, "Prompt copiado", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = catColor),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.ContentCopy, null)
                Spacer(Modifier.width(8.dp))
                Text("Copiar Prompt", fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("prompt", text))
}

fun categoryColor(category: String) = when (category) {
    PromptCategories.AUDITORIA -> BluePrimary
    PromptCategories.CORREO -> TealAccent
    PromptCategories.REUNIONES -> GoldAccent
    PromptCategories.ANALISIS -> RedAccent
    PromptCategories.PLANIFICACION -> GreenAccent
    PromptCategories.CREATIVIDAD -> BlueSecondary
    PromptCategories.APRENDIZAJE -> Week6Color
    else -> BluePrimary
}

fun categoryIcon(category: String) = when (category) {
    PromptCategories.AUDITORIA -> Icons.Filled.Analytics
    PromptCategories.CORREO -> Icons.Filled.Email
    PromptCategories.REUNIONES -> Icons.Filled.Groups
    PromptCategories.ANALISIS -> Icons.Filled.BarChart
    PromptCategories.PLANIFICACION -> Icons.Filled.CalendarToday
    PromptCategories.CREATIVIDAD -> Icons.Filled.Lightbulb
    PromptCategories.APRENDIZAJE -> Icons.Filled.School
    else -> Icons.Filled.AutoAwesome
}
