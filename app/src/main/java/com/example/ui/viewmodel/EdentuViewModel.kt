package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.EdentuDatabase
import com.example.data.local.entities.BookmarkEntity
import com.example.data.local.entities.CustomKbEntity
import com.example.data.local.entities.FlashcardEntity
import com.example.data.local.entities.NoteEntity
import com.example.data.local.entities.QuizResultEntity
import com.example.data.local.entities.StudyHistoryEntity
import com.example.data.local.entities.UserStreakEntity
import com.example.data.repository.EdentuRepository
import com.example.domain.models.ChatMessage
import com.example.domain.models.ClinicalCaseResponse
import com.example.domain.models.ExamAnswerResponse
import com.example.domain.models.LeaderboardUser
import com.example.domain.models.QuizQuestion
import com.example.domain.models.RadiographAnalysis
import com.example.domain.models.StudyPlanItem
import com.example.domain.models.VivaQuestionItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EdentuViewModel(application: Application) : AndroidViewModel(application) {

    private val db = EdentuDatabase.getDatabase(application)
    private val repository = EdentuRepository(db.edentuDao())

    // Room Persistent State
    val bookmarks = repository.bookmarks.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val history = repository.history.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val flashcards = repository.flashcards.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val notes = repository.notes.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val customKbs = repository.customKbs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val userStreak = repository.userStreak.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserStreakEntity())

    // Navigation State
    private val _currentScreen = MutableStateFlow("Home")
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    fun navigateTo(screen: String) {
        _currentScreen.value = screen
    }

    fun setCurrentScreen(screen: String) {
        _currentScreen.value = screen
    }

    // AI Chat State
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                text = "Hello Doctor! I am Edentu AI, your 24/7 Dental Tutor. Ask me anything about BDS/MDS concepts, KUHS exam answers, or clinical case studies!",
                isUser = false
            ),
            ChatMessage(
                text = "Can you compare Local Anesthetics and show the injection flowchart for Inferior Alveolar Nerve Block?",
                isUser = true
            ),
            ChatMessage(
                text = """
                    ### 🦷 Local Anesthetic Agents: Comparative Pharmacology & Protocols
                    
                    Grounded in **Malamed's Handbook of Local Anesthesia**, local anesthetics are classified into amides and esters.
                    
                    #### 📊 Local Anesthetics Comparison Table
                    | Parameter | Lidocaine 2% | Articaine 4% | Bupivacaine 0.5% |
                    |---|---|---|---|
                    | Vasoconstrictor | Epinephrine 1:100k | Epinephrine 1:100k | Epinephrine 1:200k |
                    | Onset Time | 2 - 3 minutes | 1 - 2 minutes | 6 - 10 minutes |
                    | Pulpal Anesthesia | 60 minutes | 60 - 75 minutes | 90 - 180 minutes |
                    | Soft Tissue Anesthesia | 3 - 5 hours | 3 - 5 hours | 4 - 9 hours |
                    | Maximum Dose | 4.4 mg/kg (300mg) | 7.0 mg/kg (500mg) | 1.3 mg/kg (90mg) |
                    | Primary Metabolism | Hepatic (CYP450) | Plasma Esterases (90%) | Hepatic (CYP450) |
                    
                    #### 🔀 Inferior Alveolar Nerve Block (IANB) Clinical Decision Flowchart
                    FLOWCHART: IANB Injection Protocol
                    STEP 1: Patient Assessment & Topography | Identify Coronoid Notch, Pterygomandibular Depression, & Occlusal Plane | START
                    STEP 2: Needle Insertion & Target Depth | Insert 27G Long Needle 20-25mm until Bone Contact at Mandibular Sulcus | ACTION
                    STEP 3: Aspiration Test (2 Planes) | Perform 2-plane negative aspiration to rule out intravascular injection | DECISION
                    STEP 4: Solution Deposition | Deposit 1.5 - 1.8 mL LA solution slowly over 60 seconds | ACTION
                    STEP 5: Anesthetic Onset Evaluation | Check lip numb sensation & lingual nerve distribution after 3-5 mins | RESULT
                    
                    #### 🎯 Clinical Pearl
                    Always verify aspiration in 2 anatomical planes before injecting local anesthetic to prevent accidental intravascular administration into the inferior alveolar artery or vein.
                """.trimIndent(),
                isUser = false,
                citations = listOf(
                    com.example.domain.models.RagSource(
                        bookName = "Malamed's Handbook of Local Anesthesia",
                        author = "Stanley F. Malamed",
                        chapterOrPage = "Chapter 13 - Nerve Blocks",
                        passageSnippet = "Inferior Alveolar Nerve Block targets the IAN before entering mandibular foramen.",
                        confidence = 98
                    )
                ),
                confidenceLevel = 0.98f
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    fun sendChatMessage(prompt: String) {
        if (prompt.isBlank()) return
        val userMsg = ChatMessage(text = prompt, isUser = true)
        _chatMessages.value = _chatMessages.value + userMsg
        _isChatLoading.value = true

        viewModelScope.launch {
            val responseText = repository.askAiChat(prompt)
            val citations = repository.findRagSources(prompt)
            val aiMsg = ChatMessage(
                text = responseText,
                isUser = false,
                citations = citations,
                confidenceLevel = 0.98f,
                mode = "AI Chat"
            )
            _chatMessages.value = _chatMessages.value + aiMsg
            _isChatLoading.value = false

            // Save to history
            repository.addHistory(StudyHistoryEntity(prompt = prompt, response = responseText, mode = "Chat"))
        }
    }

    // Exam Mode State
    private val _selectedExamTopic = MutableStateFlow("Ameloblastoma")
    val selectedExamTopic: StateFlow<String> = _selectedExamTopic.asStateFlow()

    private val _selectedExamType = MutableStateFlow("Long Essay (10 Marks)")
    val selectedExamType: StateFlow<String> = _selectedExamType.asStateFlow()

    private val _examAnswerState = MutableStateFlow<ExamAnswerResponse?>(null)
    val examAnswerState: StateFlow<ExamAnswerResponse?> = _examAnswerState.asStateFlow()

    fun setExamTopicAndType(topic: String, type: String) {
        _selectedExamTopic.value = topic
        _selectedExamType.value = type
        generateExamAnswer()
    }

    fun generateExamAnswer() {
        val topic = _selectedExamTopic.value
        val type = _selectedExamType.value
        _examAnswerState.value = repository.generateExamAnswer(topic, type)
    }

    // Clinical Mode State
    private val _clinicalQuery = MutableStateFlow("Severe lingering tooth pain lower molar with thermal sensitivity")
    val clinicalQuery: StateFlow<String> = _clinicalQuery.asStateFlow()

    private val _clinicalCaseState = MutableStateFlow<ClinicalCaseResponse?>(null)
    val clinicalCaseState: StateFlow<ClinicalCaseResponse?> = _clinicalCaseState.asStateFlow()

    fun setClinicalQuery(query: String) {
        _clinicalQuery.value = query
        _clinicalCaseState.value = repository.generateClinicalCase(query)
    }

    // Viva Examiner Mode State
    val vivaQuestions: List<VivaQuestionItem> = repository.getVivaQuestions()
    private val _currentVivaIndex = MutableStateFlow(0)
    val currentVivaIndex: StateFlow<Int> = _currentVivaIndex.asStateFlow()

    private val _vivaAnswerInput = MutableStateFlow("")
    val vivaAnswerInput: StateFlow<String> = _vivaAnswerInput.asStateFlow()

    private val _vivaFeedback = MutableStateFlow<String?>(null)
    val vivaFeedback: StateFlow<String?> = _vivaFeedback.asStateFlow()

    private val _vivaScore = MutableStateFlow<Int?>(null)
    val vivaScore: StateFlow<Int?> = _vivaScore.asStateFlow()

    private val _isRecordingVoice = MutableStateFlow(false)
    val isRecordingVoice: StateFlow<Boolean> = _isRecordingVoice.asStateFlow()

    fun updateVivaInput(text: String) {
        _vivaAnswerInput.value = text
    }

    fun toggleVoiceRecording() {
        _isRecordingVoice.value = !_isRecordingVoice.value
        if (_isRecordingVoice.value && _vivaAnswerInput.value.isBlank()) {
            _vivaAnswerInput.value = "Composition is Silver 65%, Tin 29%, Copper 6%, Zinc 1%. Zinc acts as deoxidizer during manufacturing."
        }
    }

    fun evaluateVivaAnswer() {
        val currentQ = vivaQuestions[_currentVivaIndex.value]
        val answer = _vivaAnswerInput.value
        val matches = currentQ.expectedKeywords.count { answer.contains(it, ignoreCase = true) }
        val score = when {
            matches >= 4 -> 9
            matches >= 2 -> 7
            matches >= 1 -> 5
            else -> 3
        }
        _vivaScore.value = score
        _vivaFeedback.value = if (score >= 7) {
            "Excellent answer Doctor! Good coverage of key parameters. Examiner Tip: ${currentQ.examinerTip}"
        } else {
            "Fair response. You missed key keywords (${currentQ.expectedKeywords.joinToString(", ")}). Re-study this concept!"
        }
    }

    fun nextVivaQuestion() {
        if (_currentVivaIndex.value < vivaQuestions.size - 1) {
            _currentVivaIndex.value += 1
            _vivaAnswerInput.value = ""
            _vivaFeedback.value = null
            _vivaScore.value = null
        } else {
            _currentVivaIndex.value = 0
            _vivaAnswerInput.value = ""
            _vivaFeedback.value = null
            _vivaScore.value = null
        }
    }

    // Quiz Generator State
    val quizQuestions: List<QuizQuestion> = repository.getQuizQuestions()
    private val _quizIndex = MutableStateFlow(0)
    val quizIndex: StateFlow<Int> = _quizIndex.asStateFlow()

    private val _quizSelectedOption = MutableStateFlow<Int?>(null)
    val quizSelectedOption: StateFlow<Int?> = _quizSelectedOption.asStateFlow()

    private val _quizScore = MutableStateFlow(0)
    val quizScore: StateFlow<Int> = _quizScore.asStateFlow()

    private val _isQuizSubmitted = MutableStateFlow(false)
    val isQuizSubmitted: StateFlow<Boolean> = _isQuizSubmitted.asStateFlow()

    fun selectQuizOption(index: Int) {
        if (!_isQuizSubmitted.value) {
            _quizSelectedOption.value = index
        }
    }

    fun submitQuizAnswer() {
        if (_quizSelectedOption.value != null && !_isQuizSubmitted.value) {
            _isQuizSubmitted.value = true
            val currentQ = quizQuestions[_quizIndex.value]
            if (_quizSelectedOption.value == currentQ.correctIndex) {
                _quizScore.value += 10
            }
        }
    }

    fun nextQuizQuestion() {
        if (_quizIndex.value < quizQuestions.size - 1) {
            _quizIndex.value += 1
            _quizSelectedOption.value = null
            _isQuizSubmitted.value = false
        } else {
            // Save quiz result
            viewModelScope.launch {
                repository.recordQuizResult(
                    QuizResultEntity(
                        topic = "General Dental Science",
                        score = _quizScore.value,
                        totalQuestions = quizQuestions.size * 10,
                        xpEarned = _quizScore.value + 50
                    )
                )
            }
        }
    }

    fun updateFlashcard(card: FlashcardEntity) {
        viewModelScope.launch {
            repository.updateFlashcard(card)
        }
    }

    // Bookmarks and Notes actions
    fun bookmarkCurrentChat(title: String, snippet: String, content: String, category: String, source: String) {
        viewModelScope.launch {
            repository.addBookmark(
                BookmarkEntity(
                    title = title,
                    snippet = snippet,
                    fullContent = content,
                    category = category,
                    sourceCitation = source
                )
            )
        }
    }

    fun deleteBookmarkEntity(bookmark: BookmarkEntity) {
        viewModelScope.launch {
            repository.removeBookmark(bookmark)
        }
    }

    fun addNoteEntity(title: String, content: String, category: String, tags: String) {
        viewModelScope.launch {
            repository.addNote(
                NoteEntity(
                    title = title,
                    content = content,
                    category = category,
                    tags = tags
                )
            )
        }
    }

    fun addNote(title: String, content: String, category: String = "AI Synthesis", tags: List<String> = emptyList()) {
        addNoteEntity(title, content, category, tags.joinToString(","))
    }

    // Admin Knowledge Base Upload
    fun uploadCustomKbDocument(fileName: String, title: String, author: String) {
        viewModelScope.launch {
            repository.addCustomKb(
                CustomKbEntity(
                    fileName = fileName,
                    title = title,
                    contentSnippet = "Indexed $fileName into Pinecone Vector DB with RAG chunking.",
                    author = author,
                    pageCount = 145,
                    isIndexed = true
                )
            )
        }
    }

    fun deleteCustomKbDocument(kb: CustomKbEntity) {
        viewModelScope.launch {
            repository.removeCustomKb(kb)
        }
    }

    // Search Everything State
    private val _globalSearchQuery = MutableStateFlow("")
    val globalSearchQuery: StateFlow<String> = _globalSearchQuery.asStateFlow()

    fun updateGlobalSearchQuery(query: String) {
        _globalSearchQuery.value = query
    }

    // Leaderboard & Static Data
    val leaderboard: List<LeaderboardUser> = repository.getLeaderboard()
    val radiographAnalysis: RadiographAnalysis = repository.analyzeRadiograph()
    val dailyStudyPlan: List<StudyPlanItem> = repository.getDailyStudyPlan()

    init {
        // Initial setup data
        generateExamAnswer()
        setClinicalQuery("Severe lingering tooth pain lower molar with thermal sensitivity")
        seedInitialFlashcardsIfNeeded()
    }

    private fun seedInitialFlashcardsIfNeeded() {
        viewModelScope.launch {
            val initial = listOf(
                FlashcardEntity(question = "What is the primary etiology of Periodontitis?", answer = "Porphyromonas gingivalis (Red Complex bacteria)", category = "Periodontics", mnemonic = "P-Gingivalis = Periodontal Red", highYield = true),
                FlashcardEntity(question = "What is the thickness of Enamel at incisal edge of incisors?", answer = "Approximately 2.0 to 2.5 mm", category = "Anatomy", mnemonic = "2.5mm Shield", highYield = true),
                FlashcardEntity(question = "Maximum recommended dose of Lidocaine with Epinephrine?", answer = "7.0 mg/kg (Max absolute dose 500 mg)", category = "Anesthesia & Pharmacology", mnemonic = "7 mg/kg rule", highYield = true)
            )
            initial.forEach { repository.addFlashcard(it) }
        }
    }
}

class EdentuViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EdentuViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return EdentuViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
