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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import me.preonic.clearline.domain.data.CbtLibraryData
import me.preonic.clearline.domain.model.CbtLesson
import me.preonic.clearline.ui.theme.SageEmerald
import me.preonic.clearline.ui.viewmodel.ClearlineUiState

@Composable
fun LearnScreen(
    uiState: ClearlineUiState,
    onToggleRead: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onCompleteChallenge: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var onlyBookmarked by remember { mutableStateOf(false) }
    var openLesson by remember { mutableStateOf<CbtLesson?>(null) }

    val filteredLessons = remember(query, onlyBookmarked, uiState.lessonProgress) {
        CbtLibraryData.lessons.filter { lesson ->
            val prog = uiState.lessonProgress[lesson.id]
            val matchesSearch = query.isBlank() ||
                lesson.title.contains(query, ignoreCase = true) ||
                lesson.category.contains(query, ignoreCase = true) ||
                lesson.summary.contains(query, ignoreCase = true)
            val matchesBookmark = !onlyBookmarked || (prog?.isBookmarked == true)
            matchesSearch && matchesBookmark
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Daily Micro-Challenge
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Daily Micro-Challenge • ${uiState.todayChallenge.category}", style = MaterialTheme.typography.labelMedium)
                    Text(uiState.todayChallenge.title, style = MaterialTheme.typography.titleLarge)
                    Text(uiState.todayChallenge.description, style = MaterialTheme.typography.bodyMedium)
                    if (uiState.isTodayChallengeDone) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Completed", tint = SageEmerald)
                            Text("Completed today", style = MaterialTheme.typography.labelMedium)
                        }
                    } else {
                        Button(onClick = onCompleteChallenge) { Text("Mark Today's Challenge Complete") }
                    }
                }
            }
        }

        // Search & Filter
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search 32 offline CBT lessons") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !onlyBookmarked, onClick = { onlyBookmarked = false }, label = { Text("All (${CbtLibraryData.lessons.size})") })
                    FilterChip(selected = onlyBookmarked, onClick = { onlyBookmarked = true }, label = { Text("Bookmarked") })
                }
            }
        }

        items(filteredLessons, key = { it.id }) { lesson ->
            val prog = uiState.lessonProgress[lesson.id]
            Card(onClick = { openLesson = lesson }, modifier = Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "${lesson.category}  •  ${lesson.readTimeMinutes} min read" + if (prog?.isRead == true) "  •  Read" else "",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (prog?.isRead == true) SageEmerald else MaterialTheme.colorScheme.primary
                        )
                        Text(lesson.title, style = MaterialTheme.typography.titleMedium)
                        Text(lesson.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onToggleBookmark(lesson.id) }) {
                        Icon(
                            imageVector = if (prog?.isBookmarked == true) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Bookmark lesson ${lesson.title}"
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(72.dp)) }
    }

    openLesson?.let { lesson ->
        val prog = uiState.lessonProgress[lesson.id]
        AlertDialog(
            onDismissRequest = { openLesson = null },
            title = { Text(lesson.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${lesson.category} • ${lesson.readTimeMinutes} min read", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text(lesson.body, style = MaterialTheme.typography.bodyMedium)
                    Text("Action Tip: ${lesson.actionTip}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onToggleRead(lesson.id)
                    openLesson = null
                }) { Text(if (prog?.isRead == true) "Mark Unread" else "Mark as Read") }
            },
            dismissButton = {
                TextButton(onClick = { openLesson = null }) { Text("Close") }
            }
        )
    }
}
