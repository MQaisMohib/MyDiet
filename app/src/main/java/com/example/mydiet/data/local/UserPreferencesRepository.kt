package com.example.mydiet.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.mydiet.domain.model.ActivityLevel
import com.example.mydiet.domain.model.Gender
import com.example.mydiet.domain.model.Goal
import com.example.mydiet.domain.model.SafetyStatus
import com.example.mydiet.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_preferences")

class UserPreferencesRepository(private val context: Context) {

    companion object {
        val KEY_IS_ONBOARDED = booleanPreferencesKey("is_onboarded")
        val KEY_GENDER = stringPreferencesKey("gender")
        val KEY_AGE = intPreferencesKey("age")
        val KEY_DOB = stringPreferencesKey("dob")
        val KEY_HEIGHT = doublePreferencesKey("height_cm")
        val KEY_WEIGHT = doublePreferencesKey("weight_kg")
        val KEY_TARGET_WEIGHT = doublePreferencesKey("target_weight_kg")
        val KEY_GOAL = stringPreferencesKey("goal")
        val KEY_ACTIVITY = stringPreferencesKey("activity_level")
        val KEY_FOOD_PREF = stringPreferencesKey("food_preferences")
        val KEY_BUDGET = stringPreferencesKey("budget_pkr")
        val KEY_PREGNANT = booleanPreferencesKey("is_pregnant")
        val KEY_EATING_DISORDER = booleanPreferencesKey("has_eating_disorder")
        val KEY_MEDICAL_CONDITION = booleanPreferencesKey("has_medical_condition")
        val KEY_DOCTOR_CONFIRMED = booleanPreferencesKey("doctor_approval_confirmed")
        val KEY_SAFETY_STATUS = stringPreferencesKey("safety_status")
        val KEY_AI_CONSENT = booleanPreferencesKey("has_consented_to_ai")
        val KEY_KCAL_TARGET = intPreferencesKey("daily_kcal_target")
        val KEY_PROTEIN_GRAMS = intPreferencesKey("protein_grams")
        val KEY_CARBS_GRAMS = intPreferencesKey("carbs_grams")
        val KEY_FAT_GRAMS = intPreferencesKey("fat_grams")
    }

    val userProfileFlow: Flow<UserProfile> = context.dataStore.data.map { prefs ->
        val genderStr = prefs[KEY_GENDER] ?: Gender.MALE.name
        val goalStr = prefs[KEY_GOAL] ?: Goal.LOSE.name
        val actStr = prefs[KEY_ACTIVITY] ?: ActivityLevel.SEDENTARY.name
        val safetyStr = prefs[KEY_SAFETY_STATUS] ?: SafetyStatus.ALLOWED_WITH_NOTICE.name

        UserProfile(
            gender = runCatching { Gender.valueOf(genderStr) }.getOrDefault(Gender.MALE),
            age = prefs[KEY_AGE] ?: 25,
            dateOfBirth = prefs[KEY_DOB] ?: "1999-01-01",
            heightCm = prefs[KEY_HEIGHT] ?: 175.0,
            weightKg = prefs[KEY_WEIGHT] ?: 70.0,
            targetWeightKg = prefs[KEY_TARGET_WEIGHT] ?: 65.0,
            goal = runCatching { Goal.valueOf(goalStr) }.getOrDefault(Goal.LOSE),
            activityLevel = runCatching { ActivityLevel.valueOf(actStr) }.getOrDefault(ActivityLevel.SEDENTARY),
            foodPreferences = prefs[KEY_FOOD_PREF] ?: "Pakistani everyday",
            budgetRangePkr = prefs[KEY_BUDGET] ?: "10,000 - 20,000 PKR",
            isPregnantOrBreastfeeding = prefs[KEY_PREGNANT] ?: false,
            hasEatingDisorder = prefs[KEY_EATING_DISORDER] ?: false,
            hasMedicalCondition = prefs[KEY_MEDICAL_CONDITION] ?: false,
            doctorApprovalConfirmed = prefs[KEY_DOCTOR_CONFIRMED] ?: false,
            safetyStatus = runCatching { SafetyStatus.valueOf(safetyStr) }.getOrDefault(SafetyStatus.ALLOWED_WITH_NOTICE),
            hasConsentedToAi = prefs[KEY_AI_CONSENT] ?: false,
            dailyKcalTarget = prefs[KEY_KCAL_TARGET] ?: 1609,
            proteinGrams = prefs[KEY_PROTEIN_GRAMS] ?: 101,
            carbsGrams = prefs[KEY_CARBS_GRAMS] ?: 181,
            fatGrams = prefs[KEY_FAT_GRAMS] ?: 54
        )
    }

    val isOnboardedFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_IS_ONBOARDED] ?: false
    }

    private val supabaseClient = com.example.mydiet.data.remote.SupabaseApiClient()

    suspend fun saveProfile(profile: UserProfile, isOnboarded: Boolean = true) {
        context.dataStore.edit { prefs ->
            prefs[KEY_IS_ONBOARDED] = isOnboarded
            prefs[KEY_GENDER] = profile.gender.name
            prefs[KEY_AGE] = profile.age
            prefs[KEY_DOB] = profile.dateOfBirth
            prefs[KEY_HEIGHT] = profile.heightCm
            prefs[KEY_WEIGHT] = profile.weightKg
            prefs[KEY_TARGET_WEIGHT] = profile.targetWeightKg
            prefs[KEY_GOAL] = profile.goal.name
            prefs[KEY_ACTIVITY] = profile.activityLevel.name
            prefs[KEY_FOOD_PREF] = profile.foodPreferences
            prefs[KEY_BUDGET] = profile.budgetRangePkr
            prefs[KEY_PREGNANT] = profile.isPregnantOrBreastfeeding
            prefs[KEY_EATING_DISORDER] = profile.hasEatingDisorder
            prefs[KEY_MEDICAL_CONDITION] = profile.hasMedicalCondition
            prefs[KEY_DOCTOR_CONFIRMED] = profile.doctorApprovalConfirmed
            prefs[KEY_SAFETY_STATUS] = profile.safetyStatus.name
            prefs[KEY_AI_CONSENT] = profile.hasConsentedToAi
            prefs[KEY_KCAL_TARGET] = profile.dailyKcalTarget
            prefs[KEY_PROTEIN_GRAMS] = profile.proteinGrams
            prefs[KEY_CARBS_GRAMS] = profile.carbsGrams
            prefs[KEY_FAT_GRAMS] = profile.fatGrams
        }
        runCatching {
            supabaseClient.insertRow("user_profiles", profile)
        }
    }

    suspend fun setAiConsent(granted: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_AI_CONSENT] = granted
        }
    }

    suspend fun resetAllData() {
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
