package com.example.mydiet.ui.feature.foodlog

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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.mydiet.data.local.FoodLogRepository
import com.example.mydiet.data.local.PakistaniFoodCatalog
import com.example.mydiet.data.model.FoodItem
import com.example.mydiet.data.model.FoodLogEntry
import com.example.mydiet.data.model.LogSource
import com.example.mydiet.data.model.MealType
import com.example.mydiet.domain.model.UserProfile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogFoodScreen(
    userProfile: UserProfile,
    foodLogRepository: FoodLogRepository
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) } // 0: Photo AI, 1: Manual Search, 2: Diary
    val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Food Logging",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
        )

        TabRow(selectedTabIndex = selectedTabIndex) {
            Tab(selected = selectedTabIndex == 0, onClick = { selectedTabIndex = 0 }) {
                Text("Photo AI", modifier = Modifier.padding(12.dp))
            }
            Tab(selected = selectedTabIndex == 1, onClick = { selectedTabIndex = 1 }) {
                Text("Manual Search", modifier = Modifier.padding(12.dp))
            }
            Tab(selected = selectedTabIndex == 2, onClick = { selectedTabIndex = 2 }) {
                Text("Food Diary", modifier = Modifier.padding(12.dp))
            }
        }

        when (selectedTabIndex) {
            0 -> PhotoAiLoggingSection(
                hasConsent = userProfile.hasConsentedToAi,
                onSaveLog = { foodLogRepository.addLog(it) }
            )
            1 -> ManualFoodSearchSection(
                onAddLog = { foodLogRepository.addLog(it) }
            )
            2 -> FoodDiarySection(
                todayStr = todayStr,
                foodLogRepository = foodLogRepository
            )
        }
    }
}

