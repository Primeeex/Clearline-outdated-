package me.preonic.clearline.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import me.preonic.clearline.ui.theme.ClarityTeal
import me.preonic.clearline.ui.theme.MintAccent
import me.preonic.clearline.ui.theme.SageEmerald
import me.preonic.clearline.ui.viewmodel.ClearlineUiState
import java.util.Locale
import kotlin.math.PI
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private enum class SosTab(val label: String) {
    URGE_SURF("Urge Surf"),
    BREATHE("Breathe"),
    GAMES("Mini-Games"),
    WHY_DECK("My Why"),
    GROUNDING("5-4-3-2-1"),
    BUDDY("Buddy")
}

private enum class BreathingMode(val label: String, val inhaleSec: Float, val hold1Sec: Float, val exhaleSec: Float, val hold2Sec: Float) {
    RELAX_478("4-7-8 Relax", 4f, 7f, 8f, 0f),
    BOX_4444("4-4-4-4 Box", 4f, 4f, 4f, 4f),
    RESONANT_55("5.5s Resonant", 5.5f, 0f, 5.5f, 0f)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SosToolkitScreen(
    uiState: ClearlineUiState,
    onBack: () -> Unit,
    onDefeatedCraving: (String) -> Unit
) {
    var activeTab by remember { mutableStateOf(SosTab.URGE_SURF) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SOS Calm Toolkit") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Exit SOS Toolkit")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            ScrollableTabRow(selectedTabIndex = activeTab.ordinal, edgePadding = 12.dp) {
                SosTab.entries.forEach { tab ->
                    Tab(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        text = { Text(tab.label) }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (activeTab) {
                    SosTab.URGE_SURF -> UrgeSurfTool(onBeat = { onDefeatedCraving("Urge Surfing 5-Min Timer"); onBack() })
                    SosTab.BREATHE -> GuidedBreathingTool()
                    SosTab.GAMES -> MiniGamesStudio()
                    SosTab.WHY_DECK -> PersonalWhyDeck(uiState)
                    SosTab.GROUNDING -> GroundingChecklistTool()
                    SosTab.BUDDY -> AccountabilityBuddyTool(uiState)
                }
            }
        }
    }
}

@Composable
private fun UrgeSurfTool(onBeat: () -> Unit) {
    var running by remember { mutableStateOf(true) }
    var remainingSec by remember { mutableIntStateOf(300) }
    var phase by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(running) {
        while (running && remainingSec > 0) {
            delay(50L)
            phase += 0.14f
            if ((phase * 10).toInt() % 20 == 0 && remainingSec > 0) {
                remainingSec -= 1
            }
        }
    }

    val elapsedFrac = (300 - remainingSec) / 300f
    val waveEnvelope = sin(elapsedFrac * PI).toFloat().coerceAtLeast(0.15f)

    Text("Ride the Craving Wave", style = MaterialTheme.typography.headlineMedium)
    Text(
        "Most acute nicotine cravings crest around 90 seconds and fade within 3–5 minutes.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
            ) {
                val midY = size.height * 0.55f
                val amp = size.height * 0.34f * waveEnvelope
                val path = Path().apply {
                    moveTo(0f, midY)
                    var x = 0f
                    while (x <= size.width) {
                        val y = midY + sin((x / size.width) * 4f * PI.toFloat() + phase) * amp
                        lineTo(x, y)
                        x += 8f
                    }
                }
                drawPath(path, color = ClarityTeal, style = Stroke(width = 6.dp.toPx()))
                val path2 = Path().apply {
                    moveTo(0f, midY)
                    var x = 0f
                    while (x <= size.width) {
                        val y = midY + sin((x / size.width) * 3f * PI.toFloat() - phase * 0.7f) * (amp * 0.6f)
                        lineTo(x, y)
                        x += 8f
                    }
                }
                drawPath(path2, color = MintAccent.copy(alpha = 0.7f), style = Stroke(width = 3.dp.toPx()))
            }

            Text(
                text = "%02d:%02d".format(Locale.US, remainingSec / 60, remainingSec % 60),
                style = MaterialTheme.typography.displaySmall.copy(fontFamily = FontFamily.Monospace)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { running = !running }) {
                    Text(if (running) "Pause" else "Resume")
                }
                OutlinedButton(onClick = { remainingSec = 300; running = true }) {
                    Text("Reset")
                }
            }
        }
    }

    Button(onClick = onBeat, modifier = Modifier.fillMaxWidth()) {
        Text("I Beat the Craving! (Log Victory)")
    }
}

