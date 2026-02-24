package com.callscreening.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.callscreening.data.TranscriptionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * Settings screen for the Call Screening app.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit = {}
) {
    val viewModel: SettingsViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
    val uiState by viewModel.uiState.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Speech Recognition Section
            SettingsSection(title = "Speech Recognition") {
                SettingsItem(
                    title = "Speech Engine",
                    description = uiState.speechEngineName,
                    icon = Icons.Default.RecordVoiceOver,
                    onClick = { /* Show engine selection */ }
                )
                
                if (uiState.speechEngine == SettingsViewModel.SpeechEngine.VOSK) {
                    SettingsItem(
                        title = "Download Model",
                        description = "Download speech recognition model",
                        icon = Icons.Default.Download,
                        onClick = { viewModel.downloadVoskModel() },
                        enabled = !uiState.isDownloadingModel
                    )
                    
                    if (uiState.isDownloadingModel) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            progress = uiState.downloadProgress
                        )
                    }
                }
            }
            
            // Privacy Section
            SettingsSection(title = "Privacy") {
                SettingsToggleItem(
                    title = "Auto-delete recordings",
                    description = "Automatically delete old recordings",
                    icon = Icons.Default.Delete,
                    checked = uiState.autoDeleteEnabled,
                    onCheckedChange = { viewModel.toggleAutoDelete(it) }
                )
                
                if (uiState.autoDeleteEnabled) {
                    SettingsDropdownItem(
                        title = "Delete after",
                        selectedOption = uiState.autoDeleteDays.toString(),
                        options = listOf("7", "30", "90"),
                        onOptionSelected = { viewModel.setAutoDeleteDays(it.toInt()) }
                    )
                }
                
                SettingsToggleItem(
                    title = "Biometric lock",
                    description = "Require fingerprint/PIN to open app",
                    icon = Icons.Default.Fingerprint,
                    checked = uiState.biometricLockEnabled,
                    onCheckedChange = { viewModel.toggleBiometricLock(it) }
                )
            }
            
            // Notifications Section
            SettingsSection(title = "Notifications") {
                SettingsToggleItem(
                    title = "Screening notifications",
                    description = "Show notification when screening calls",
                    icon = Icons.Default.Notifications,
                    checked = uiState.screeningNotificationsEnabled,
                    onCheckedChange = { viewModel.toggleScreeningNotifications(it) }
                )
                
                SettingsToggleItem(
                    title = "Sound",
                    description = "Play sound when transcription updates",
                    icon = Icons.Default.VolumeUp,
                    checked = uiState.transcriptionSoundEnabled,
                    onCheckedChange = { viewModel.toggleTranscriptionSound(it) }
                )
            }
            
            // Advanced Section
            SettingsSection(title = "Advanced") {
                SettingsItem(
                    title = "Export data",
                    description = "Export all transcriptions",
                    icon = Icons.Default.Share,
                    onClick = { viewModel.exportData() }
                )
                
                SettingsItem(
                    title = "Clear all data",
                    description = "Delete all transcriptions and recordings",
                    icon = Icons.Default.DeleteForever,
                    onClick = { viewModel.clearAllData() },
                    textColor = Color.Red
                )
            }
            
            // About Section
            SettingsSection(title = "About") {
                SettingsItem(
                    title = "Version",
                    description = uiState.appVersion,
                    icon = Icons.Default.Info,
                    onClick = { }
                )
                
                SettingsItem(
                    title = "License",
                    description = "GPL v3 - Open Source",
                    icon = Icons.Default.Description,
                    onClick = { }
                )
                
                SettingsItem(
                    title = "Source Code",
                    description = "View on GitHub",
                    icon = Icons.Default.Code,
                    onClick = { }
                )
                
                SettingsItem(
                    title = "Report Issue",
                    description = "Report bugs or request features",
                    icon = Icons.Default.BugReport,
                    onClick = { }
                )
            }
        }
    }
}

@Composable
fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
fun SettingsItem(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit,
    enabled: Boolean = true,
    textColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = textColor
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SettingsToggleItem(
    title: String,
    description: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}

@Composable
fun SettingsDropdownItem(
    title: String,
    selectedOption: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        
        Box {
            Button(
                onClick = { expanded = true }
            ) {
                Text("$selectedOption days")
                Icon(Icons.Default.ArrowDropDown, null)
            }
            
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text("$option days") },
                        onClick = {
                            onOptionSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
