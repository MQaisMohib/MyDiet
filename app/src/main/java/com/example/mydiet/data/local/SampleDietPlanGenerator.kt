package com.example.mydiet.data.local

import com.example.mydiet.data.model.MealPlanDay
import com.example.mydiet.data.model.MealPlanItem
import com.example.mydiet.data.model.MealType

object SampleDietPlanGenerator {

    private val daysOfWeek = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

    fun generateWeeklyPlan(targetKcal: Int, allergies: List<String>): List<MealPlanDay> {
        val catalog = PakistaniFoodCatalog.items.filter { item ->
            allergies.none { allergen -> item.name.contains(allergen, ignoreCase = true) }
        }

        val roti = catalog.firstOrNull { it.name.startsWith("Roti") } ?: catalog[0]
        val rice = catalog.firstOrNull { it.name.startsWith("Plain Boiled Rice") } ?: catalog[3]
        val biryani = catalog.firstOrNull { it.name.startsWith("Chicken Biryani") } ?: catalog[4]
        val daal = catalog.firstOrNull { it.name.startsWith("Yellow Daal") } ?: catalog[9]
        val karahi = catalog.firstOrNull { it.name.startsWith("Chicken Karahi") } ?: catalog[7]
        val egg = catalog.firstOrNull { it.name.startsWith("Omelette") } ?: catalog[21]
        val chai = catalog.firstOrNull { it.name.startsWith("Chai") } ?: catalog[22]
        val fruit = catalog.firstOrNull { it.name.startsWith("Fruit Chaat") } ?: catalog[28]
        val salad = catalog.firstOrNull { it.name.startsWith("Fresh Green Salad") } ?: catalog[27]

        val ratio = targetKcal.toDouble() / 1600.0

        return daysOfWeek.mapIndexed { index, dayName ->
            val bKcal = (280 * ratio).toInt()
            val lKcal = (520 * ratio).toInt()
            val dKcal = (600 * ratio).toInt()
            val sKcal = (200 * ratio).toInt()

            val meals = listOf(
                MealPlanItem(
                    mealType = MealType.BREAKFAST,
                    name = if (index % 2 == 0) "Omelette with Roti & Chai" else "Boiled Egg, Paratha & Chai",
                    portionText = "1 egg + 1 roti + 1 cup chai",
                    kcal = bKcal,
                    proteinGrams = (bKcal * 0.22 / 4).toInt(),
                    carbsGrams = (bKcal * 0.48 / 4).toInt(),
                    fatGrams = (bKcal * 0.30 / 9).toInt(),
                    alternatives = listOf(egg, chai, roti)
                ),
                MealPlanItem(
                    mealType = MealType.LUNCH,
                    name = when (index % 3) {
                        0 -> "Daal Chawal with Fresh Salad"
                        1 -> "Mix Sabzi Curry with 2 Roti"
                        else -> "Chicken Pulao with Raita"
                    },
                    portionText = "1 plate (350g)",
                    kcal = lKcal,
                    proteinGrams = (lKcal * 0.25 / 4).toInt(),
                    carbsGrams = (lKcal * 0.48 / 4).toInt(),
                    fatGrams = (lKcal * 0.27 / 9).toInt(),
                    alternatives = listOf(daal, rice, salad)
                ),
                MealPlanItem(
                    mealType = MealType.SNACK,
                    name = if (index % 2 == 0) "Fruit Chaat & Chai" else "Chana Chaat",
                    portionText = "1 bowl (150g)",
                    kcal = sKcal,
                    proteinGrams = (sKcal * 0.15 / 4).toInt(),
                    carbsGrams = (sKcal * 0.65 / 4).toInt(),
                    fatGrams = (sKcal * 0.20 / 9).toInt(),
                    alternatives = listOf(fruit, chai)
                ),
                MealPlanItem(
                    mealType = MealType.DINNER,
                    name = when (index % 3) {
                        0 -> "Chicken Karahi with 2 Roti"
                        1 -> "Chicken Biryani with Salad"
                        else -> "Aloo Palak with 2 Roti & Salad"
                    },
                    portionText = "1 bowl curry + 2 roti",
                    kcal = dKcal,
                    proteinGrams = (dKcal * 0.28 / 4).toInt(),
                    carbsGrams = (dKcal * 0.42 / 4).toInt(),
                    fatGrams = (dKcal * 0.30 / 9).toInt(),
                    alternatives = listOf(karahi, biryani, roti)
                )
            )

            MealPlanDay(
                dayNumber = index + 1,
                dayName = dayName,
                dateText = "Day ${index + 1}",
                meals = meals
            )
        }
    }
}
