package com.example.mydiet.ui.feature.plan

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mydiet.data.local.PakistaniFoodCatalog
import com.example.mydiet.data.local.SampleDietPlanGenerator
import com.example.mydiet.data.model.FoodItem
import com.example.mydiet.data.model.MealPlanDay
import com.example.mydiet.data.model.MealPlanItem
import com.example.mydiet.domain.model.UserProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DietPlanScreen(
    userProfile: UserProfile
) {
    var weeklyPlan by remember {
        mutableStateOf(SampleDietPlanGenerator.generateWeeklyPlan(userProfile.dailyKcalTarget, userProfile.allergies))
    }
    var selectedDayIndex by remember { mutableIntStateOf(0) }

    val currentDay = weeklyPlan.getOrNull(selectedDayIndex) ?: weeklyPlan[0]

    var selectedMealForSwap by remember { mutableStateOf<MealPlanItem?>(null) }
    val sheetState = rememberModalBottomSheetState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Weekly Pakistani Diet Plan",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
        )

        // Day Selector Tabs
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(weeklyPlan.size) { index ->
                val day = weeklyPlan[index]
                FilterChip(
                    selected = index == selectedDayIndex,
                    onClick = { selectedDayIndex = index },
                    label = { Text("${day.dayName} (${day.totalKcal} kcal)") }
                )
            }
        }

        // Summary Card for Selected Day
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${currentDay.dayName} Summary",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Protein: ${currentDay.totalProtein}g · Carbs: ${currentDay.totalCarbs}g · Fat: ${currentDay.totalFat}g",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Text(
                    text = "${currentDay.totalKcal} kcal",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }

        // List of Meals for Selected Day
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(currentDay.meals) { meal ->
                MealCard(
                    meal = meal,
                    onSwapClick = { selectedMealForSwap = meal }
                )
            }
        }

        Text(
            text = "Opening plan or swapping meals uses local food list and never consumes AI quota.\nEstimates only. Not medical advice.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.outline,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }

    // Meal Swap Modal Bottom Sheet
    if (selectedMealForSwap != null) {
        ModalBottomSheet(
            onDismissRequest = { selectedMealForSwap = null },
            sheetState = sheetState
        ) {
            MealSwapSheetContent(
                currentMeal = selectedMealForSwap!!,
                onSelectSwap = { newItem ->
                    val updatedMeals = currentDay.meals.map { m ->
                        if (m.id == selectedMealForSwap!!.id) {
                            m.copy(
                                name = newItem.name,
                                portionText = newItem.portionText,
                                kcal = newItem.kcal,
                                proteinGrams = newItem.proteinGrams,
                                carbsGrams = newItem.carbsGrams,
                                fatGrams = newItem.fatGrams
                            )
                        } else {
                            m
                        }
                    }
                    val updatedPlan = weeklyPlan.toMutableList()
                    updatedPlan[selectedDayIndex] = currentDay.copy(meals = updatedMeals)
                    weeklyPlan = updatedPlan
                    selectedMealForSwap = null
                }
            )
        }
    }
}

@Composable
fun MealCard(
    meal: MealPlanItem,
    onSwapClick: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = meal.mealType.displayName,
                    style = MaterialTheme.typography.labelLarge.copy(color = MaterialTheme.colorScheme.primary)
                )
                OutlinedButton(onClick = onSwapClick) {
                    Icon(imageVector = Icons.Default.SwapHoriz, contentDescription = "Swap")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Swap Meal")
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = meal.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            Text(
                text = "Portion: ${meal.portionText}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${meal.kcal} kcal",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                Text(
                    text = "P: ${meal.proteinGrams}g | C: ${meal.carbsGrams}g | F: ${meal.fatGrams}g",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun MealSwapSheetContent(
    currentMeal: MealPlanItem,
    onSelectSwap: (FoodItem) -> Unit
) {
    val availableSwaps = PakistaniFoodCatalog.items.take(12)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Swap Meal: ${currentMeal.name}",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        )
        Text(
            text = "Select a Pakistani dish substitute from local catalog (0 AI quota used):",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.height(300.dp)
        ) {
            items(availableSwaps) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectSwap(item) }
                ) {
                    Row(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(item.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text(item.portionText, style = MaterialTheme.typography.bodySmall)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("${item.kcal} kcal", style = MaterialTheme.typography.titleSmall.copy(color = MaterialTheme.colorScheme.primary))
                            Text("P:${item.proteinGrams}g C:${item.carbsGrams}g F:${item.fatGrams}g", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
