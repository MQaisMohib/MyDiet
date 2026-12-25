package com.example.mydiet.domain

import com.example.mydiet.domain.model.Goal
import com.example.mydiet.domain.model.SafetyCheckResult
import com.example.mydiet.domain.model.SafetyStatus

object SafetyValidator {

    fun validate(
        age: Int,
        isPregnantOrBreastfeeding: Boolean,
        hasEatingDisorder: Boolean,
        hasMedicalCondition: Boolean,
        doctorApprovalConfirmed: Boolean,
        heightCm: Double,
        weightKg: Double,
        targetWeightKg: Double,
        goal: Goal
    ): SafetyCheckResult {
        if (age < 18) {
            return SafetyCheckResult(
                status = SafetyStatus.BLOCKED,
                message = "The app cannot provide a diet plan for users under 18 years old. Please consult a doctor or healthcare professional."
            )
        }

        if (isPregnantOrBreastfeeding) {
            return SafetyCheckResult(
                status = SafetyStatus.BLOCKED,
                message = "The app cannot provide a diet plan during pregnancy or breastfeeding. Please seek medical guidance."
            )
        }

        if (hasEatingDisorder) {
            return SafetyCheckResult(
                status = SafetyStatus.BLOCKED,
                message = "For safety, the app cannot generate a weight management plan if an eating disorder is reported. Please consult a qualified doctor or support services."
            )
        }

        val heightMeters = heightCm / 100.0
        val currentBmi = weightKg / (heightMeters * heightMeters)
        val targetBmi = targetWeightKg / (heightMeters * heightMeters)

        val isLoseGoalDisabled = currentBmi < 18.5 && goal == Goal.LOSE
        if (isLoseGoalDisabled) {
            return SafetyCheckResult(
                status = SafetyStatus.BLOCKED,
                message = "Weight loss goal is disabled because your current BMI ($currentBmi) is below 18.5 (underweight).",
                isLoseGoalDisabled = true
            )
        }

        val isTargetWeightRejected = targetBmi < 18.5
        if (isTargetWeightRejected) {
            return SafetyCheckResult(
                status = SafetyStatus.BLOCKED,
                message = "Target weight is rejected because it results in a BMI ($targetBmi) below 18.5.",
                isTargetWeightRejected = true
            )
        }

        if (hasMedicalCondition && !doctorApprovalConfirmed) {
            return SafetyCheckResult(
                status = SafetyStatus.DOCTOR_FIRST,
                message = "Medical condition reported. Please confirm doctor's approval before starting a diet plan."
            )
        }

        return SafetyCheckResult(
            status = SafetyStatus.ALLOWED_WITH_NOTICE,
            message = "Estimates only. Not medical advice."
        )
    }
}
