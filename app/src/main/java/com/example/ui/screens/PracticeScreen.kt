package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldStar
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.EdentuViewModel

@Composable
fun PracticeScreen(
    viewModel: EdentuViewModel,
    onNavigate: (String) -> Unit = {}
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Clinical", "Viva Examiner", "Quiz & Cases", "Drug Info")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = DarkSurface,
            contentColor = EmeraldPrimary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = EmeraldPrimary
                )
            }
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == index) EmeraldPrimary else TextSecondary
                            )
                        )
                    }
                )
            }
        }

        when (selectedTab) {
            0 -> ClinicalDecisionTab(viewModel)
            1 -> VivaExaminerTab(viewModel)
            2 -> QuizAndCasesTab(viewModel)
            3 -> DrugInfoTab(viewModel)
        }
    }
}

@Composable
fun ClinicalDecisionTab(viewModel: EdentuViewModel) {
    val query by viewModel.clinicalQuery.collectAsState()
    val caseState by viewModel.clinicalCaseState.collectAsState()

    val quickClinicalCases = listOf(
        "Severe lingering pain lower right molar #46",
        "Painless bony swelling posterior ramus mandible",
        "Bleeding gums with 5mm pocket depth anterior incisors",
        "Fractured crown #21 exposing pulp"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Clinical Decision Support System",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                    Text(
                        text = "Enter patient symptoms to generate differential diagnosis & rx plan",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = query,
                        onValueChange = { viewModel.setClinicalQuery(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("clinical_query_input"),
                        placeholder = { Text("Chief complaint / Clinical findings...", color = TextMuted) },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DarkSurfaceVariant,
                            unfocusedContainerColor = DarkSurfaceVariant,
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(text = "Quick Sample Cases:", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        quickClinicalCases.forEach { caseText ->
                            Text(
                                text = "• $caseText",
                                style = MaterialTheme.typography.bodySmall.copy(color = CyanAccent),
                                modifier = Modifier
                                    .clickable { viewModel.setClinicalQuery(caseText) }
                                    .padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        caseState?.let { clinical ->
            // Differential Diagnosis
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPrimary)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "🩺 Differential Diagnosis",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        clinical.differentialDiagnosis.forEach { diff ->
                            Text(
                                text = diff,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                }
            }

            // Investigations & Radiographs
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "🔬 Required Investigations",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = CyanAccent
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        clinical.investigations.forEach { inv ->
                            Text(
                                text = inv,
                                style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary)
                            )
                        }
                    }
                }
            }

            // Step-by-Step Treatment Plan
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "🛠️ Treatment Plan & Procedure",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        clinical.treatmentPlanSteps.forEach { step ->
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextSecondary,
                                    lineHeight = 18.sp
                                )
                            )
                        }
                    }
                }
            }

            // Prescription Assistant
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, GoldStar.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Medication, contentDescription = "Rx", tint = GoldStar)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Educational Sample Prescription",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = clinical.drugPrescriptionInfo,
                            style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "⚠️ Disclaimer: For educational purposes only. Actual rx requires clinician assessment.",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VivaExaminerTab(viewModel: EdentuViewModel) {
    val vivaIndex by viewModel.currentVivaIndex.collectAsState()
    val vivaInput by viewModel.vivaAnswerInput.collectAsState()
    val feedback by viewModel.vivaFeedback.collectAsState()
    val score by viewModel.vivaScore.collectAsState()
    val isRecording by viewModel.isRecordingVoice.collectAsState()

    val currentQ = viewModel.vivaQuestions[vivaIndex]

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPrimary)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(EmeraldPrimary.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Viva Examiner Station ${vivaIndex + 1}/${viewModel.vivaQuestions.size}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = EmeraldPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        if (score != null) {
                            Text(
                                text = "Score: $score / 10",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = GoldStar
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "👨‍🏫 Examiner Question:",
                        style = MaterialTheme.typography.labelSmall.copy(color = CyanAccent)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "\"${currentQ.question}\"",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                }
            }
        }

        // Answer Input Box & Voice Button
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Your Answer (Type or speak):",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = vivaInput,
                        onValueChange = { viewModel.updateVivaInput(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("viva_answer_input"),
                        placeholder = { Text("Speak or type your answer clearly...", color = TextMuted) },
                        maxLines = 4,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DarkSurfaceVariant,
                            unfocusedContainerColor = DarkSurfaceVariant,
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { viewModel.toggleVoiceRecording() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isRecording) GoldStar else DarkSurfaceVariant,
                                contentColor = if (isRecording) DarkSurface else TextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = if (isRecording) Icons.Default.Mic else Icons.Default.MicOff,
                                contentDescription = "Voice"
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = if (isRecording) "Listening..." else "Voice Input")
                        }

                        Button(
                            onClick = { viewModel.evaluateVivaAnswer() },
                            modifier = Modifier.testTag("viva_submit_btn"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPrimary,
                                contentColor = DarkSurface
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(text = "Submit to Examiner", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Examiner Feedback
        feedback?.let { fb ->
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, GoldStar)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "📝 Examiner Feedback & Scoring",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = GoldStar
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = fb,
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { viewModel.nextVivaQuestion() },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = DarkSurface),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(text = "Next Viva Question ➔", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuizAndCasesTab(viewModel: EdentuViewModel) {
    val quizIndex by viewModel.quizIndex.collectAsState()
    val selectedOption by viewModel.quizSelectedOption.collectAsState()
    val isSubmitted by viewModel.isQuizSubmitted.collectAsState()
    val score by viewModel.quizScore.collectAsState()

    val questions = viewModel.quizQuestions
    val currentQ = questions[quizIndex.coerceIn(0, questions.size - 1)]

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Question ${quizIndex + 1} of ${questions.size}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                )
                Text(
                    text = "Score: $score XP",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(CyanAccent.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = currentQ.subject,
                            style = MaterialTheme.typography.labelSmall.copy(color = CyanAccent)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = currentQ.question,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            lineHeight = 22.sp
                        )
                    )
                }
            }
        }

        // Options
        items(currentQ.options.size) { index ->
            val isSelected = selectedOption == index
            val isCorrect = currentQ.correctIndex == index

            val optionBg = when {
                isSubmitted && isCorrect -> EmeraldPrimary.copy(alpha = 0.2f)
                isSubmitted && isSelected && !isCorrect -> Color.Red.copy(alpha = 0.2f)
                isSelected -> EmeraldPrimary.copy(alpha = 0.2f)
                else -> DarkSurface
            }

            val optionBorder = when {
                isSubmitted && isCorrect -> EmeraldPrimary
                isSubmitted && isSelected && !isCorrect -> Color.Red
                isSelected -> EmeraldPrimary
                else -> DarkBorder
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.selectQuizOption(index) },
                colors = CardDefaults.cardColors(containerColor = optionBg),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, optionBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) EmeraldPrimary else DarkSurfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ('A' + index).toString(),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) DarkSurface else TextPrimary
                            )
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = currentQ.options[index],
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary)
                    )
                }
            }
        }

        // Explanation & Controls
        item {
            if (!isSubmitted) {
                Button(
                    onClick = { viewModel.submitQuizAnswer() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = DarkSurface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(text = "Check Answer", fontWeight = FontWeight.Bold)
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPrimary)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "💡 Explanation:",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = currentQ.explanation,
                            style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { viewModel.nextQuizQuestion() },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = DarkSurface),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(text = "Next Question ➔", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DrugInfoTab(viewModel: EdentuViewModel) {
    var drugSearchQuery by remember { mutableStateOf("Amoxicillin") }

    val sampleDrugs = mapOf(
        "Amoxicillin" to mapOf(
            "Class" to "Broad Spectrum Penicillin Antibiotic",
            "Adult Dose" to "500 mg TDS (every 8 hours) for 5-7 days",
            "Dental Indications" to "Acute dentoalveolar abscess, pericoronitis, prophylaxis for infective endocarditis",
            "Mechanism" to "Inhibits bacterial cell wall synthesis by binding to penicillin-binding proteins (PBPs)",
            "Pregnancy Category" to "Category B (Safe in pregnancy)",
            "Clinical Pearl" to "Prescribe 2g 1 hour before procedure for endocarditis prophylaxis in high-risk cardiac patients."
        ),
        "Lidocaine 2% with 1:100,000 Epinephrine" to mapOf(
            "Class" to "Amide Local Anesthetic with Vasoconstrictor",
            "Max Dose" to "7.0 mg/kg (Max 500 mg absolute limit)",
            "Dental Indications" to "Infiltration & nerve blocks for restorative, endodontic, and surgical procedures",
            "Mechanism" to "Blocks voltage-gated Na+ channels, halting nerve impulse propagation",
            "Pregnancy Category" to "Category B",
            "Clinical Pearl" to "Each 1.8ml cartridge contains 36mg Lidocaine and 0.018mg Epinephrine."
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Dental Pharmacology & Drug Information",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = drugSearchQuery,
                        onValueChange = { drugSearchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search drug e.g. Amoxicillin, Lidocaine, Ibuprofen...", color = TextMuted) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = CyanAccent) },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DarkSurfaceVariant,
                            unfocusedContainerColor = DarkSurfaceVariant,
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                }
            }
        }

        sampleDrugs.forEach { (drugName, details) ->
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPrimary)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Medication, contentDescription = "Drug", tint = EmeraldPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = drugName,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        details.forEach { (key, valText) ->
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                Text(
                                    text = key.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = CyanAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = valText,
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