@Composable
fun PhotoAiLoggingSection(
    hasConsent: Boolean,
    onSaveLog: (FoodLogEntry) -> Unit
) {
    var isAnalyzing by remember { mutableStateOf(false) }
    var detectedEntry by remember { mutableStateOf<FoodLogEntry?>(null) }

    var editName by remember { mutableStateOf("") }
    var editPortion by remember { mutableStateOf("") }
    var editKcal by remember { mutableStateOf("") }
    var editProtein by remember { mutableStateOf("") }
    var editCarbs by remember { mutableStateOf("") }
    var editFat by remember { mutableStateOf("") }
    var selectedMealType by remember { mutableStateOf(MealType.LUNCH) }

    val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (!hasConsent) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "AI Consent Required",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Text(
                        text = "You currently have AI features turned off. Go to Settings to grant consent for photo AI analysis, or use Manual Search tab.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        } else {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = "Camera",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(8.dp)
                    )
                    Text("Capture or Select Food Plate Photo", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Only food plates are analyzed (max 1MB JPEG, no faces/names sent).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = {
                                isAnalyzing = true
                                // Simulate AI analysis callback
                                detectedEntry = FoodLogEntry(
                                    logDate = todayStr,
                                    mealType = MealType.LUNCH,
                                    name = "Chicken Biryani",
                                    portionText = "1 plate (300g)",
                                    kcal = 480,
                                    proteinGrams = 26,
                                    carbsGrams = 58,
                                    fatGrams = 16,
                                    source = LogSource.PHOTO_AI,
                                    originalAiKcal = 510,
                                    originalAiProtein = 28,
                                    originalAiCarbs = 62,
                                    originalAiFat = 18
                                )
                                editName = "Chicken Biryani"
                                editPortion = "1 plate (300g)"
                                editKcal = "480"
                                editProtein = "26"
                                editCarbs = "58"
                                editFat = "16"
                                isAnalyzing = false
                            }
                        ) {
                            Text("Take Photo")
                        }

                        OutlinedButton(
                            onClick = {
                                isAnalyzing = true
                                detectedEntry = FoodLogEntry(
                                    logDate = todayStr,
                                    mealType = MealType.DINNER,
                                    name = "Yellow Daal & 2 Roti",
                                    portionText = "1 bowl daal + 2 roti",
                                    kcal = 420,
                                    proteinGrams = 17,
                                    carbsGrams = 77,
                                    fatGrams = 6,
                                    source = LogSource.PHOTO_AI,
                                    originalAiKcal = 430,
                                    originalAiProtein = 18,
                                    originalAiCarbs = 78,
                                    originalAiFat = 7
                                )
                                editName = "Yellow Daal & 2 Roti"
                                editPortion = "1 bowl daal + 2 roti"
                                editKcal = "420"
                                editProtein = "17"
                                editCarbs = "77"
                                editFat = "6"
                                isAnalyzing = false
                            }
                        ) {
                            Text("Pick from Gallery")
                        }
                    }
                }
            }

            if (isAnalyzing) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }

            // Photo Review & Edit Screen
            if (detectedEntry != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "AI Analysis Review & Edit",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        Text(
                            text = "Original AI Estimate: ${detectedEntry!!.originalAiKcal} kcal (P:${detectedEntry!!.originalAiProtein}g C:${detectedEntry!!.originalAiCarbs}g F:${detectedEntry!!.originalAiFat}g)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Text("Meal Type:", style = MaterialTheme.typography.labelMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MealType.values().forEach { mt ->
                                FilterChip(
                                    selected = selectedMealType == mt,
                                    onClick = { selectedMealType = mt },
                                    label = { Text(mt.displayName) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { Text("Dish Name") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = editPortion,
                            onValueChange = { editPortion = it },
                            label = { Text("Portion Size") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = editKcal,
                                onValueChange = { editKcal = it },
                                label = { Text("Calories") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = editProtein,
                                onValueChange = { editProtein = it },
                                label = { Text("Protein (g)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = editCarbs,
                                onValueChange = { editCarbs = it },
                                label = { Text("Carbs (g)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = editFat,
                                onValueChange = { editFat = it },
                                label = { Text("Fat (g)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Button(
                            onClick = {
                                val log = FoodLogEntry(
                                    logDate = todayStr,
                                    mealType = selectedMealType,
                                    name = editName,
                                    portionText = editPortion,
                                    kcal = editKcal.toIntOrNull() ?: 400,
                                    proteinGrams = editProtein.toIntOrNull() ?: 20,
                                    carbsGrams = editCarbs.toIntOrNull() ?: 40,
                                    fatGrams = editFat.toIntOrNull() ?: 15,
                                    source = LogSource.PHOTO_AI,
                                    originalAiKcal = detectedEntry!!.originalAiKcal,
                                    originalAiProtein = detectedEntry!!.originalAiProtein,
                                    originalAiCarbs = detectedEntry!!.originalAiCarbs,
                                    originalAiFat = detectedEntry!!.originalAiFat
                                )
                                onSaveLog(log)
                                detectedEntry = null
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Confirm & Save Meal Log")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ManualFoodSearchSection(
    onAddLog: (FoodLogEntry) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedMealType by remember { mutableStateOf(MealType.LUNCH) }
    val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    val filteredItems = PakistaniFoodCatalog.search(searchQuery)

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            label = { Text("Search 30+ Pakistani Dishes") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MealType.values().forEach { mt ->
                FilterChip(
                    selected = selectedMealType == mt,
                    onClick = { selectedMealType = mt },
                    label = { Text(mt.displayName) }
                )
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filteredItems) { food ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(food.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text(food.portionText, style = MaterialTheme.typography.bodySmall)
                            Text("P:${food.proteinGrams}g C:${food.carbsGrams}g F:${food.fatGrams}g", style = MaterialTheme.typography.bodySmall)
                        }

                        Button(
                            onClick = {
                                val log = FoodLogEntry(
                                    logDate = todayStr,
                                    mealType = selectedMealType,
                                    name = food.name,
                                    portionText = food.portionText,
                                    kcal = food.kcal,
                                    proteinGrams = food.proteinGrams,
                                    carbsGrams = food.carbsGrams,
                                    fatGrams = food.fatGrams,
                                    source = LogSource.MANUAL
                                )
                                onAddLog(log)
                            }
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Text("${food.kcal} kcal")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FoodDiarySection(
    todayStr: String,
    foodLogRepository: FoodLogRepository
) {
    val logs by foodLogRepository.logs.collectAsState()
    val activeLogs = logs.filter { !it.isDeleted }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        Text("Logged Meals ($todayStr)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))

        if (activeLogs.isEmpty()) {
            Text("No food logged yet today.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(activeLogs) { log ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${log.mealType.displayName}: ${log.name}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Text("Portion: ${log.portionText} · Source: ${log.source.label}", style = MaterialTheme.typography.bodySmall)
                                Text("${log.kcal} kcal (P:${log.proteinGrams}g C:${log.carbsGrams}g F:${log.fatGrams}g)", style = MaterialTheme.typography.bodySmall)
                            }

                            IconButton(onClick = { foodLogRepository.deleteLog(log.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Log", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}
