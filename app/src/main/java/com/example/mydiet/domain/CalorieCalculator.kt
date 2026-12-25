package com.example.mydiet.domain

import com.example.mydiet.domain.model.ActivityLevel
import com.example.mydiet.domain.model.CalorieResult
import com.example.mydiet.domain.model.Gender
import com.example.mydiet.domain.model.Goal
import java.math.BigDecimal
import java.math.RoundingMode

object CalorieCalculator {

    fun calculate(
        gender: Gender,
        age: Int,
        heightCm: Double,
        weightKg: Double,
        activityLevel: ActivityLevel,
        goal: Goal
    ): CalorieResult {
        val heightMeters = heightCm / 100.0
        val bmi = weightKg / (heightMeters * heightMeters)

        val bmr = if (gender == Gender.MALE) {
            10.0 * weightKg + 6.25 * heightCm - 5.0 * age + 5.0
        } else {
            10.0 * weightKg + 6.25 * heightCm - 5.0 * age - 161.0
        }

        val tdee = bmr * activityLevel.factor

        val rawTarget = when (goal) {
            Goal.LOSE -> tdee - 400.0
            Goal.MAINTAIN -> tdee
            Goal.GAIN -> tdee + 350.0
        }

        val floor = if (gender == Gender.FEMALE) 1200.0 else 1500.0
        val isFloorEnforced = rawTarget < floor
        val finalTargetRaw = if (isFloorEnforced) floor else rawTarget

        val dailyKcalTarget = roundHalfUp(finalTargetRaw)

        val proteinKcal = dailyKcalTarget * 0.25
        val fatKcal = dailyKcalTarget * 0.30
        val carbsKcal = dailyKcalTarget * 0.45

        val proteinGrams = roundHalfUp(proteinKcal / 4.0)
        val fatGrams = roundHalfUp(fatKcal / 9.0)
        val carbsGrams = roundHalfUp(carbsKcal / 4.0)

        val weeklyWeightChangeKg = when (goal) {
            Goal.LOSE -> -0.36
            Goal.MAINTAIN -> 0.0
            Goal.GAIN -> 0.32
        }

        return CalorieResult(
            bmi = bmi,
            bmr = bmr,
            tdee = tdee,
            dailyKcalTarget = dailyKcalTarget,
            proteinGrams = proteinGrams,
            fatGrams = fatGrams,
            carbsGrams = carbsGrams,
            weeklyWeightChangeKg = weeklyWeightChangeKg,
            isFloorEnforced = isFloorEnforced
        )
    }

    private fun roundHalfUp(value: Double): Int {
        return BigDecimal(value).setScale(0, RoundingMode.HALF_UP).toInt()
    }
}
