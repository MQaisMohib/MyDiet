package com.example.mydiet.ui.feature.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mydiet.data.local.FoodLogRepository
import com.example.mydiet.data.local.ReminderRepository
import com.example.mydiet.data.local.StepRepository
import com.example.mydiet.data.local.UserPreferencesRepository
import com.example.mydiet.data.local.WeightRepository
import com.example.mydiet.domain.model.UserProfile
import com.example.mydiet.ui.feature.foodlog.LogFoodScreen
import com.example.mydiet.ui.feature.home.HomeScreen
import com.example.mydiet.ui.feature.plan.DietPlanScreen
import com.example.mydiet.ui.feature.progress.ProgressScreen
import com.example.mydiet.ui.feature.settings.SettingsScreen
import com.example.mydiet.ui.navigation.BottomTab

@Composable
fun MainContainerScreen(
    userProfile: UserProfile,
    userPreferencesRepository: UserPreferencesRepository,
    foodLogRepository: FoodLogRepository,
    stepRepository: StepRepository,
    weightRepository: WeightRepository,
    reminderRepository: ReminderRepository,
    onEditProfile: () -> Unit,
    onSignOut: () -> Unit
) {
    var selectedTab by remember { mutableStateOf<BottomTab>(BottomTab.Home) }

    val tabs = listOf(
        BottomTab.Home,
        BottomTab.Plan,
        BottomTab.LogFood,
        BottomTab.Progress,
        BottomTab.Settings
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab.route == tab.route,
                        onClick = { selectedTab = tab },
                        icon = {
                            Icon(
                                imageVector = when (tab) {
                                    BottomTab.Home -> Icons.Default.Home
                                    BottomTab.Plan -> Icons.Default.CalendarMonth
                                    BottomTab.LogFood -> Icons.Default.AddCircle
                                    BottomTab.Progress -> Icons.Default.ShowChart
                                    BottomTab.Settings -> Icons.Default.Settings
                                },
                                contentDescription = tab.title
                            )
                        },
                        label = {
                            Text(
                                text = tab.title,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                BottomTab.Home -> HomeScreen(
                    userProfile = userProfile,
                    foodLogRepository = foodLogRepository,
                    stepRepository = stepRepository,
                    weightRepository = weightRepository,
                    onNavigateToLogFood = { selectedTab = BottomTab.LogFood }
                )
                BottomTab.Plan -> DietPlanScreen(userProfile = userProfile)
                BottomTab.LogFood -> LogFoodScreen(
                    userProfile = userProfile,
                    foodLogRepository = foodLogRepository
                )
                BottomTab.Progress -> ProgressScreen(
                    userProfile = userProfile,
                    stepRepository = stepRepository,
                    weightRepository = weightRepository
                )
                BottomTab.Settings -> SettingsScreen(
                    userProfile = userProfile,
                    userPreferencesRepository = userPreferencesRepository,
                    reminderRepository = reminderRepository,
                    onEditProfile = onEditProfile,
                    onSignOut = onSignOut
                )
            }
        }
    }
}
