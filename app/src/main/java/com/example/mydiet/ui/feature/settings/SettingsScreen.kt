package com.example.mydiet.ui.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mydiet.data.local.ReminderRepository
import com.example.mydiet.data.local.UserPreferencesRepository
import com.example.mydiet.domain.model.UserProfile
import com.google.gson.GsonBuilder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    userProfile: UserProfile,
    userPreferencesRepository: UserPreferencesRepository,
    reminderRepository: ReminderRepository,
    onEditProfile: () -> Unit,
    onSignOut: () -> Unit
) {
    var showExportDialog by remember { mutableStateOf(false) }
    var exportJsonString by remember { mutableStateOf("") }

    var showDeleteConfirm1 by remember { mutableStateOf(false) }
    var showDeleteConfirm2 by remember { mutableStateOf(false) }

    var showPrivacyPolicyDialog by remember { mutableStateOf(false) }

    val reminders by reminderRepository.reminders.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Settings & Privacy",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
        )

        // Log Out Button
        OutlinedButton(
            onClick = onSignOut,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.PowerSettingsNew, contentDescription = null)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Log Out")
        }

        // Profile Summary Card
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Profile Details", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    OutlinedButton(onClick = onEditProfile) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Edit Profile")
                    }
                }
                Text("Gender: ${userProfile.gender.name} · Age: ${userProfile.age} yrs")
                Text("Height: ${userProfile.heightCm.toInt()} cm · Weight: ${userProfile.weightKg} kg")
                Text("Goal: ${userProfile.goal.name} (Target: ${userProfile.dailyKcalTarget} kcal/day)")
                Text("Safety Status: ${userProfile.safetyStatus.name}")
            }
        }

        // AI Consent Setting
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(end = 8.dp))
                        Column {
                            Text("AI Photo Estimation", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text("Consent required for photo AI calls", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Switch(
                        checked = userProfile.hasConsentedToAi,
                        onCheckedChange = { granted ->
                            CoroutineScope(Dispatchers.IO).launch {
                                userPreferencesRepository.setAiConsent(granted)
                            }
                        }
                    )
                }
            }
        }

        // Reminders Section
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(end = 8.dp))
                    Text("Meal & Water Reminders", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                }

                reminders.forEach { reminder ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(reminder.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                            Text(reminder.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                        }
                        Switch(
                            checked = reminder.isEnabled,
                            onCheckedChange = { reminderRepository.toggleReminder(reminder.id) }
                        )
                    }
                }
            }
        }

        // Privacy Policy Button
        OutlinedButton(
            onClick = { showPrivacyPolicyDialog = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.PrivacyTip, contentDescription = null)
            Spacer(modifier = Modifier.height(8.dp))
            Text("View Privacy Policy")
        }

        // Export Data Button
        OutlinedButton(
            onClick = {
                val gson = GsonBuilder().setPrettyPrinting().create()
                exportJsonString = gson.toJson(userProfile)
                showExportDialog = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Download, contentDescription = null)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Export My Data (JSON)")
        }

        // Delete Account Button (Danger)
        Button(
            onClick = { showDeleteConfirm1 = true },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Delete, contentDescription = null)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Delete Account & Wipe Data")
        }
    }

    // Export Dialog
    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Exported Data (JSON)") },
            text = {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Text(
                        text = exportJsonString,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            },
            confirmButton = {
                Button(onClick = { showExportDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    // Delete Confirmation Step 1
    if (showDeleteConfirm1) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm1 = false },
            title = { Text("Delete Account?") },
            text = { Text("Are you sure you want to delete your account? All saved food logs, weight entries, and preferences will be permanently wiped.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm1 = false
                        showDeleteConfirm2 = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Proceed to Confirm")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDeleteConfirm1 = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Delete Confirmation Step 2
    if (showDeleteConfirm2) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm2 = false },
            title = { Text("Final Confirmation") },
            text = { Text("This action cannot be undone. Click 'Wipe Everything' to permanently delete your account data.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm2 = false
                        CoroutineScope(Dispatchers.IO).launch {
                            userPreferencesRepository.resetAllData()
                        }
                        onSignOut()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Wipe Everything & Exit")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDeleteConfirm2 = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Privacy Policy Dialog
    if (showPrivacyPolicyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyPolicyDialog = false },
            title = { Text("Privacy Policy Rationale") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = "Diet & Fitness App Privacy Policy (Health Connect & OWASP MASVS compliant)\n\n" +
                                "1. Data Collection & Use:\n" +
                                "We collect user height, weight, gender, age, and activity level solely to calculate daily caloric requirements using the Mifflin-St Jeor formula.\n\n" +
                                "2. Safety Gates:\n" +
                                "Automated diet plans are restricted for users under 18, pregnant/breastfeeding users, or users reporting eating disorders. Doctor approval is required for medical conditions.\n\n" +
                                "3. AI Privacy:\n" +
                                "Photo AI analysis processes food plate images only. No names, email addresses, or account identifiers are transmitted.\n\n" +
                                "4. Health Connect & Steps:\n" +
                                "Step counts are read from Health Connect with fallback to Recording API and Phone Sensor for fitness progress display.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                Button(onClick = { showPrivacyPolicyDialog = false }) {
                    Text("I Understand")
                }
            }
        )
    }
}
