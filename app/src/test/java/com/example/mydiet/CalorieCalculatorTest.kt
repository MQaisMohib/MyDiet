package com.example.mydiet

import com.example.mydiet.domain.CalorieCalculator
import com.example.mydiet.domain.model.ActivityLevel
import com.example.mydiet.domain.model.Gender
import com.example.mydiet.domain.model.Goal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalorieCalculatorTest {

    @Test
    fun testGoldenCase1_Man25_Lose() {
        // Man, 25y, 175cm, 70kg, sedentary, lose
        // BMR: 1673.75, TDEE: 2008.5, Target: 1608.5 -> 1609 kcal
        // Macros: Protein 101g, Fat 54g, Carbs 181g
        val result = CalorieCalculator.calculate(
            gender = Gender.MALE,
            age = 25,
            heightCm = 175.0,
            weightKg = 70.0,
            activityLevel = ActivityLevel.SEDENTARY,
            goal = Goal.LOSE
        )

        assertEquals(1673.75, result.bmr, 0.01)
        assertEquals(2008.5, result.tdee, 0.01)
        assertEquals(1609, result.dailyKcalTarget)
        assertEquals(101, result.proteinGrams)
        assertEquals(54, result.fatGrams)
        assertEquals(181, result.carbsGrams)
    }

    @Test
    fun testGoldenCase2_Woman30_Lose_FloorEnforced() {
        // Woman, 30y, 160cm, 60kg, sedentary, lose
        // BMR: 1289, TDEE: 1546.8, Raw Target: 1146.8 -> Floor 1200 kcal
        val result = CalorieCalculator.calculate(
            gender = Gender.FEMALE,
            age = 30,
            heightCm = 160.0,
            weightKg = 60.0,
            activityLevel = ActivityLevel.SEDENTARY,
            goal = Goal.LOSE
        )

        assertEquals(1289.0, result.bmr, 0.01)
        assertEquals(1546.8, result.tdee, 0.01)
        assertTrue(result.isFloorEnforced)
        assertEquals(1200, result.dailyKcalTarget)
    }

    @Test
    fun testGoldenCase3_Man25_Gain() {
        // Man, 25y, 175cm, 70kg, sedentary, gain (+350) -> 2358.5 -> 2359 kcal
        val result = CalorieCalculator.calculate(
            gender = Gender.MALE,
            age = 25,
            heightCm = 175.0,
            weightKg = 70.0,
            activityLevel = ActivityLevel.SEDENTARY,
            goal = Goal.GAIN
        )

        assertEquals(2359, result.dailyKcalTarget)
    }

    @Test
    fun testGoldenCase4_Man25_Maintain() {
        // Man, 25y, 175cm, 70kg, sedentary, maintain (2008.5 -> 2009 kcal)
        val result = CalorieCalculator.calculate(
            gender = Gender.MALE,
            age = 25,
            heightCm = 175.0,
            weightKg = 70.0,
            activityLevel = ActivityLevel.SEDENTARY,
            goal = Goal.MAINTAIN
        )

        assertEquals(2009, result.dailyKcalTarget)
    }

    @Test
    fun testGoldenCase5_Woman30_Maintain() {
        // Woman, 30y, 160cm, 60kg, sedentary, maintain (1546.8 -> 1547 kcal)
        val result = CalorieCalculator.calculate(
            gender = Gender.FEMALE,
            age = 30,
            heightCm = 160.0,
            weightKg = 60.0,
            activityLevel = ActivityLevel.SEDENTARY,
            goal = Goal.MAINTAIN
        )

        assertEquals(1547, result.dailyKcalTarget)
    }

    @Test
    fun testGoldenCase6_Woman30_Gain() {
        // Woman, 30y, 160cm, 60kg, sedentary, gain (1546.8 + 350 = 1896.8 -> 1897 kcal)
        val result = CalorieCalculator.calculate(
            gender = Gender.FEMALE,
            age = 30,
            heightCm = 160.0,
            weightKg = 60.0,
            activityLevel = ActivityLevel.SEDENTARY,
            goal = Goal.GAIN
        )

        assertEquals(1897, result.dailyKcalTarget)
    }
}