@Composable
private fun GuidedBreathingTool() {
    val haptics = LocalHapticFeedback.current
    var mode by remember { mutableStateOf(BreathingMode.RELAX_478) }
    var running by remember { mutableStateOf(true) }
    var elapsedSec by remember { mutableFloatStateOf(0f) }
    var cycles by remember { mutableIntStateOf(0) }
    var lastPhaseName by remember { mutableStateOf("Inhale") }

    val totalCycle = mode.inhaleSec + mode.hold1Sec + mode.exhaleSec + mode.hold2Sec
    val pos = if (totalCycle > 0f) elapsedSec % totalCycle else 0f

    val (phaseName, orbScale) = when {
        pos < mode.inhaleSec -> "Inhale" to (0.45f + 0.55f * (pos / mode.inhaleSec))
        pos < mode.inhaleSec + mode.hold1Sec -> "Hold" to 1f
        pos < mode.inhaleSec + mode.hold1Sec + mode.exhaleSec -> {
            val exPos = pos - mode.inhaleSec - mode.hold1Sec
            "Exhale" to (1f - 0.55f * (exPos / mode.exhaleSec))
        }
        else -> "Hold Empty" to 0.45f
    }

    LaunchedEffect(phaseName) {
        if (phaseName != lastPhaseName) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            lastPhaseName = phaseName
        }
    }

    LaunchedEffect(running, mode) {
        while (running) {
            delay(50L)
            elapsedSec += 0.05f
            cycles = (elapsedSec / totalCycle).toInt()
        }
    }

    Text("Guided Breathing Studio", style = MaterialTheme.typography.headlineMedium)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        BreathingMode.entries.forEach { m ->
            FilterChip(
                selected = mode == m,
                onClick = { mode = m; elapsedSec = 0f; cycles = 0 },
                label = { Text(m.label) }
            )
        }
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(210.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val maxRadius = size.minDimension * 0.46f
                    drawCircle(color = MintAccent.copy(alpha = 0.22f), radius = maxRadius * orbScale * 1.08f)
                    drawCircle(color = ClarityTeal.copy(alpha = 0.85f), radius = maxRadius * orbScale)
                }
                Text(phaseName, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Text("Completed Cycles: $cycles", style = MaterialTheme.typography.titleMedium)
            Button(onClick = { running = !running }) {
                Text(if (running) "Pause Session" else "Resume Session")
            }
        }
    }
}

private data class Bubble(val id: Int, val xFrac: Float, val yFrac: Float, val radiusDp: Float, val speed: Float)

@Composable
private fun MiniGamesStudio() {
    var selectedGame by remember { mutableIntStateOf(0) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Zen Bubbles", "Memory Grid", "Quick Reflex").forEachIndexed { idx, label ->
            FilterChip(selected = selectedGame == idx, onClick = { selectedGame = idx }, label = { Text(label) })
        }
    }
    when (selectedGame) {
        0 -> ZenBubblePopGame()
        1 -> PatternMemoryGame()
        else -> QuickTapReflexGame()
    }
}

