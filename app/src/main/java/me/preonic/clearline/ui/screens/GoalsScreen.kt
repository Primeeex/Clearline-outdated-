package me.preonic.clearline.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import me.preonic.clearline.domain.calculator.QuitStatsCalculator
import me.preonic.clearline.domain.model.AchievementCategory
import me.preonic.clearline.domain.model.RewardGoalRecord
import me.preonic.clearline.share.MilestoneCardRenderer
import me.preonic.clearline.ui.theme.SageEmerald
import me.preonic.clearline.ui.viewmodel.ClearlineUiState
import java.util.Locale

@Composable
fun GoalsScreen(
    uiState: ClearlineUiState,
    onAddReward: (String, Double, String) -> Unit,
    onToggleClaim: (RewardGoalRecord) -> Unit,
    onDeleteReward: (Long) -> Unit
) {
    val context = LocalContext.current
    var activeTab by remember { mutableIntStateOf(0) }
    var annualReturnPct by remember { mutableFloatStateOf(7.5f) }
    var showAddReward by remember { mutableStateOf(false) }
    var selectedBadgeCat by remember { mutableStateOf<AchievementCategory?>(null) }

    val profile = uiState.preferences.profile
    val stats = uiState.stats
    val cur = profile.currencySymbol

    Column(Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = activeTab) {
            Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Savings & Rewards") })
            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Achievements (${uiState.achievements.count { it.isUnlocked }}/${uiState.achievements.size})") })
        }

        if (activeTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Savings Projections", style = MaterialTheme.typography.titleMedium)
                            val daily = stats.dailySavingsRate
                            val rows = listOf(
                                "Daily" to daily,
                                "Weekly" to daily * 7,
                                "Monthly" to daily * 30.44,
                                "1 Year" to daily * 365.25,
                                "5 Years" to daily * 365.25 * 5,
                                "10 Years" to daily * 365.25 * 10
                            )
                            rows.forEach { (label, amt) ->
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("$cur${"%.2f".format(Locale.US, amt)}", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }

                item {
                    val fv5 = QuitStatsCalculator.computeCompoundInvestmentValue(stats.dailySavingsRate, annualReturnPct.toDouble(), 5)
                    val fv10 = QuitStatsCalculator.computeCompoundInvestmentValue(stats.dailySavingsRate, annualReturnPct.toDouble(), 10)
                    val fv20 = QuitStatsCalculator.computeCompoundInvestmentValue(stats.dailySavingsRate, annualReturnPct.toDouble(), 20)
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Compound Investment Simulator", style = MaterialTheme.typography.titleMedium)
                            Text("Assumed annual return: ${"%.1f".format(Locale.US, annualReturnPct)}%")
                            Slider(value = annualReturnPct, onValueChange = { annualReturnPct = it }, valueRange = 5f..10f)
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("5 Years"); Text("$cur${"%.0f".format(Locale.US, fv5)}", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                            }
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("10 Years"); Text("$cur${"%.0f".format(Locale.US, fv10)}", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                            }
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("20 Years"); Text("$cur${"%.0f".format(Locale.US, fv20)}", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = SageEmerald)
                            }
                        }
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column {
                            Text("Reward Wishlist", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Available reward budget: $cur${"%.2f".format(Locale.US, uiState.availableRewardBudget)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Button(onClick = { showAddReward = true }) {
                            Icon(Icons.Default.Add, contentDescription = "Add reward")
                            Text(" Add")
                        }
                    }
                }

                items(uiState.rewards, key = { it.id }) { goal ->
                    val progress = if (goal.claimed) 1f else (uiState.availableRewardBudget / goal.cost).toFloat().coerceIn(0f, 1f)
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.weight(1f)) {
                                    Text(goal.title, style = MaterialTheme.typography.titleMedium)
                                    Text("${goal.category} • $cur${"%.2f".format(Locale.US, goal.cost)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { onDeleteReward(goal.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete reward ${goal.title}")
                                }
                            }
                            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Text(if (goal.claimed) "Claimed!" else "${(progress * 100).toInt()}% funded", style = MaterialTheme.typography.labelMedium)
                                OutlinedButton(onClick = { onToggleClaim(goal) }) {
                                    Text(if (goal.claimed) "Unclaim" else "Mark Claimed")
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(72.dp)) }
            }
        } else {
            val filtered = selectedBadgeCat?.let { cat ->
                uiState.achievements.filter { it.definition.category == cat }
            } ?: uiState.achievements

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = selectedBadgeCat == null, onClick = { selectedBadgeCat = null }, label = { Text("All") })
                        FilterChip(selected = selectedBadgeCat == AchievementCategory.TIME_SMOKE_FREE, onClick = { selectedBadgeCat = AchievementCategory.TIME_SMOKE_FREE }, label = { Text("Time") })
                        FilterChip(selected = selectedBadgeCat == AchievementCategory.MONEY_SAVED, onClick = { selectedBadgeCat = AchievementCategory.MONEY_SAVED }, label = { Text("Money") })
                        FilterChip(selected = selectedBadgeCat == AchievementCategory.CRAVINGS_DEFEATED, onClick = { selectedBadgeCat = AchievementCategory.CRAVINGS_DEFEATED }, label = { Text("Cravings") })
                    }
                }

                items(filtered, key = { it.definition.id }) { badge ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                                    if (badge.isUnlocked) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = "Unlocked", tint = SageEmerald)
                                    }
                                    Column {
                                        Text(badge.definition.title, style = MaterialTheme.typography.titleMedium)
                                        Text(badge.definition.category.displayName, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                if (badge.isUnlocked) {
                                    IconButton(onClick = {
                                        MilestoneCardRenderer.shareMilestoneCard(
                                            context = context,
                                            headline = "Badge Unlocked: ${badge.definition.title}",
                                            subtitle = badge.definition.description,
                                            profile = profile,
                                            stats = stats
                                        )
                                    }) {
                                        Icon(Icons.Default.Share, contentDescription = "Share achievement card")
                                    }
                                }
                            }
                            Text(badge.definition.description, style = MaterialTheme.typography.bodyMedium)
                            LinearProgressIndicator(
                                progress = { badge.progress },
                                modifier = Modifier.fillMaxWidth(),
                                color = if (badge.isUnlocked) SageEmerald else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                item { Spacer(Modifier.height(72.dp)) }
            }
        }
    }

    if (showAddReward) {
        var title by remember { mutableStateOf("") }
        var costText by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Experience") }

        AlertDialog(
            onDismissRequest = { showAddReward = false },
            title = { Text("New Wishlist Reward") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Reward title (e.g., Headphones)") }, singleLine = true)
                    OutlinedTextField(
                        value = costText,
                        onValueChange = { costText = it },
                        label = { Text("Cost ($cur)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val cost = costText.toDoubleOrNull()
                    if (title.isNotBlank() && cost != null && cost > 0.0) {
                        onAddReward(title.trim(), cost, category.trim().ifBlank { "Treat" })
                        showAddReward = false
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddReward = false }) { Text("Cancel") }
            }
        )
    }
}
