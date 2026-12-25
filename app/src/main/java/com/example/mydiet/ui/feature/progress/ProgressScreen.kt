package com.example.mydiet.ui.feature.progress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.mydiet.data.local.StepRepository
import com.example.mydiet.data.local.WeightRepository
import com.example.mydiet.domain.model.UserProfile

@Composable
fun ProgressScreen(
    userProfile: UserProfile,
    stepRepository: StepRepository,
    weightRepository: WeightRepository
) {
    val stepEntries by stepRepository.stepEntries.collectAsState()
    val weightEntries by weightRepository.entries.collectAsState()

    var weightInput by remember { mutableStateOf("") }
    var warningMessage by remember { mutableStateOf<String?>(null) }
    var pendingWeightValue by remember { mutableStateOf<Double?>(null) }

    val latestWeight = weightEntries.lastOrNull()?.weightKg ?: userProfile.weightKg
    val diffKg = latestWeight - userProfile.targetWeightKg

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Progress & Steps Tracker",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
        )

        // Weight Section
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.MonitorWeight,
                        contentDescription = "Weight",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text("Weight Progress", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Current Weight", style = MaterialTheme.typography.labelMedium)
                        Text("%.1f kg".format(latestWeight), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    }
                    Column {
                        Text("Target Weight", style = MaterialTheme.typography.labelMedium)
                        Text("%.1f kg".format(userProfile.targetWeightKg), style = MaterialTheme.typography.titleLarge)
                    }
                    Column {
                        Text("Remaining", style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = if (diffKg > 0) "%.1f kg to lose".format(diffKg) else "%.1f kg".format(diffKg),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Log weight input
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = weightInput,
                        onValueChange = { weightInput = it },
                        label = { Text("New Weight (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val w = weightInput.toDoubleOrNull()
                            if (w != null && w in 20.0..300.0) {
                                val warn = weightRepository.addWeight(w)
                                if (warn != null) {
                                    pendingWeightValue = w
                                    warningMessage = warn
                                }
                                weightInput = ""
                            }
                        }
                    ) {
                        Text("Log")
                    }
                }
            }
        }

        // Weight Warning Dialog
        if (warningMessage != null) {
            AlertDialog(
                onDismissRequest = { warningMessage = null },
                title = { Text("Confirm Weight Change (>3.0 kg)") },
                text = { Text(warningMessage!!) },
                confirmButton = {
                    Button(onClick = { warningMessage = null }) {
                        Text("Confirm Entry")
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = { warningMessage = null }) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Weight History List
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Recent Weight History", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(8.dp))
                weightEntries.takeLast(5).reversed().forEach { entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(entry.loggedDate, style = MaterialTheme.typography.bodySmall)
                        Text("%.1f kg".format(entry.weightKg), style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }

        // Steps Section
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DirectionsWalk,
                        contentDescription = "Steps",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text("Daily Step History (Past 7 Days)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(end = 6.dp))
                        Text(
                            text = "Fallback order: Health Connect -> Recording API -> Phone Sensor",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                stepEntries.takeLast(7).reversed().forEach { step ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(step.dateText, style = MaterialTheme.typography.bodySmall)
                            Text("Source: ${step.source}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                        }
                        Text("%,d steps".format(step.steps), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
    }
}