@Composable
private fun ZenBubblePopGame() {
    val haptics = LocalHapticFeedback.current
    var score by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    val bubbles = remember {
        mutableStateListOf<Bubble>().apply {
            repeat(10) { idx ->
                add(Bubble(idx, Random.nextFloat() * 0.8f + 0.1f, Random.nextFloat(), Random.nextFloat() * 14f + 22f, Random.nextFloat() * 0.008f + 0.005f))
            }
        }
    }

    LaunchedEffect(Unit) {
        var nextId = 100
        while (true) {
            delay(33L)
            for (i in bubbles.indices) {
                val b = bubbles[i]
                val nextY = b.yFrac - b.speed
                bubbles[i] = if (nextY < -0.1f) {
                    Bubble(nextId++, Random.nextFloat() * 0.8f + 0.1f, 1.1f, Random.nextFloat() * 14f + 22f, Random.nextFloat() * 0.008f + 0.005f)
                } else {
                    b.copy(yFrac = nextY)
                }
            }
        }
    }

    Text("Zen Bubble Pop  •  Popped: $score  •  Combo: $combo", style = MaterialTheme.typography.titleMedium)
    Card(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .pointerInput(Unit) {
                    detectTapGestures { tap ->
                        var hitIndex = -1
                        for (i in bubbles.indices) {
                            val b = bubbles[i]
                            val cx = b.xFrac * size.width
                            val cy = b.yFrac * size.height
                            val r = b.radiusDp.dp.toPx() * 1.3f
                            if (hypot(tap.x - cx, tap.y - cy) <= r) {
                                hitIndex = i
                                break
                            }
                        }
                        if (hitIndex >= 0) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            score += 1
                            combo += 1
                            bubbles[hitIndex] = Bubble(
                                id = score + 1000,
                                xFrac = Random.nextFloat() * 0.8f + 0.1f,
                                yFrac = 1.08f,
                                radiusDp = Random.nextFloat() * 14f + 22f,
                                speed = Random.nextFloat() * 0.008f + 0.005f
                            )
                        } else {
                            combo = 0
                        }
                    }
                }
        ) {
            bubbles.forEach { b ->
                val center = Offset(b.xFrac * size.width, b.yFrac * size.height)
                val radiusPx = b.radiusDp.dp.toPx()
                drawCircle(color = MintAccent.copy(alpha = 0.35f), radius = radiusPx, center = center)
                drawCircle(color = ClarityTeal, radius = radiusPx, center = center, style = Stroke(width = 3.dp.toPx()))
            }
        }
    }
}

