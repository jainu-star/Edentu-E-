package com.example.domain.models

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val citations: List<RagSource> = emptyList(),
    val confidenceLevel: Float = 0.98f, // 0.0 to 1.0
    val mode: String = "AI Chat",
    val diagramUrl: String? = null
)

data class RagSource(
    val bookName: String,
    val author: String,
    val chapterOrPage: String,
    val passageSnippet: String,
    val confidence: Int = 96
)

data class ExamAnswerResponse(
    val topic: String,
    val questionType: String, // Long Essay (10 Marks), Short Essay (5 Marks), Brief Note (3 Marks)
    val answerBlueprint: List<String>,
    val mainBodyText: String,
    val expectedDiagrams: List<String>,
    val mnemonics: List<String>,
    val highYieldPoints: List<String>,
    val faqs: List<String>,
    val pyqMapping: String,
    val citation: RagSource
)

data class ClinicalCaseResponse(
    val chiefComplaint: String,
    val differentialDiagnosis: List<String>,
    val investigations: List<String>,
    val treatmentPlanSteps: List<String>,
    val materialsSelection: String,
    val drugPrescriptionInfo: String,
    val clinicalPearls: List<String>,
    val decisionTree: List<String>,
    val citation: RagSource
)

data class VivaQuestionItem(
    val id: Int,
    val question: String,
    val keyAnswerPoints: List<String>,
    val examinerTip: String,
    val expectedKeywords: List<String>
)

data class QuizQuestion(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val subject: String,
    val isClinicalCase: Boolean = false,
    val isImageBased: Boolean = false,
    val imageCategory: String? = null // Radiograph, Histology, Anatomy
)

data class StudyPlanItem(
    val id: Int,
    val subject: String,
    val topic: String,
    val durationMinutes: Int,
    val isCompleted: Boolean,
    val priority: String // High Yield, University PYQ, Clinical Focus
)

data class LeaderboardUser(
    val rank: Int,
    val name: String,
    val college: String,
    val year: String, // Final Year BDS, MDS Prostho
    val xp: Int,
    val streakDays: Int
)

data class RadiographAnalysis(
    val type: String, // OPG / IOPA / Bitewing
    val anatomicalLandmarks: List<String>,
    val radiolucencies: List<String>,
    val radiopacities: List<String>,
    val clinicalImpression: String,
    val recommendedTreatment: String
)
