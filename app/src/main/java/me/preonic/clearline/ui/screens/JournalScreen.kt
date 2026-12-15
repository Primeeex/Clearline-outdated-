package me.preonic.clearline.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import me.preonic.clearline.domain.calculator.QuitStatsCalculator
import me.preonic.clearline.domain.model.CravingOutcome
import me.preonic.clearline.ui.theme.ClarityTeal
import me.preonic.clearline.ui.theme.SageEmerald
import me.preonic.clearline.ui.theme.WarmCoral
import me.preonic.clearline.ui.viewmodel.ClearlineUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

private val defaultTriggers = listOf(
    "Stress", "Coffee", "Alcohol", "After Meal", "Social",
    "Boredom", "Driving", "Waking Up", "Work"
)

private val copingTools = listOf("Urge Surfing", "4-7-8 Breathing", "Cold Water", "Walk", "Mini-Game", "Texted Buddy")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JournalScreen(
    uiState: ClearlineUiState,
    onLogCraving: (Int, List<String>, Int, String, String, CravingOutcome) -> Unit,
    onDeleteCraving: (Long) -> Unit,
    onLogSingleSlip: (Int, String, String) -> Unit,
    onFullReset: (String, String) -> Unit,
    onAddCustomTrigger: (String) -> Unit
) {
    var rangeDays by remember { mutableIntStateOf(7) }
    var showLogDialog by remember { mutableStateOf(false) }
    var showSlipDialog by remember { mutableStateOf(false) }
    val dateFmt = remember { SimpleDateFormat("MMM d • HH:mm", Locale.getDefault()) }

    val filteredCravings = remember(uiState.cravings, rangeDays, uiState.nowMillis) {
        if (rangeDays == 0) uiState.cravings
        else {
            val cutoff = uiState.nowMillis - rangeDays * 86_400_000L
            uiState.cravings.filter { it.timestampMillis >= cutoff }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { showLogDialog = true }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Text("  Log Craving")
                }
                OutlinedButton(onClick = { showSlipDialog = true }, modifier = Modifier.weight(1f)) {
                    Text("Log a Slip")
                }
            }
        }

        // Analytics Range & Summary
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(7 to "7 Days", 30 to "30 Days", 0 to "All Time").forEach { (days, label) ->
                    FilterChip(selected = rangeDays == days, onClick = { rangeDays = days }, label = { Text(label) })
                }
            }
        }

        item {
            val resPct = (QuitStatsCalculator.computeResistanceRate(filteredCravings) * 100f).toInt()
            val avgMood = if (filteredCravings.isEmpty()) 0.0 else filteredCravings.map { it.mood }.average()
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Craving Frequency & Intensity", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Logged: ${filteredCravings.size}  •  Resisted: $resPct%  •  Avg Mood: ${"%.1f".format(Locale.US, avgMood)}/5",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    // Custom Compose Canvas Bar Chart
                    Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                        val bars = filteredCravings.take(14).reversed()
                        if (bars.isEmpty()) return@Canvas
                        val barW = (size.width / max(1, bars.size)) * 0.65f
                        val gap = (size.width / max(1, bars.size)) * 0.35f
                        bars.forEachIndexed { idx, rec ->
                            val frac = (rec.intensity / 10f).coerceIn(0.1f, 1f)
                            val h = size.height * frac
                            val x = idx * (barW + gap)
                            drawRoundRect(
                                color = if (rec.outcome == CravingOutcome.RESISTED) ClarityTeal else WarmCoral,
                                topLeft = Offset(x, size.height - h),
                                size = Size(barW, h),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                        }
                    }
                }
            }
        }

        // 24-Hour Craving Risk Heatmap
        item {
            val buckets = uiState.hourlyRiskBuckets
            val peak = max(1, buckets.maxOrNull() ?: 1)
            val peakHour = QuitStatsCalculator.computePeakRiskHour(uiState.cravings)
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("24-Hour Craving Risk Heatmap", style = MaterialTheme.typography.titleMedium)
                    Text(
                        peakHour?.let { "Peak craving hour: %02d:00–%02d:59".format(Locale.US, it, it) }
                            ?: "Log cravings to reveal your highest-risk hours.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Canvas(modifier = Modifier.fillMaxWidth().height(64.dp)) {
                        val cols = 12
                        val rows = 2
                        val cellW = size.width / cols
                        val cellH = size.height / rows
                        for (h in 0 until 24) {
                            val r = h / 12
                            val c = h % 12
                            val intensity = buckets[h].toFloat() / peak.toFloat()
                            val color = if (buckets[h] == 0) ClarityTeal.copy(alpha = 0.08f)
                            else WarmCoral.copy(alpha = (0.25f + 0.75f * intensity).coerceIn(0f, 1f))
                            drawRoundRect(
                                color = color,
                                topLeft = Offset(c * cellW + 3f, r * cellH + 3f),
                                size = Size(cellW - 6f, cellH - 6f),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                        }
                    }
                    Text("Row 1: 00:00–11:00  •  Row 2: 12:00–23:00", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Top Triggers Breakdown
        if (uiState.topTriggers.isNotEmpty()) {
            item {
                val maxTrig = max(1, uiState.topTriggers.first().second)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Top Triggers & Counter-Strategies", style = MaterialTheme.typography.titleMedium)
                        uiState.topTriggers.take(5).forEach { (trigger, count) ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text(trigger, fontWeight = FontWeight.SemiBold)
                                    Text("$count", style = MaterialTheme.typography.labelMedium)
                                }
                                LinearProgressIndicator(
                                    progress = { count.toFloat() / maxTrig.toFloat() },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    QuitStatsCalculator.triggerCounterStrategy(trigger),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent Craving Entries
        item { Text("Recent Entries", style = MaterialTheme.typography.titleMedium) }
        if (filteredCravings.isEmpty()) {
            item {
                Text(
                    "No cravings logged in this window. Tap 'Log Craving' whenever an urge passes to build your personal trigger map.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(filteredCravings, key = { it.id }) { entry ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "${if (entry.outcome == CravingOutcome.RESISTED) "Resisted" else "Slipped"}  •  Intensity ${entry.intensity}/10  •  ${dateFmt.format(Date(entry.timestampMillis))}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (entry.outcome == CravingOutcome.RESISTED) SageEmerald else WarmCoral,
                                fontWeight = FontWeight.Bold
                            )
                            Text(entry.triggers.joinToString(" • "), style = MaterialTheme.typography.titleMedium)
                            if (entry.note.isNotBlank()) {
                                Text(entry.note, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        IconButton(onClick = { onDeleteCraving(entry.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete craving entry")
                        }
                    }
                }
            }
        }

        // Archived Quit Attempts History
        if (uiState.quitAttempts.isNotEmpty()) {
            item { Text("Previous Quit Attempts (Archived)", style = MaterialTheme.typography.titleMedium) }
            items(uiState.quitAttempts, key = { it.id }) { attempt ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "${attempt.durationSeconds / 86_400L}d ${(attempt.durationSeconds % 86_400L) / 3600L}h smoke-free",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "Saved ${uiState.preferences.profile.currencySymbol}${"%.2f".format(Locale.US, attempt.moneySaved)}  •  ${attempt.unitsAvoided.toInt()} avoided",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (attempt.note.isNotBlank()) {
                            Text(attempt.note, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(72.dp)) }
    }

    if (showLogDialog) {
        var intensity by remember { mutableIntStateOf(6) }
        var mood by remember { mutableIntStateOf(3) }
        var selectedTriggers by remember { mutableStateOf(setOf("Stress")) }
        var customTrig by remember { mutableStateOf("") }
        var coping by remember { mutableStateOf(copingTools.first()) }
        var note by remember { mutableStateOf("") }
        var outcome by remember { mutableStateOf(CravingOutcome.RESISTED) }
        val allTriggers = defaultTriggers + uiState.customTriggers.map { it.label }

        AlertDialog(
            onDismissRequest = { showLogDialog = false },
            title = { Text("Log Craving") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Intensity: $intensity / 10")
                    Slider(value = intensity.toFloat(), onValueChange = { intensity = it.toInt() }, valueRange = 1f..10f, steps = 8)
                    Text("Mood: $mood / 5")
                    Slider(value = mood.toFloat(), onValueChange = { mood = it.toInt() }, valueRange = 1f..5f, steps = 3)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        allTriggers.take(10).forEach { trig ->
                            val sel = trig in selectedTriggers
                            FilterChip(
                                selected = sel,
                                onClick = { selectedTriggers = if (sel) selectedTriggers - trig else selectedTriggers + trig },
                                label = { Text(trig) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = customTrig,
                            onValueChange = { customTrig = it },
                            label = { Text("Add custom trigger") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        TextButton(onClick = {
                            if (customTrig.isNotBlank()) {
                                onAddCustomTrigger(customTrig.trim())
                                selectedTriggers = selectedTriggers + customTrig.trim()
                                customTrig = ""
                            }
                        }) { Text("Add") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = outcome == CravingOutcome.RESISTED, onClick = { outcome = CravingOutcome.RESISTED }, label = { Text("Resisted") })
                        FilterChip(selected = outcome == CravingOutcome.SLIPPED, onClick = { outcome = CravingOutcome.SLIPPED }, label = { Text("Slipped") })
                    }
                    OutlinedTextField(value = coping, onValueChange = { coping = it }, label = { Text("Coping tool used") }, singleLine = true)
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Reflection note (optional)") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    onLogCraving(intensity, selectedTriggers.toList(), mood, coping, note.trim(), outcome)
                    showLogDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showLogDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showSlipDialog) {
        var trigger by remember { mutableStateOf("Stress") }
        var reflection by remember { mutableStateOf("") }
        var units by remember { mutableIntStateOf(1) }

        AlertDialog(
            onDismissRequest = { showSlipDialog = false },
            title = { Text("Compassionate Slip Check-In") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "One slip does not erase everything you have learned or saved. Choose whether to log a Single Slip (keeps lifetime timer) or Full Reset (archives this attempt safely to Quit History).",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(value = trigger, onValueChange = { trigger = it }, label = { Text("Primary trigger") }, singleLine = true)
                    OutlinedTextField(value = reflection, onValueChange = { reflection = it }, label = { Text("What can help next time?") })
                    Text("Units consumed: $units")
                    Slider(value = units.toFloat(), onValueChange = { units = it.toInt().coerceAtLeast(1) }, valueRange = 1f..20f)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onLogSingleSlip(units, trigger.trim(), reflection.trim())
                    showSlipDialog = false
                }) { Text("Single Slip (Keep Progress)") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        onFullReset(trigger.trim(), reflection.trim())
                        showSlipDialog = false
                    }) { Text("Archive & Full Reset", color = WarmCoral) }
                    TextButton(onClick = { showSlipDialog = false }) { Text("Cancel") }
                }
            }
        )
    }
}