@Composable
private fun PatternMemoryGame() {
    val haptics = LocalHapticFeedback.current
    var level by remember { mutableIntStateOf(1) }
    var sequence by remember { mutableStateOf(listOf(Random.nextInt(9))) }
    var litTile by remember { mutableIntStateOf(-1) }
    var showingPattern by remember { mutableStateOf(true) }
    var inputIndex by remember { mutableIntStateOf(0) }
    var statusText by remember { mutableStateOf("Watch the pattern...") }

    LaunchedEffect(sequence) {
        showingPattern = true
        statusText = "Watch level $level..."
        delay(450L)
        for (tile in sequence) {
            litTile = tile
            delay(480L)
            litTile = -1
            delay(180L)
        }
        showingPattern = false
        inputIndex = 0
        statusText = "Repeat the ${sequence.size}-tile pattern"
    }

    Text("Pattern Memory Grid • Level $level", style = MaterialTheme.typography.titleMedium)
    Text(statusText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (row in 0 until 3) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                for (col in 0 until 3) {
                    val tileIdx = row * 3 + col
                    val isLit = litTile == tileIdx
                    Button(
                        onClick = {
                            if (showingPattern) return@Button
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (sequence[inputIndex] == tileIdx) {
                                inputIndex += 1
                                if (inputIndex >= sequence.size) {
                                    level += 1
                                    sequence = sequence + Random.nextInt(9)
                                }
                            } else {
                                statusText = "Resetting at Level 1 — stay sharp!"
                                level = 1
                                sequence = listOf(Random.nextInt(9))
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(72.dp)
                    ) {
                        Text(if (isLit) "●" else "${tileIdx + 1}")
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickTapReflexGame() {
    val haptics = LocalHapticFeedback.current
    var timeLeft by remember { mutableIntStateOf(60) }
    var running by remember { mutableStateOf(false) }
    var hits by remember { mutableIntStateOf(0) }
    var targetX by remember { mutableFloatStateOf(0.5f) }
    var targetY by remember { mutableFloatStateOf(0.5f) }

    LaunchedEffect(running) {
        while (running && timeLeft > 0) {
            delay(1000L)
            timeLeft -= 1
            if (timeLeft <= 0) running = false
        }
    }

    Text("Quick Tap Reflex • Score: $hits • Time: ${timeLeft}s", style = MaterialTheme.typography.titleMedium)
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = { hits = 0; timeLeft = 60; running = true }) { Text("Start 60s Round") }
        if (running) OutlinedButton(onClick = { running = false }) { Text("Stop") }
    }
    Card(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .pointerInput(running) {
                    detectTapGestures { tap ->
                        if (!running) return@detectTapGestures
                        val cx = targetX * size.width
                        val cy = targetY * size.height
                        if (hypot(tap.x - cx, tap.y - cy) <= 44.dp.toPx()) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            hits += 1
                            targetX = Random.nextFloat() * 0.76f + 0.12f
                            targetY = Random.nextFloat() * 0.72f + 0.14f
                        }
                    }
                }
        ) {
            if (running) {
                val center = Offset(targetX * size.width, targetY * size.height)
                drawCircle(color = SageEmerald.copy(alpha = 0.25f), radius = 36.dp.toPx(), center = center)
                drawCircle(color = SageEmerald, radius = 24.dp.toPx(), center = center)
            }
        }
    }
}

@Composable
private fun PersonalWhyDeck(uiState: ClearlineUiState) {
    val profile = uiState.preferences.profile
    val stats = uiState.stats
    val cards = listOf(
        "Your Letter to Yourself" to profile.personalLetter,
        "Core Motivations" to profile.motivations.joinToString("  •  "),
        "Money Already Protected" to "${profile.currencySymbol}${"%.2f".format(Locale.US, stats.moneySaved)} saved — don't trade it for 5 minutes of smoke.",
        "Units You've Said No To" to "${stats.unitsAvoided.toInt()} ${profile.productType.unitPlural} avoided so far."
    )
    var index by remember { mutableIntStateOf(0) }
    val (title, body) = cards[index % cards.size]

    Text("Personal 'Why' Flashcards", style = MaterialTheme.typography.headlineMedium)
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("${index + 1} / ${cards.size}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.titleLarge)
            Text(body, style = MaterialTheme.typography.bodyLarge)
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = { index = (index + cards.size - 1) % cards.size }, modifier = Modifier.weight(1f)) { Text("Previous") }
        Button(onClick = { index = (index + 1) % cards.size }, modifier = Modifier.weight(1f)) { Text("Next Card") }
    }
}

@Composable
private fun GroundingChecklistTool() {
    val prompts = listOf(
        "5 things you can SEE around you right now",
        "4 things you can physically TOUCH",
        "3 distinct sounds you can HEAR",
        "2 scents you can SMELL (or clean air)",
        "1 calming truth or thing you can TASTE"
    )
    val checked = remember { mutableStateListOf(false, false, false, false, false) }

    Text("5-4-3-2-1 Sensory Grounding", style = MaterialTheme.typography.headlineMedium)
    prompts.forEachIndexed { idx, prompt ->
        Card(onClick = { checked[idx] = !checked[idx] }, modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = checked[idx], onCheckedChange = { checked[idx] = it })
                Text(prompt, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
private fun AccountabilityBuddyTool(uiState: ClearlineUiState) {
    val context = LocalContext.current
    val smsBody = "Hey, I'm having a strong craving right now and could use a quick distraction."

    Text("Emergency Accountability Buddy", style = MaterialTheme.typography.headlineMedium)
    if (uiState.emergencyContacts.isEmpty()) {
        Text(
            "No accountability contacts saved yet. Add a trusted friend or family member in Settings -> Emergency Contacts.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    } else {
        uiState.emergencyContacts.forEach { contact ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(contact.name, style = MaterialTheme.typography.titleMedium)
                        Text("${contact.relationship} • ${contact.phoneNumber}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row {
                        IconButton(onClick = {
                            val dial = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.phoneNumber}"))
                            context.startActivity(dial)
                        }) {
                            Icon(Icons.Default.Call, contentDescription = "Call ${contact.name}")
                        }
                        IconButton(onClick = {
                            val sms = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${contact.phoneNumber}")).apply {
                                putExtra("sms_body", smsBody)
                            }
                            context.startActivity(sms)
                        }) {
                            Icon(Icons.Default.Sms, contentDescription = "Text ${contact.name}")
                        }
                    }
                }
            }
        }
    }
}
