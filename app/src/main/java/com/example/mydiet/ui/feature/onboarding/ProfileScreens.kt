package com.example.mydiet.ui.feature.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.mydiet.domain.model.ActivityLevel
import com.example.mydiet.domain.model.Gender
import com.example.mydiet.domain.model.Goal
import com.example.mydiet.domain.model.UserProfile

@Composable
fun ProfileStep1Screen(
    currentProfile: UserProfile,
    onNext: (UserProfile) -> Unit,
    onBack: (() -> Unit)? = null,
    onSaveDirectly: ((UserProfile) -> Unit)? = null
) {
    var gender by remember { mutableStateOf(currentProfile.gender) }
    var ageStr by remember { mutableStateOf(currentProfile.age.toString()) }
    var heightStr by remember { mutableStateOf(currentProfile.heightCm.toInt().toString()) }
    var weightStr by remember { mutableStateOf(currentProfile.weightKg.toInt().toString()) }

    var feetStr by remember { mutableStateOf("5") }
    var inchesStr by remember { mutableStateOf("9") }
    var showFtHelper by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Step 1 of 3: Personal Details",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Tell us about yourself",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
        )

        // Gender
        Text("Gender", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = gender == Gender.MALE,
                    onClick = { gender = Gender.MALE }
                )
                Text("Male")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = gender == Gender.FEMALE,
                    onClick = { gender = Gender.FEMALE }
                )
                Text("Female")
            }
        }

        // Age
        OutlinedTextField(
            value = ageStr,
            onValueChange = { ageStr = it },
            label = { Text("Age (years)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        // Height
        OutlinedTextField(
            value = heightStr,
            onValueChange = { heightStr = it },
            label = { Text("Height (cm)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { showFtHelper = !showFtHelper },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text(if (showFtHelper) "Hide Feet/Inches Helper" else "Use Feet/Inches Converter")
        }

        if (showFtHelper) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Feet & Inches to CM Helper", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = feetStr,
                            onValueChange = { feetStr = it },
                            label = { Text("Feet") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        OutlinedTextField(
                            value = inchesStr,
                            onValueChange = { inchesStr = it },
                            label = { Text("Inches") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    }
                    Button(
                        onClick = {
                            val ft = feetStr.toDoubleOrNull() ?: 5.0
                            val inch = inchesStr.toDoubleOrNull() ?: 9.0
                            val totalCm = (ft * 12 + inch) * 2.54
                            heightStr = totalCm.toInt().toString()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Text("Apply to Height (cm)")
                    }
                }
            }
        }

        // Weight
        OutlinedTextField(
            value = weightStr,
            onValueChange = { weightStr = it },
            label = { Text("Current Weight (kg)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (onBack != null) {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.weight(1f).height(50.dp)
                ) {
                    Text("Back")
                }
            }
            if (onSaveDirectly != null) {
                OutlinedButton(
                    onClick = {
                        val age = ageStr.toIntOrNull() ?: 25
                        val height = heightStr.toDoubleOrNull() ?: 175.0
                        val weight = weightStr.toDoubleOrNull() ?: 70.0
                        onSaveDirectly(
                            currentProfile.copy(
                                gender = gender,
                                age = age,
                                heightCm = height,
                                weightKg = weight
                            )
                        )
                    },
                    modifier = Modifier.weight(1f).height(50.dp)
                ) {
                    Text("Save Changes")
                }
            }
            Button(
                onClick = {
                    val age = ageStr.toIntOrNull() ?: 25
                    val height = heightStr.toDoubleOrNull() ?: 175.0
                    val weight = weightStr.toDoubleOrNull() ?: 70.0
                    onNext(
                        currentProfile.copy(
                            gender = gender,
                            age = age,
                            heightCm = height,
                            weightKg = weight
                        )
                    )
                },
                modifier = Modifier.weight(1f).height(50.dp)
            ) {
                Text("Next")
            }
        }
    }
}

@Composable
fun ProfileStep2Screen(
    currentProfile: UserProfile,
    onNext: (UserProfile) -> Unit,
    onBack: () -> Unit,
    onSaveDirectly: ((UserProfile) -> Unit)? = null
) {
    var goal by remember { mutableStateOf(currentProfile.goal) }
    var targetWeightStr by remember { mutableStateOf(currentProfile.targetWeightKg.toInt().toString()) }
    var activityLevel by remember { mutableStateOf(currentProfile.activityLevel) }

    val heightM = currentProfile.heightCm / 100.0
    val currentBmi = currentProfile.weightKg / (heightM * heightM)
    val isUnderweight = currentBmi < 18.5

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Step 2 of 3: Goal & Activity",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Your Weight Goal",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
        )

        Text(
            text = "Current BMI: %.1f".format(currentBmi),
            style = MaterialTheme.typography.bodyMedium,
            color = if (isUnderweight) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
        )

        if (isUnderweight) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Notice: Your current BMI is below 18.5 (underweight). Weight loss goal is disabled for safety.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Column {
            Goal.values().forEach { g ->
                val isDisabled = isUnderweight && g == Goal.LOSE
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    RadioButton(
                        selected = goal == g,
                        onClick = { if (!isDisabled) goal = g },
                        enabled = !isDisabled
                    )
                    Text(
                        text = when (g) {
                            Goal.LOSE -> "Lose Weight (-400 kcal/day)"
                            Goal.MAINTAIN -> "Maintain Weight"
                            Goal.GAIN -> "Gain Weight (+350 kcal/day)"
                        },
                        color = if (isDisabled) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        OutlinedTextField(
            value = targetWeightStr,
            onValueChange = { targetWeightStr = it },
            label = { Text("Target Weight (kg)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Text("Activity Level", style = MaterialTheme.typography.labelLarge)
        Column {
            ActivityLevel.values().forEach { act ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    RadioButton(
                        selected = activityLevel == act,
                        onClick = { activityLevel = act }
                    )
                    Text(text = act.label, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onBack,
                modifier = Modifier.weight(1f).height(50.dp)
            ) {
                Text("Back")
            }
            if (onSaveDirectly != null) {
                OutlinedButton(
                    onClick = {
                        val tw = targetWeightStr.toDoubleOrNull() ?: 65.0
                        onSaveDirectly(
                            currentProfile.copy(
                                goal = if (isUnderweight && goal == Goal.LOSE) Goal.MAINTAIN else goal,
                                targetWeightKg = tw,
                                activityLevel = activityLevel
                            )
                        )
                    },
                    modifier = Modifier.weight(1f).height(50.dp)
                ) {
                    Text("Save Changes")
                }
            }
            Button(
                onClick = {
                    val tw = targetWeightStr.toDoubleOrNull() ?: 65.0
                    onNext(
                        currentProfile.copy(
                            goal = if (isUnderweight && goal == Goal.LOSE) Goal.MAINTAIN else goal,
                            targetWeightKg = tw,
                            activityLevel = activityLevel
                        )
                    )
                },
                modifier = Modifier.weight(1f).height(50.dp)
            ) {
                Text("Next")
            }
        }
    }
}

@Composable
fun ProfileStep3Screen(
    currentProfile: UserProfile,
    onNext: (UserProfile) -> Unit,
    onBack: () -> Unit,
    onSaveDirectly: ((UserProfile) -> Unit)? = null
) {
    var foodPref by remember { mutableStateOf(currentProfile.foodPreferences) }
    var budget by remember { mutableStateOf(currentProfile.budgetRangePkr) }

    val allergyOptions = listOf("Nuts", "Seafood", "Dairy", "Gluten", "Egg")
    var selectedAllergies by remember { mutableStateOf(currentProfile.allergies.toSet()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Step 3 of 3: Preferences & Budget",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Local Food Preferences",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
        )

        OutlinedTextField(
            value = foodPref,
            onValueChange = { foodPref = it },
            label = { Text("Dietary Preferences / Cuisine Hint") },
            modifier = Modifier.fillMaxWidth()
        )

        Text("Allergies / Restrictions", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            allergyOptions.forEach { allergy ->
                val isSelected = selectedAllergies.contains(allergy)
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        selectedAllergies = if (isSelected) selectedAllergies - allergy else selectedAllergies + allergy
                    },
                    label = { Text(allergy) }
                )
            }
        }

        Text("Daily / Monthly Food Budget (PKR)", style = MaterialTheme.typography.labelLarge)
        val budgetOptions = listOf("5,000 - 10,000 PKR", "10,000 - 20,000 PKR", "20,000+ PKR")
        Column {
            budgetOptions.forEach { b ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = budget == b,
                        onClick = { budget = b }
                    )
                    Text(b)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onBack,
                modifier = Modifier.weight(1f).height(50.dp)
            ) {
                Text("Back")
            }
            if (onSaveDirectly != null) {
                OutlinedButton(
                    onClick = {
                        onSaveDirectly(
                            currentProfile.copy(
                                foodPreferences = foodPref,
                                allergies = selectedAllergies.toList(),
                                budgetRangePkr = budget
                            )
                        )
                    },
                    modifier = Modifier.weight(1f).height(50.dp)
                ) {
                    Text("Save Changes")
                }
            }
            Button(
                onClick = {
                    onNext(
                        currentProfile.copy(
                            foodPreferences = foodPref,
                            allergies = selectedAllergies.toList(),
                            budgetRangePkr = budget
                        )
                    )
                },
                modifier = Modifier.weight(1f).height(50.dp)
            ) {
                Text("Next")
            }
        }
    }
}
