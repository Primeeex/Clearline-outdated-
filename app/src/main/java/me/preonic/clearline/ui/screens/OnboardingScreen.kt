package me.preonic.clearline.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import me.preonic.clearline.domain.model.ProductType
import me.preonic.clearline.domain.model.QuitMode
import me.preonic.clearline.domain.model.QuitProfile
import me.preonic.clearline.domain.model.TaperCurve
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val motivationChoices = listOf("Health", "Family", "Money", "Fitness", "Freedom", "Appearance")
private val currencyChoices = listOf("$", "€", "£", "¥", "₹", "C$", "A$")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initialProfile: QuitProfile,
    onAttachPhoto: (Uri) -> Unit,
    onComplete: (QuitProfile) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var productType by remember { mutableStateOf(initialProfile.productType) }
    var customProductName by remember { mutableStateOf(initialProfile.customProductName) }
    var quitMode by remember { mutableStateOf(initialProfile.quitMode) }
    var quitOffsetDays by remember {
        val diffDays = ((System.currentTimeMillis() - initialProfile.quitTimestampMillis) / 86_400_000L).toInt()
        mutableIntStateOf(diffDays.coerceIn(-30, 365))
    }
    var taperStartUnits by remember { mutableIntStateOf(initialProfile.taperStartDailyUnits) }
    var taperDays by remember { mutableIntStateOf(30) }
    var taperCurve by remember { mutableStateOf(initialProfile.taperCurve) }

    var unitsPerDayText by remember { mutableStateOf(initialProfile.unitsPerDay.toInt().toString()) }
    var unitsPerPackText by remember { mutableStateOf(initialProfile.unitsPerPack.toString()) }
    var costPerPackText by remember { mutableStateOf(initialProfile.costPerPack.toString()) }
    var currencySymbol by remember { mutableStateOf(initialProfile.currencySymbol) }
    var yearsSmokedText by remember { mutableStateOf(initialProfile.yearsSmoked.toString()) }
    var nicotineMgText by remember { mutableStateOf(initialProfile.nicotineMgPerUnit.toString()) }
    var minutesPerUnitText by remember { mutableStateOf(initialProfile.minutesPerUnit.toString()) }

    var selectedMotivations by remember { mutableStateOf(initialProfile.motivations.toSet()) }
    var personalLetter by remember { mutableStateOf(initialProfile.personalLetter) }
    var attachedPhotoPath by remember { mutableStateOf(initialProfile.motivationPhotoPath) }
    var chosenQuitTs by remember { mutableLongStateOf(initialProfile.quitTimestampMillis) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAttachPhoto(uri)
            attachedPhotoPath = uri.toString()
        }
    }

    val dateFormatter = remember { SimpleDateFormat("EEE, MMM d yyyy • HH:mm", Locale.getDefault()) }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Clearline Setup", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Step ${step + 1} of 4 • 100% private & offline on your device",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LinearProgressIndicator(
                progress = { (step + 1) / 4f },
                modifier = Modifier.fillMaxWidth()
            )

            AnimatedContent(targetState = step, label = "onboarding_step") { currentStep ->
                when (currentStep) {
                    0 -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("1. What are you quitting?", style = MaterialTheme.typography.titleLarge)
                        ProductType.entries.forEach { type ->
                            val selected = productType == type
                            Card(
                                onClick = { productType = type },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(16.dp)) {
                                    Text(type.displayName, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "Tracked in ${type.unitPlural} per ${type.containerLabel.lowercase()}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        if (productType == ProductType.CUSTOM) {
                            OutlinedTextField(
                                value = customProductName,
                                onValueChange = { customProductName = it },
                                label = { Text("Custom product name") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }
                    }

                    1 -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("2. Choose your quit strategy", style = MaterialTheme.typography.titleLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            QuitMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = quitMode == mode,
                                    onClick = { quitMode = mode },
                                    label = { Text(mode.displayName) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        if (quitMode == QuitMode.COLD_TURKEY) {
                            Text("Select your quit timing", style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = {
                                    quitOffsetDays = 0
                                    chosenQuitTs = System.currentTimeMillis()
                                }) { Text("Right Now") }
                                OutlinedButton(onClick = {
                                    quitOffsetDays = 3
                                    chosenQuitTs = System.currentTimeMillis() - 3L * 86_400_000L
                                }) { Text("3 Days Ago") }
                                OutlinedButton(onClick = {
                                    quitOffsetDays = -3
                                    chosenQuitTs = System.currentTimeMillis() + 3L * 86_400_000L
                                }) { Text("In 3 Days") }
                            }
                            Text("Adjust offset (days ago vs future): $quitOffsetDays days")
                            Slider(
                                value = quitOffsetDays.toFloat(),
                                onValueChange = {
                                    quitOffsetDays = it.toInt()
                                    chosenQuitTs = System.currentTimeMillis() - quitOffsetDays * 86_400_000L
                                },
                                valueRange = -30f..90f
                            )
                            Text(
                                "Quit timestamp: ${dateFormatter.format(Date(chosenQuitTs))}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Text("Gradual Taper Plan", style = MaterialTheme.typography.titleMedium)
                            Text("Starting daily units: $taperStartUnits")
                            Slider(
                                value = taperStartUnits.toFloat(),
                                onValueChange = { taperStartUnits = it.toInt().coerceAtLeast(1) },
                                valueRange = 2f..60f
                            )
                            Text("Target quit window: $taperDays days")
                            Slider(
                                value = taperDays.toFloat(),
                                onValueChange = { taperDays = it.toInt().coerceAtLeast(7) },
                                valueRange = 7f..90f
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TaperCurve.entries.forEach { curve ->
                                    FilterChip(
                                        selected = taperCurve == curve,
                                        onClick = { taperCurve = curve },
                                        label = { Text(curve.displayName) }
                                    )
                                }
                            }
                        }
                    }

                    2 -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("3. Usage & financial baseline", style = MaterialTheme.typography.titleLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            currencyChoices.forEach { sym ->
                                FilterChip(
                                    selected = currencySymbol == sym,
                                    onClick = { currencySymbol = sym },
                                    label = { Text(sym) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = unitsPerDayText,
                            onValueChange = { unitsPerDayText = it },
                            label = { Text("${productType.unitPlural.replaceFirstChar { c -> c.uppercase() }} per day") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = unitsPerPackText,
                                onValueChange = { unitsPerPackText = it },
                                label = { Text("Units per ${productType.containerLabel}") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = costPerPackText,
                                onValueChange = { costPerPackText = it },
                                label = { Text("Cost ($currencySymbol)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = yearsSmokedText,
                                onValueChange = { yearsSmokedText = it },
                                label = { Text("Years used") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = nicotineMgText,
                                onValueChange = { nicotineMgText = it },
                                label = { Text("Nicotine mg/unit") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = minutesPerUnitText,
                            onValueChange = { minutesPerUnitText = it },
                            label = { Text("Avg minutes per session") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    else -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("4. Your personal 'Why I Quit'", style = MaterialTheme.typography.titleLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            motivationChoices.forEach { mot ->
                                val isSel = mot in selectedMotivations
                                FilterChip(
                                    selected = isSel,
                                    onClick = {
                                        selectedMotivations = if (isSel) selectedMotivations - mot else selectedMotivations + mot
                                    },
                                    label = { Text(mot) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = personalLetter,
                            onValueChange = { personalLetter = it },
                            label = { Text("Letter or mantra to your future self") },
                            minLines = 4,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (attachedPhotoPath != null) "Change Motivation Photo (Attached)" else "Attach Motivation Photo (Stored Locally)")
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (step > 0) {
                    TextButton(onClick = { step -= 1 }) { Text("Back") }
                } else {
                    Spacer(Modifier.height(1.dp))
                }
                Button(onClick = {
                    if (step < 3) {
                        step += 1
                    } else {
                        val now = System.currentTimeMillis()
                        val finalProfile = QuitProfile(
                            onboardingCompleted = true,
                            productType = productType,
                            customProductName = customProductName.trim(),
                            quitMode = quitMode,
                            quitTimestampMillis = if (quitMode == QuitMode.GRADUAL_TAPER) now + taperDays * 86_400_000L else chosenQuitTs,
                            taperStartTimestampMillis = now,
                            taperTargetTimestampMillis = now + taperDays * 86_400_000L,
                            taperStartDailyUnits = taperStartUnits,
                            taperCurve = taperCurve,
                            unitsPerDay = unitsPerDayText.toDoubleOrNull()?.coerceAtLeast(1.0) ?: 15.0,
                            unitsPerPack = unitsPerPackText.toIntOrNull()?.coerceAtLeast(1) ?: 20,
                            costPerPack = costPerPackText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 10.50,
                            currencySymbol = currencySymbol,
                            yearsSmoked = yearsSmokedText.toIntOrNull()?.coerceAtLeast(0) ?: 5,
                            nicotineMgPerUnit = nicotineMgText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 1.2,
                            minutesPerUnit = minutesPerUnitText.toDoubleOrNull()?.coerceAtLeast(0.5) ?: 6.0,
                            motivations = selectedMotivations.toList().ifEmpty { listOf("Health") },
                            personalLetter = personalLetter.ifBlank { "Choosing clarity, breath, and freedom." },
                            motivationPhotoPath = initialProfile.motivationPhotoPath
                        )
                        onComplete(finalProfile)
                    }
                }) {
                    Text(if (step < 3) "Continue" else "Start Clearline")
                }
            }
        }
    }
}
