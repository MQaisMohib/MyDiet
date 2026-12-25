package com.example.mydiet.ui.navigation

sealed class Screen(val route: String) {
    object Welcome : Screen("welcome")
    object ProfileStep1 : Screen("profile_step_1")
    object ProfileStep2 : Screen("profile_step_2")
    object ProfileStep3 : Screen("profile_step_3")
    object HealthSafety : Screen("health_safety")
    object SafetyResult : Screen("safety_result")
    object DailyTarget : Screen("daily_target")
    object AiConsent : Screen("ai_consent")
    object MainContainer : Screen("main_container")
}

sealed class BottomTab(val route: String, val title: String) {
    object Home : BottomTab("tab_home", "Home")
    object Plan : BottomTab("tab_plan", "Plan")
    object LogFood : BottomTab("tab_log_food", "Log Food")
    object Progress : BottomTab("tab_progress", "Progress")
    object Settings : BottomTab("tab_settings", "Settings")
}
