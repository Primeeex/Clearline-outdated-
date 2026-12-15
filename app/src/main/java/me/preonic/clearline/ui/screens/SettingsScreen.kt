package me.preonic.clearline.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import me.preonic.clearline.BuildConfig
import me.preonic.clearline.R
import me.preonic.clearline.domain.model.ThemeMode
import me.preonic.clearline.ui.theme.WarmCoral
import me.preonic.clearline.ui.viewmodel.ClearlineUiState
import me.preonic.clearline.ui.viewmodel.ClearlineViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: ClearlineUiState,
    viewModel: ClearlineViewModel,
    onBack: () -> Unit,
    onEditProfile: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = uiState.preferences

    var showLicenseDialog by remember { mutableStateOf(false) }
    var showAddBuddyDialog by remember { mutableStateOf(false) }
    var resetConfirmStep by remember { mutableStateOf(0) }

    val notifPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    val exportJsonLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            scope.launch {
                val payload = viewModel.exportBackupJson()
                context.contentResolver.openOutputStream(uri)?.use { it.write(payload.toByteArray()) }
            }
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                if (!raw.isNullOrBlank()) viewModel.restoreBackupJson(raw)
            }
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) {
            scope.launch {
                val csv = viewModel.exportCravingsCsv()
                context.contentResolver.openOutputStream(uri)?.use { it.write(csv.toByteArray()) }
            }
        }
    }

    val exportMdLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/markdown")) { uri ->
        if (uri != null) {
            scope.launch {
                val md = viewModel.exportReportMarkdown()
                context.contentResolver.openOutputStream(uri)?.use { it.write(md.toByteArray()) }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings & About") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Appearance
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Appearance", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = prefs.themeMode == mode,
                                    onClick = { viewModel.updateTheme(mode, prefs.dynamicColor) },
                                    label = { Text(mode.displayName.substringBefore(" ")) }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text("Material You Dynamic Color")
                            Switch(
                                checked = prefs.dynamicColor,
                                onCheckedChange = { viewModel.updateTheme(prefs.themeMode, it) }
                            )
                        }
                    }
                }
            }

            // Security & Quit Profile
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Privacy & Profile", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.weight(1f)) {
                                Text("Biometric / PIN App Lock")
                                Text("Require unlock when returning to Clearline", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = prefs.biometricLockEnabled, onCheckedChange = viewModel::updateBiometricLock)
                        }
                        OutlinedButton(onClick = onEditProfile, modifier = Modifier.fillMaxWidth()) {
                            Text("Edit Quit Profile & Baseline")
                        }
                    }
                }
            }

            // Notifications
            item {
                val n = prefs.notifications
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Smart Notifications (Quiet Hours ${n.quietHoursStart}:00–${n.quietHoursEnd}:00)", style = MaterialTheme.typography.titleMedium)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            OutlinedButton(onClick = { notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                                Text("Grant Notification Permission")
                            }
                        }
                        ToggleRow("Milestone Unlock Alerts", n.milestoneAlertsEnabled) { viewModel.updateNotifications(n.copy(milestoneAlertsEnabled = it)) }
                        ToggleRow("Morning Pledge (${n.morningPledgeHour}:%02d)".format(n.morningPledgeMinute), n.morningPledgeEnabled) { viewModel.updateNotifications(n.copy(morningPledgeEnabled = it)) }
                        ToggleRow("Evening Reflection (${n.eveningReflectionHour}:%02d)".format(n.eveningReflectionMinute), n.eveningReflectionEnabled) { viewModel.updateNotifications(n.copy(eveningReflectionEnabled = it)) }
                        ToggleRow("Smart Peak Craving Hour Nudge", n.highRiskNudgeEnabled) { viewModel.updateNotifications(n.copy(highRiskNudgeEnabled = it)) }
                    }
                }
            }

            // Emergency Contacts
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text("Emergency Accountability Buddies", style = MaterialTheme.typography.titleMedium)
                            TextButton(onClick = { showAddBuddyDialog = true }) { Text("Add") }
                        }
                        if (uiState.emergencyContacts.isEmpty()) {
                            Text("Add a trusted contact for 1-tap call or text during SOS cravings.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            uiState.emergencyContacts.forEach { contact ->
                                Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                    Text("${contact.name} (${contact.relationship}) • ${contact.phoneNumber}", modifier = Modifier.weight(1f))
                                    IconButton(onClick = { viewModel.deleteEmergencyContact(contact.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Remove ${contact.name}")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Data Portability
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Backup, Restore & Export", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(onClick = { exportJsonLauncher.launch("clearline_backup.json") }, modifier = Modifier.weight(1f)) { Text("Export JSON") }
                            OutlinedButton(onClick = { importJsonLauncher.launch(arrayOf("application/json", "*/*")) }, modifier = Modifier.weight(1f)) { Text("Restore JSON") }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(onClick = { exportCsvLauncher.launch("clearline_cravings.csv") }, modifier = Modifier.weight(1f)) { Text("Export CSV") }
                            OutlinedButton(onClick = { exportMdLauncher.launch("clearline_report.md") }, modifier = Modifier.weight(1f)) { Text("Export Markdown") }
                        }
                        TextButton(onClick = { resetConfirmStep = 1 }) {
                            Text("Reset All Local Data", color = WarmCoral)
                        }
                    }
                }
            }

            // Open-Source About
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("About Clearline", style = MaterialTheme.typography.titleMedium)
                        Text("Version ${BuildConfig.VERSION_NAME} • Package me.preonic.clearline", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Privacy Pledge: 100% offline-first, zero analytics, zero telemetry, zero ads, and no internet permission.", style = MaterialTheme.typography.bodyMedium)
                        Text(stringResource(R.string.medical_disclaimer), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Primeeex/Clearline")))
                            }) { Text("GitHub Repo") }
                            OutlinedButton(onClick = {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Primeeex/Clearline/issues")))
                            }) { Text("Report Issue") }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Primeeex")))
                            }) { Text("Author: github.com/Primeeex") }
                            TextButton(onClick = { showLicenseDialog = true }) { Text("MIT License") }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(32.dp)) }
        }
    }

    if (showAddBuddyDialog) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var relation by remember { mutableStateOf("Friend") }
        AlertDialog(
            onDismissRequest = { showAddBuddyDialog = false },
            title = { Text("Add Accountability Buddy") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone number") }, singleLine = true)
                    OutlinedTextField(value = relation, onValueChange = { relation = it }, label = { Text("Relationship") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank() && phone.isNotBlank()) {
                        viewModel.addEmergencyContact(name.trim(), phone.trim(), relation.trim())
                        showAddBuddyDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddBuddyDialog = false }) { Text("Cancel") } }
        )
    }

    if (showLicenseDialog) {
        AlertDialog(
            onDismissRequest = { showLicenseDialog = false },
            title = { Text("MIT License") },
            text = {
                Text(
                    "Copyright (c) 2026 Primeeex (https://github.com/Primeeex)\n\n" +
                        "Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files, to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software."
                )
            },
            confirmButton = { TextButton(onClick = { showLicenseDialog = false }) { Text("Close") } }
        )
    }

    if (resetConfirmStep > 0) {
        AlertDialog(
            onDismissRequest = { resetConfirmStep = 0 },
            title = { Text(if (resetConfirmStep == 1) "Erase All Data?" else "Final Confirmation") },
            text = {
                Text(
                    if (resetConfirmStep == 1) "This removes your quit profile, cravings, pledges, rewards, and history from this device. Export a JSON backup first if you want a copy."
                    else "Are you absolutely sure? This local wipe cannot be undone."
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (resetConfirmStep == 1) resetConfirmStep = 2
                    else {
                        viewModel.resetAllData()
                        resetConfirmStep = 0
                    }
                }) { Text(if (resetConfirmStep == 1) "Continue" else "Erase Everything") }
            },
            dismissButton = { TextButton(onClick = { resetConfirmStep = 0 }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onToggle)
    }
}
