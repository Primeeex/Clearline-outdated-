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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import me.preonic.clearline.R
import me.preonic.clearline.share.MilestoneCardRenderer
import me.preonic.clearline.ui.theme.SageEmerald
import me.preonic.clearline.ui.viewmodel.ClearlineUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HealthTimelineScreen(uiState: ClearlineUiState) {
    val context = LocalContext.current
    val dateFmt = remember { SimpleDateFormat("MMM d, yyyy • HH:mm", Locale.getDefault()) }
    var expandedId by remember { mutableStateOf<String?>(null) }

    val unlockedCount = uiState.milestones.count { it.isUnlocked }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Physiological Recovery Timeline", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "$unlockedCount of ${uiState.milestones.size} WHO / CDC / ACS benchmarks reached",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    LinearProgressIndicator(
                        progress = { unlockedCount.toFloat() / uiState.milestones.size.toFloat() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        items(uiState.milestones, key = { it.milestone.id }) { status ->
            val isExpanded = expandedId == status.milestone.id
            val pct = (status.progress * 100f).toInt()
            Card(
                onClick = { expandedId = if (isExpanded) null else status.milestone.id },
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (status.isUnlocked) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Milestone unlocked", tint = SageEmerald)
                                }
                                Text(
                                    "${status.milestone.timeframeLabel}  •  $pct%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (status.isUnlocked) SageEmerald else MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(status.milestone.title, style = MaterialTheme.typography.titleMedium)
                        }
                        IconButton(onClick = { expandedId = if (isExpanded) null else status.milestone.id }) {
                            Icon(
                                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = if (isExpanded) "Collapse science note" else "Expand science note"
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { status.progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = if (status.isUnlocked) SageEmerald else MaterialTheme.colorScheme.primary
                    )

                    Text(status.milestone.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = (if (status.isUnlocked) "Unlocked: " else "Target: ") + dateFmt.format(Date(status.unlockTimestampMillis)),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (isExpanded) {
                        Text(status.milestone.scienceNote, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "Reference: ${status.milestone.sourceCitation}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        OutlinedButton(
                            onClick = {
                                MilestoneCardRenderer.shareMilestoneCard(
                                    context = context,
                                    headline = "${status.milestone.timeframeLabel}: ${status.milestone.title}",
                                    subtitle = status.milestone.summary,
                                    profile = uiState.preferences.profile,
                                    stats = uiState.stats
                                )
                            }
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share milestone")
                            Text("  Share Milestone Card")
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = stringResource(R.string.medical_disclaimer),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            Spacer(Modifier.height(72.dp))
        }
    }
}
