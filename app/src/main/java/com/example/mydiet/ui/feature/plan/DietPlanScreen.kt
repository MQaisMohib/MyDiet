package com.example.mydiet.ui.feature.plan

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import com.example.mydiet.data.model.MealPlanItem
import com.example.mydiet.domain.model.UserProfile
import com.example.mydiet.ui.theme.CarbsColor
import com.example.mydiet.ui.theme.FatColor
import com.example.mydiet.ui.theme.ProteinColor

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
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column {
            Text(
                text = "Diet Plan 🥗",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Weekly Pakistani Plan",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        // Day Selector Tabs
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(weeklyPlan.size) { index ->
                val day = weeklyPlan[index]
                FilterChip(
                    selected = index == selectedDayIndex,
                    onClick = { selectedDayIndex = index },
                    shape = RoundedCornerShape(14.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    label = {
                        Text(
                            text = "${day.dayName} · ${day.totalKcal} kcal",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                )
            }
        }

        // Summary Card for Selected Day
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${currentDay.dayName} Overview",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Protein: ${currentDay.totalProtein}g · Carbs: ${currentDay.totalCarbs}g · Fat: ${currentDay.totalFat}g",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Text(
                        text = "${currentDay.totalKcal} kcal",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // List of Meals for Selected Day
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(14.dp),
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
            style = MaterialTheme.typography.labelSmall,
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
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = meal.mealType.displayName,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                OutlinedButton(
                    onClick = onSwapClick,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.SwapHoriz, contentDescription = "Swap")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Swap")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = meal.name,
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = "Portion: ${meal.portionText}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${meal.kcal} kcal",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MacroPill(label = "P", value = "${meal.proteinGrams}g", color = ProteinColor)
                    MacroPill(label = "C", value = "${meal.carbsGrams}g", color = CarbsColor)
                    MacroPill(label = "F", value = "${meal.fatGrams}g", color = FatColor)
                }
            }
        }
    }
}

@Composable
fun MacroPill(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.15f)
    ) {
        Text(
            text = "$label: $value",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = color,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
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
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Swap Meal: ${currentMeal.name}",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = "Select a Pakistani dish substitute from local catalog (0 AI quota used):",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.height(320.dp)
        ) {
            items(availableSwaps) { item ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectSwap(item) }
                ) {
                    Row(
                        modifier = Modifier
                            .padding(14.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(item.name, style = MaterialTheme.typography.titleMedium)
                            Text(item.portionText, style = MaterialTheme.typography.bodySmall)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "${item.kcal} kcal",
                                style = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.primary)
                            )
                            Text(
                                "P:${item.proteinGrams}g C:${item.carbsGrams}g F:${item.fatGrams}g",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }
    }
}
