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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mydiet.domain.SafetyValidator
import com.example.mydiet.domain.model.SafetyStatus
import com.example.mydiet.domain.model.UserProfile

@Composable
fun HealthSafetyScreen(
    currentProfile: UserProfile,
    onNext: (UserProfile) -> Unit,
    onBack: () -> Unit
) {
    var isPregnant by remember { mutableStateOf(currentProfile.isPregnantOrBreastfeeding) }
    var hasEatingDisorder by remember { mutableStateOf(currentProfile.hasEatingDisorder) }
    var hasMedicalCondition by remember { mutableStateOf(currentProfile.hasMedicalCondition) }
    var doctorApprovalConfirmed by remember { mutableStateOf(currentProfile.doctorApprovalConfirmed) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Health & Safety Check",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Your Health Comes First",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
        )

        Text(
            text = "Please answer accurately so we can ensure the diet plan is safe for you.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Q1: Pregnant / Breastfeeding
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "1. Are you pregnant or breastfeeding?",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )
                Text(
                    text = "Why we ask: Calorie restriction is not safe during pregnancy/breastfeeding without specialized medical supervision.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = isPregnant, onClick = { isPregnant = true })
                        Text("Yes")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = !isPregnant, onClick = { isPregnant = false })
                        Text("No")
                    }
                }
            }
        }

        // Q2: Eating disorder
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "2. Do you have an eating disorder or history of eating disorders?",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )
                Text(
                    text = "Why we ask: Automated calorie tracking can trigger unsafe eating behaviors.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = hasEatingDisorder, onClick = { hasEatingDisorder = true })
                        Text("Yes")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = !hasEatingDisorder, onClick = { hasEatingDisorder = false })
                        Text("No")
                    }
                }
            }
        }

        // Q3: Medical condition
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "3. Do you have any medical condition? (e.g. Diabetes, Heart disease, High BP, Kidney condition)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )
                Text(
                    text = "Why we ask: Medical conditions require doctor guidance before changing caloric intake.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = hasMedicalCondition, onClick = { hasMedicalCondition = true })
                        Text("Yes")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = !hasMedicalCondition, onClick = { hasMedicalCondition = false })
                        Text("No")
                    }
                }

                if (hasMedicalCondition) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = doctorApprovalConfirmed,
                            onCheckedChange = { doctorApprovalConfirmed = it }
                        )
                        Text(
                            text = "I confirm I have my doctor's approval to start a diet plan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onBack,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Text("Back")
            }
            Button(
                onClick = {
                    val safetyCheck = SafetyValidator.validate(
                        age = currentProfile.age,
                        isPregnantOrBreastfeeding = isPregnant,
                        hasEatingDisorder = hasEatingDisorder,
                        hasMedicalCondition = hasMedicalCondition,
                        doctorApprovalConfirmed = doctorApprovalConfirmed,
                        heightCm = currentProfile.heightCm,
                        weightKg = currentProfile.weightKg,
                        targetWeightKg = currentProfile.targetWeightKg,
                        goal = currentProfile.goal
                    )

                    val updatedProfile = currentProfile.copy(
                        isPregnantOrBreastfeeding = isPregnant,
                        hasEatingDisorder = hasEatingDisorder,
                        hasMedicalCondition = hasMedicalCondition,
                        doctorApprovalConfirmed = doctorApprovalConfirmed,
                        safetyStatus = safetyCheck.status
                    )
                    onNext(updatedProfile)
                },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Text("Evaluate Safety")
            }
        }
    }
}
