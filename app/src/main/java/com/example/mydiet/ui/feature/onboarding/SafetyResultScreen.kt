package com.example.mydiet.ui.feature.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mydiet.domain.SafetyValidator
import com.example.mydiet.domain.model.SafetyStatus
import com.example.mydiet.domain.model.UserProfile

@Composable
fun SafetyResultScreen(
    userProfile: UserProfile,
    onProceedToTarget: () -> Unit,
    onEditProfile: () -> Unit,
    onConfirmDoctorApproval: () -> Unit
) {
    val safetyCheck = SafetyValidator.validate(
        age = userProfile.age,
        isPregnantOrBreastfeeding = userProfile.isPregnantOrBreastfeeding,
        hasEatingDisorder = userProfile.hasEatingDisorder,
        hasMedicalCondition = userProfile.hasMedicalCondition,
        doctorApprovalConfirmed = userProfile.doctorApprovalConfirmed,
        heightCm = userProfile.heightCm,
        weightKg = userProfile.weightKg,
        targetWeightKg = userProfile.targetWeightKg,
        goal = userProfile.goal
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when (safetyCheck.status) {
            SafetyStatus.BLOCKED -> {
                Icon(
                    imageVector = Icons.Default.Block,
                    contentDescription = "Blocked Icon",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )

                Text(
                    text = "Diet Plan Blocked for Safety",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = safetyCheck.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Rule Enforcement:\nUnder 18, pregnant, breastfeeding, or eating disorder reports cannot receive automated diet plans. Please consult a qualified doctor or dietitian.",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.outline
                )

                Spacer(modifier = Modifier.height(32.dp))

                OutlinedButton(
                    onClick = onEditProfile,
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Edit Profile / Answers")
                }
            }

            SafetyStatus.DOCTOR_FIRST -> {
                Icon(
                    imageVector = Icons.Default.MedicalServices,
                    contentDescription = "Doctor First Icon",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(16.dp)
                )

                Text(
                    text = "Doctor Approval Required",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = safetyCheck.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onConfirmDoctorApproval,
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("I Confirm My Doctor's Approval")
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onEditProfile,
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Edit Profile Answers")
                }
            }

            SafetyStatus.ALLOWED_WITH_NOTICE -> {
                Icon(
                    imageVector = Icons.Default.LocalHospital,
                    contentDescription = "Allowed Icon",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(16.dp)
                )

                Text(
                    text = "Safety Gate Passed",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "You are cleared to receive your daily calorie target and meal plan.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = onProceedToTarget,
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("View My Daily Target")
                }
            }
        }
    }
}
