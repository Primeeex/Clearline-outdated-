package me.preonic.clearline.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import me.preonic.clearline.domain.calculator.QuitStatsCalculator
import me.preonic.clearline.domain.model.QuitMode
import me.preonic.clearline.ui.theme.SageEmerald
import me.preonic.clearline.ui.viewmodel.ClearlineUiState
import java.util.Locale

@Composable
fun HomeScreen(
    uiState: ClearlineUiState,
    onCommitPledge: () -> Unit,
    onSaveEveningReflection: (String) -> Unit,
    onLogTaperSmoke: (String) -> Unit,
    onOpenHealth: () -> Unit,
    onOpenSos: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val profile = uiState.preferences.profile
    val stats = uiState.stats
    val dur = stats.duration
    var showFormulaDialog by remember { mutableStateOf(false) }
    var reflectionInput by remember(uiState.todayPledge?.eveningReflection) {
        mutableStateOf(uiState.todayPledge?.eveningReflection ?: "")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Real-Time Ticking Smoke-Free Clock
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (dur.isFuture) "Pre-Quit Preparation Countdown" else "Time Smoke-Free",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = buildString {
                            if (dur.years > 0) append("${dur.years}y ")
                            if (dur.months > 0 || dur.years > 0) append("${dur.months}m ")
                            append("${dur.days}d  ")
                            append("%02d:%02d:%02d".format(Locale.US, dur.hours, dur.minutes, dur.seconds))
                        },
                        style = MaterialTheme.typography.displaySmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = profile.personalLetter,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // Core Metric Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricTile(
                        label = "Money Saved",
                        value = "${profile.currencySymbol}${"%.2f".format(Locale.US, stats.moneySaved)}",
                        sub = "${profile.currencySymbol}${"%.2f".format(Locale.US, stats.dailySavingsRate)}/day",
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        label = "${profile.productType.unitPlural.replaceFirstChar { it.uppercase() }} Avoided",
                        value = "${stats.unitsAvoided.toInt()}",
                        sub = "Baseline ${profile.unitsPerDay.toInt()}/day",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Card(modifier = Modifier.weight(1f)) {
                        Column(Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Life Regained", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                IconButton(onClick = { showFormulaDialog = true }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.Info, contentDescription = "Life regained calculation formula", modifier = Modifier.size(16.dp))
                                }
                            }
                            Text(
                                QuitStatsCalculator.formatDurationCompact(stats.lifeRegainedMinutes),
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Monospace)
                            )
                            Text("11 min / unit est.", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    MetricTile(
                        label = "Time Reclaimed",
                        value = QuitStatsCalculator.formatDurationCompact(stats.timeReclaimedMinutes),
                        sub = "Not spent smoking",
                        modifier = Modifier.weight(1f)
                    )
                }
                MetricTile(
                    label = "Nicotine & Tar Avoided",
                    value = "${"%.1f".format(Locale.US, stats.nicotineAvoidedMg)} mg nicotine  •  ${"%.2f".format(Locale.US, stats.tarAvoidedGrams)} g tar",
                    sub = "Estimated cumulative chemical load avoided",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Next Health Milestone Ring Card
        item {
            val next = uiState.nextMilestone
            val trackColor = MaterialTheme.colorScheme.surfaceVariant
            val ringColor = MaterialTheme.colorScheme.primary
            Card(onClick = onOpenHealth, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(68.dp)) {
                        Canvas(modifier = Modifier.size(68.dp)) {
                            val stroke = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                            drawArc(color = trackColor, startAngle = 0f, sweepAngle = 360f, useCenter = false, style = stroke)
                            drawArc(color = ringColor, startAngle = -90f, sweepAngle = 360f * next.progress, useCenter = false, style = stroke)
                        }
                        Text("${(next.progress * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Next Health Milestone • ${next.milestone.timeframeLabel}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text(next.milestone.title, style = MaterialTheme.typography.titleMedium)
                        Text(next.milestone.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Daily Pledge Card
        item {
            val committed = uiState.todayPledge?.morningCommittedAtMillis != null
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Daily Pledge", style = MaterialTheme.typography.titleMedium)
                        Text("Streak: ${uiState.pledgeStreak}d", style = MaterialTheme.typography.labelMedium, color = SageEmerald, fontWeight = FontWeight.Bold)
                    }
                    if (!committed) {
                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onCommitPledge()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("I commit to staying smoke-free today")
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Pledge committed", tint = SageEmerald)
                            Text("Committed for today — strong work.", style = MaterialTheme.typography.bodyMedium)
                        }
                        OutlinedTextField(
                            value = reflectionInput,
                            onValueChange = { reflectionInput = it },
                            label = { Text("Evening reflection (what worked today?)") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )
                        OutlinedButton(
                            onClick = { onSaveEveningReflection(reflectionInput.trim()) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Save Evening Reflection")
                        }
                    }
                }
            }
        }

        // Gradual Taper Mode Card
        if (profile.quitMode == QuitMode.GRADUAL_TAPER) {
            item {
                val remaining = (stats.taperAllowanceToday - stats.taperSmokedToday).coerceAtLeast(0)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Gradual Taper Pacing", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Remaining today: $remaining of ${stats.taperAllowanceToday} allowed (${profile.taperCurve.displayName})",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            if (stats.taperCooldownMinutes > 0) "Suggested cooldown before next session: ${stats.taperCooldownMinutes} min"
                            else "Cooldown complete — or ride the urge to stay ahead of plan.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(onClick = { onLogTaperSmoke("Planned taper session") }, modifier = Modifier.weight(1f)) {
                                Text("+ Log Smoke")
                            }
                            Button(onClick = onOpenSos, modifier = Modifier.weight(1f)) {
                                Text("Delay with SOS")
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(72.dp)) }
    }

    if (showFormulaDialog) {
        AlertDialog(
            onDismissRequest = { showFormulaDialog = false },
            title = { Text("Life Regained Calculation") },
            text = {
                Text(
                    "Clearline uses the widely cited BMJ epidemiological estimate of approximately 11 minutes of life expectancy lost per cigarette smoked. " +
                        "Life Regained = Units Avoided × 11 minutes. This is an educational population-level estimate, not individual medical advice."
                )
            },
            confirmButton = {
                TextButton(onClick = { showFormulaDialog = false }) { Text("Got it") }
            }
        )
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Monospace))
            Text(sub, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
