package com.example.mydiet.data.model

import java.util.UUID

enum class MealType(val displayName: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    DINNER("Dinner"),
    SNACK("Snack")
}

enum class LogSource(val label: String) {
    PHOTO_AI("Photo AI"),
    PLAN("Meal Plan"),
    MANUAL("Manual Entry")
}

data class FoodItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val portionText: String,
    val kcal: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val category: String = "Pakistani Dish",
    val isPakistaniDish: Boolean = true
)

data class FoodLogEntry(
    val id: String = UUID.randomUUID().toString(),
    val user_id: String = "user_default",
    val logDate: String, // YYYY-MM-DD
    val mealType: MealType,
    val name: String,
    val portionText: String,
    val kcal: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val source: LogSource = LogSource.MANUAL,
    val originalAiKcal: Int? = null,
    val originalAiProtein: Int? = null,
    val originalAiCarbs: Int? = null,
    val originalAiFat: Int? = null,
    val replacesId: String? = null,
    val isDeleted: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

data class MealPlanItem(
    val id: String = UUID.randomUUID().toString(),
    val mealType: MealType,
    val name: String,
    val portionText: String,
    val kcal: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val alternatives: List<FoodItem> = emptyList()
)

data class MealPlanDay(
    val dayNumber: Int,
    val dayName: String, // e.g. "Monday"
    val dateText: String,
    val meals: List<MealPlanItem>
) {
    val totalKcal: Int get() = meals.sumOf { it.kcal }
    val totalProtein: Int get() = meals.sumOf { it.proteinGrams }
    val totalCarbs: Int get() = meals.sumOf { it.carbsGrams }
    val totalFat: Int get() = meals.sumOf { it.fatGrams }
}

data class WeightLogEntry(
    val id: String = UUID.randomUUID().toString(),
    val loggedDate: String, // YYYY-MM-DD
    val weightKg: Double,
    val timestamp: Long = System.currentTimeMillis()
)

data class StepLogEntry(
    val id: String = UUID.randomUUID().toString(),
    val dateText: String, // YYYY-MM-DD
    val steps: Int,
    val source: String = "Health Connect" // Health Connect -> Recording API -> Phone Sensor
)

data class ReminderSetting(
    val id: String,
    val title: String,
    val subtitle: String,
    val timeText: String,
    val isEnabled: Boolean = true
)
