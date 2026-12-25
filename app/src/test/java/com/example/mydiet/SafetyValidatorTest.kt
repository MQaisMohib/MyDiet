package com.example.mydiet

import com.example.mydiet.domain.SafetyValidator
import com.example.mydiet.domain.model.Goal
import com.example.mydiet.domain.model.SafetyStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SafetyValidatorTest {

    @Test
    fun testAgeUnder18_Blocked() {
        val result = SafetyValidator.validate(
            age = 17,
            isPregnantOrBreastfeeding = false,
            hasEatingDisorder = false,
            hasMedicalCondition = false,
            doctorApprovalConfirmed = false,
            heightCm = 170.0,
            weightKg = 65.0,
            targetWeightKg = 60.0,
            goal = Goal.LOSE
        )
        assertEquals(SafetyStatus.BLOCKED, result.status)
    }

    @Test
    fun testPregnant_Blocked() {
        val result = SafetyValidator.validate(
            age = 25,
            isPregnantOrBreastfeeding = true,
            hasEatingDisorder = false,
            hasMedicalCondition = false,
            doctorApprovalConfirmed = false,
            heightCm = 165.0,
            weightKg = 60.0,
            targetWeightKg = 58.0,
            goal = Goal.MAINTAIN
        )
        assertEquals(SafetyStatus.BLOCKED, result.status)
    }

    @Test
    fun testUnderweight_LoseGoalDisabled() {
        // Height 160cm, Weight 45kg -> BMI 17.58 (< 18.5)
        val result = SafetyValidator.validate(
            age = 25,
            isPregnantOrBreastfeeding = false,
            hasEatingDisorder = false,
            hasMedicalCondition = false,
            doctorApprovalConfirmed = false,
            heightCm = 160.0,
            weightKg = 45.0,
            targetWeightKg = 44.0,
            goal = Goal.LOSE
        )
        assertEquals(SafetyStatus.BLOCKED, result.status)
        assertTrue(result.isLoseGoalDisabled)
    }

    @Test
    fun testTargetWeightBelowBmi18_5_Rejected() {
        // Height 160cm, Target Weight 47kg -> BMI 18.35 (< 18.5)
        val result = SafetyValidator.validate(
            age = 25,
            isPregnantOrBreastfeeding = false,
            hasEatingDisorder = false,
            hasMedicalCondition = false,
            doctorApprovalConfirmed = false,
            heightCm = 160.0,
            weightKg = 52.0,
            targetWeightKg = 47.0,
            goal = Goal.LOSE
        )
        assertEquals(SafetyStatus.BLOCKED, result.status)
        assertTrue(result.isTargetWeightRejected)
    }

    @Test
    fun testMedicalCondition_NoDoctorApproval_DoctorFirst() {
        val result = SafetyValidator.validate(
            age = 30,
            isPregnantOrBreastfeeding = false,
            hasEatingDisorder = false,
            hasMedicalCondition = true,
            doctorApprovalConfirmed = false,
            heightCm = 175.0,
            weightKg = 80.0,
            targetWeightKg = 75.0,
            goal = Goal.LOSE
        )
        assertEquals(SafetyStatus.DOCTOR_FIRST, result.status)
    }

    @Test
    fun testMedicalCondition_WithDoctorApproval_Allowed() {
        val result = SafetyValidator.validate(
            age = 30,
            isPregnantOrBreastfeeding = false,
            hasEatingDisorder = false,
            hasMedicalCondition = true,
            doctorApprovalConfirmed = true,
            heightCm = 175.0,
            weightKg = 80.0,
            targetWeightKg = 75.0,
            goal = Goal.LOSE
        )
        assertEquals(SafetyStatus.ALLOWED_WITH_NOTICE, result.status)
    }
}
