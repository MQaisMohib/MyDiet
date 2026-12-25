package com.example.mydiet.domain.model

enum class Gender {
    MALE, FEMALE
}

enum class Goal {
    LOSE, MAINTAIN, GAIN
}

enum class ActivityLevel(val factor: Double, val label: String) {
    SEDENTARY(1.2, "Sedentary (Little to no exercise)"),
    LIGHT(1.375, "Light (Exercise 1-3 days/week)"),
    MODERATE(1.55, "Moderate (Exercise 3-5 days/week)"),
    ACTIVE(1.725, "Active (Exercise 6-7 days/week)"),
    VERY_ACTIVE(1.9, "Very Active (Hard exercise/physical job)")
}

enum class SafetyStatus {
    BLOCKED,
    DOCTOR_FIRST,
    ALLOWED_WITH_NOTICE
}

data class CalorieResult(
    val bmi: Double,
    val bmr: Double,
    val tdee: Double,
    val dailyKcalTarget: Int,
    val proteinGrams: Int,
    val fatGrams: Int,
    val carbsGrams: Int,
    val weeklyWeightChangeKg: Double,
    val isFloorEnforced: Boolean
)

data class SafetyCheckResult(
    val status: SafetyStatus,
    val message: String,
    val isLoseGoalDisabled: Boolean = false,
    val isTargetWeightRejected: Boolean = false
)

data class UserProfile(
    val id: String = "user_default",
    val gender: Gender = Gender.MALE,
    val age: Int = 25,
    val dateOfBirth: String = "1999-01-01",
    val heightCm: Double = 175.0,
    val weightKg: Double = 70.0,
    val targetWeightKg: Double = 65.0,
    val goal: Goal = Goal.LOSE,
    val activityLevel: ActivityLevel = ActivityLevel.SEDENTARY,
    val foodPreferences: String = "Pakistani everyday",
    val allergies: List<String> = emptyList(),
    val budgetRangePkr: String = "10,000 - 20,000 PKR / month",
    val isPregnantOrBreastfeeding: Boolean = false,
    val hasEatingDisorder: Boolean = false,
    val hasMedicalCondition: Boolean = false,
    val doctorApprovalConfirmed: Boolean = false,
    val safetyStatus: SafetyStatus = SafetyStatus.ALLOWED_WITH_NOTICE,
    val hasConsentedToAi: Boolean = false,
    val dailyKcalTarget: Int = 1609,
    val proteinGrams: Int = 101,
    val carbsGrams: Int = 181,
    val fatGrams: Int = 54
)
