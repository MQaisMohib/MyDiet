package com.example.mydiet.ui.feature.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mydiet.domain.CalorieCalculator
import com.example.mydiet.domain.model.UserProfile

@Composable
fun DailyTargetScreen(
    userProfile: UserProfile,
    onNext: () -> Unit
) {
    val calorieResult = CalorieCalculator.calculate(
        gender = userProfile.gender,
        age = userProfile.age,
        heightCm = userProfile.heightCm,
        weightKg = userProfile.weightKg,
        activityLevel = userProfile.activityLevel,
        goal = userProfile.goal
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Your Daily Calorie Target",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${calorieResult.dailyKcalTarget}",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
                Text(
                    text = "kcal / day",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                if (calorieResult.isFloorEnforced) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Safety Floor Enforced (Minimum ${if (userProfile.gender == com.example.mydiet.domain.model.Gender.FEMALE) "1,200" else "1,500"} kcal/day)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        // Expected Weekly Change
        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Expected Weekly Progress", style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = when {
                            calorieResult.weeklyWeightChangeKg < 0 -> "%.2f kg / week loss".format(-calorieResult.weeklyWeightChangeKg)
                            calorieResult.weeklyWeightChangeKg > 0 -> "+%.2f kg / week gain".format(calorieResult.weeklyWeightChangeKg)
                            else -> "Maintain current weight"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = "Safe & Steady",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Macro Breakdown
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Macronutrient Targets", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))

                Spacer(modifier = Modifier.height(12.dp))

                // Protein 25%
                MacroItem(label = "Protein (25%)", grams = "${calorieResult.proteinGrams} g", progress = 0.25f)
                Spacer(modifier = Modifier.height(8.dp))
                // Carbs 45%
                MacroItem(label = "Carbs (45%)", grams = "${calorieResult.carbsGrams} g", progress = 0.45f)
                Spacer(modifier = Modifier.height(8.dp))
                // Fat 30%
                MacroItem(label = "Fat (30%)", grams = "${calorieResult.fatGrams} g", progress = 0.30f)
            }
        }

        // Formula detail breakdown
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Mifflin-St Jeor Formula Calculation:",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "BMR: %.1f kcal · TDEE: %.1f kcal".format(calorieResult.bmr, calorieResult.tdee),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text(
            text = "Estimates only. Not medical advice.",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.outline,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Next: AI Consent")
        }
    }
}

@Composable
fun MacroItem(label: String, grams: String, progress: Float) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text(grams, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(6.dp)
        )
    }
}
