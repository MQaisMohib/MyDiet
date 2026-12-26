package com.example.mydiet.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mydiet.data.local.FoodLogRepository
import com.example.mydiet.data.local.ReminderRepository
import com.example.mydiet.data.local.StepRepository
import com.example.mydiet.data.local.UserPreferencesRepository
import com.example.mydiet.data.local.WeightRepository
import com.example.mydiet.domain.CalorieCalculator
import com.example.mydiet.domain.model.SafetyStatus
import com.example.mydiet.domain.model.UserProfile
import com.example.mydiet.ui.feature.main.MainContainerScreen
import com.example.mydiet.ui.feature.onboarding.AiConsentScreen
import com.example.mydiet.ui.feature.onboarding.DailyTargetScreen
import com.example.mydiet.ui.feature.onboarding.HealthSafetyScreen
import com.example.mydiet.ui.feature.onboarding.ProfileStep1Screen
import com.example.mydiet.ui.feature.onboarding.ProfileStep2Screen
import com.example.mydiet.ui.feature.onboarding.ProfileStep3Screen
import com.example.mydiet.ui.feature.onboarding.SafetyResultScreen
import com.example.mydiet.ui.feature.auth.AuthScreen
import com.example.mydiet.ui.feature.onboarding.WelcomeScreen
import kotlinx.coroutines.launch

@Composable
fun DietNavGraph(
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val userPreferencesRepository = remember { UserPreferencesRepository(context) }
    val foodLogRepository = remember { FoodLogRepository() }
    val stepRepository = remember { StepRepository() }
    val weightRepository = remember { WeightRepository() }
    val reminderRepository = remember { ReminderRepository() }

    val savedProfile by userPreferencesRepository.userProfileFlow.collectAsState(initial = UserProfile())
    val isOnboarded by userPreferencesRepository.isOnboardedFlow.collectAsState(initial = false)

    var editingProfile by remember(savedProfile) { mutableStateOf(savedProfile) }

    val startDestination = if (isOnboarded && savedProfile.safetyStatus != SafetyStatus.BLOCKED) {
        Screen.MainContainer.route
    } else {
        Screen.Welcome.route
    }

    val saveAndReturn: (UserProfile) -> Unit = { updated ->
        editingProfile = updated
        val calRes = CalorieCalculator.calculate(
            gender = updated.gender,
            age = updated.age,
            heightCm = updated.heightCm,
            weightKg = updated.weightKg,
            activityLevel = updated.activityLevel,
            goal = updated.goal
        )
        val finalProfile = updated.copy(
            dailyKcalTarget = calRes.dailyKcalTarget,
            proteinGrams = calRes.proteinGrams,
            carbsGrams = calRes.carbsGrams,
            fatGrams = calRes.fatGrams
        )
        scope.launch {
            userPreferencesRepository.saveProfile(finalProfile, isOnboarded = true)
        }
        navController.popBackStack(Screen.MainContainer.route, inclusive = false)
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Welcome.route) {
            AuthScreen(
                onAuthSuccess = { isNewUser ->
                    if (isNewUser) {
                        navController.navigate(Screen.ProfileStep1.route)
                    } else {
                        navController.navigate(Screen.MainContainer.route) {
                            popUpTo(Screen.Welcome.route) { inclusive = true }
                        }
                    }
                },
                onGuestDemo = {
                    navController.navigate(Screen.ProfileStep1.route)
                }
            )
        }

        composable(Screen.ProfileStep1.route) {
            ProfileStep1Screen(
                currentProfile = editingProfile,
                onNext = { updated ->
                    editingProfile = updated
                    navController.navigate(Screen.ProfileStep2.route)
                },
                onBack = { navController.popBackStack() },
                onSaveDirectly = if (isOnboarded) saveAndReturn else null
            )
        }

        composable(Screen.ProfileStep2.route) {
            ProfileStep2Screen(
                currentProfile = editingProfile,
                onNext = { updated ->
                    editingProfile = updated
                    navController.navigate(Screen.ProfileStep3.route)
                },
                onBack = { navController.popBackStack() },
                onSaveDirectly = if (isOnboarded) saveAndReturn else null
            )
        }

        composable(Screen.ProfileStep3.route) {
            ProfileStep3Screen(
                currentProfile = editingProfile,
                onNext = { updated ->
                    editingProfile = updated
                    navController.navigate(Screen.HealthSafety.route)
                },
                onBack = { navController.popBackStack() },
                onSaveDirectly = if (isOnboarded) saveAndReturn else null
            )
        }

        composable(Screen.HealthSafety.route) {
            HealthSafetyScreen(
                currentProfile = editingProfile,
                onNext = { updated ->
                    editingProfile = updated
                    navController.navigate(Screen.SafetyResult.route)
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.SafetyResult.route) {
            SafetyResultScreen(
                userProfile = editingProfile,
                onProceedToTarget = {
                    navController.navigate(Screen.DailyTarget.route)
                },
                onEditProfile = {
                    navController.navigate(Screen.ProfileStep1.route) {
                        popUpTo(Screen.Welcome.route)
                    }
                },
                onConfirmDoctorApproval = {
                    val updated = editingProfile.copy(
                        doctorApprovalConfirmed = true,
                        safetyStatus = SafetyStatus.ALLOWED_WITH_NOTICE
                    )
                    editingProfile = updated
                    navController.navigate(Screen.DailyTarget.route)
                }
            )
        }

        composable(Screen.DailyTarget.route) {
            // Calculate final targets
            val calRes = CalorieCalculator.calculate(
                gender = editingProfile.gender,
                age = editingProfile.age,
                heightCm = editingProfile.heightCm,
                weightKg = editingProfile.weightKg,
                activityLevel = editingProfile.activityLevel,
                goal = editingProfile.goal
            )

            val updatedProfile = editingProfile.copy(
                dailyKcalTarget = calRes.dailyKcalTarget,
                proteinGrams = calRes.proteinGrams,
                carbsGrams = calRes.carbsGrams,
                fatGrams = calRes.fatGrams
            )

            DailyTargetScreen(
                userProfile = updatedProfile,
                onNext = {
                    editingProfile = updatedProfile
                    navController.navigate(Screen.AiConsent.route)
                }
            )
        }

        composable(Screen.AiConsent.route) {
            AiConsentScreen(
                onAcceptConsent = {
                    val finalProfile = editingProfile.copy(hasConsentedToAi = true)
                    scope.launch {
                        userPreferencesRepository.saveProfile(finalProfile, isOnboarded = true)
                    }
                    navController.navigate(Screen.MainContainer.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                },
                onSkipConsent = {
                    val finalProfile = editingProfile.copy(hasConsentedToAi = false)
                    scope.launch {
                        userPreferencesRepository.saveProfile(finalProfile, isOnboarded = true)
                    }
                    navController.navigate(Screen.MainContainer.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.MainContainer.route) {
            MainContainerScreen(
                userProfile = savedProfile,
                userPreferencesRepository = userPreferencesRepository,
                foodLogRepository = foodLogRepository,
                stepRepository = stepRepository,
                weightRepository = weightRepository,
                reminderRepository = reminderRepository,
                onEditProfile = {
                    editingProfile = savedProfile
                    navController.navigate(Screen.ProfileStep1.route)
                },
                onSignOut = {
                    scope.launch {
                        userPreferencesRepository.resetAllData()
                    }
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
