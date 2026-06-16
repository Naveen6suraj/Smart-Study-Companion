package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val geminiService = GeminiService()
    val repository = AppRepository(db.appDao(), geminiService)

    // Production Cloud Platform Services
    val authService = AuthService(application)
    val syncEngine = CloudSyncEngine(application, repository)
    val notificationService = NotificationService(application)
    private val voiceService by lazy { VoiceService(getApplication()) }

    // UI States definitions
    var hasCheckedApiKey = false
    val apiKeyIsMissing = MutableStateFlow(false)

    // Observables
    val courses: StateFlow<List<Course>> = repository.courses.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val notes: StateFlow<List<StudyNote>> = repository.allNotes.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val flashcardSets: StateFlow<List<FlashcardSet>> = repository.flashcardSets.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val quizzes: StateFlow<List<Quiz>> = repository.quizzes.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val studyPlans: StateFlow<List<StudyPlan>> = repository.studyPlans.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val allTasks: StateFlow<List<StudyTask>> = repository.allTasks.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Onboarding values
    val currentSelectedCourseId = MutableStateFlow("course_cs")

    // Active Screen States & Operations
    // Notes Generator
    private val _notesUiState = MutableStateFlow<NotesUiState>(NotesUiState.Idle)
    val notesUiState: StateFlow<NotesUiState> = _notesUiState.asStateFlow()

    val allNotesEntities: StateFlow<List<NotesEntity>> = repository.allNotesEntities.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    private val _smartNotesUiState = MutableStateFlow<SmartNotesUiState>(SmartNotesUiState.Idle)
    val smartNotesUiState: StateFlow<SmartNotesUiState> = _smartNotesUiState.asStateFlow()

    // PDF Chat with RAG sources
    private val _chatUiState = MutableStateFlow<ChatUiState>(ChatUiState.Idle)
    val chatUiState: StateFlow<ChatUiState> = _chatUiState.asStateFlow()
    val chatMessages: Flow<List<ChatMessage>> = repository.getChatMessages("PDF_CHAT")
    val documentSources: StateFlow<List<DocumentSource>> = repository.allDocumentSources.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val activeDocumentId = MutableStateFlow<String?>(null)
    val docContextText = MutableStateFlow("Upload text or select indexed study source material to begin RAG discussion with citation annotations...")

    // Exam Predictor
    private val _predictorUiState = MutableStateFlow<PredictorUiState>(PredictorUiState.Idle)
    val predictorUiState: StateFlow<PredictorUiState> = _predictorUiState.asStateFlow()

    // Quiz Generator
    private val _quizUiState = MutableStateFlow<QuizUiState>(QuizUiState.Idle)
    val quizUiState: StateFlow<QuizUiState> = _quizUiState.asStateFlow()
    val activeQuizQuestions = MutableStateFlow<List<QuizQuestion>>(emptyList())
    val activeQuizScore = MutableStateFlow(0)
    val currentQuestionIndex = MutableStateFlow(0)

    // Flashcard revision list
    private val _flashcardUiState = MutableStateFlow<FlashcardUiState>(FlashcardUiState.Idle)
    val flashcardUiState: StateFlow<FlashcardUiState> = _flashcardUiState.asStateFlow()
    val activeFlashcards = MutableStateFlow<List<Flashcard>>(emptyList())
    val currentCardIndex = MutableStateFlow(0)
    val isCardFlipped = MutableStateFlow(false)

    // Phase 5 professional Spaced Repetition states
    val allFlashcardDecks: StateFlow<List<FlashcardDeckEntity>> = repository.allFlashcardDecks.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val allReviewSessions: StateFlow<List<ReviewSessionEntity>> = repository.allReviewSessions.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val allFlashcardEntities: StateFlow<List<FlashcardEntity>> = repository.allFlashcardEntities.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    
    val activeDeckId = MutableStateFlow<String?>(null)
    val activeDeckCards = MutableStateFlow<List<FlashcardEntity>>(emptyList())
    val activeDeckIndex = MutableStateFlow(0)
    val isDeckCardFlipped = MutableStateFlow(false)
    val flashcardLearningMode = MutableStateFlow("Classic") // "Classic", "Rapid Revision", "Exam Sprint", "Weak Topics", "Favorites Only"
    
    val activeSessionReviewedCount = MutableStateFlow(0)
    val activeSessionSuccessCount = MutableStateFlow(0)
    val reviewSessionStartTime = MutableStateFlow(0L)
    
    val aiMemoryCoachState = MutableStateFlow<String>("Select a revision pack or complete a study session to generate cognitive Neuro-Coaching feedback.")

    // Study Planner
    private val _plannerUiState = MutableStateFlow<PlannerUiState>(PlannerUiState.Idle)
    val plannerUiState: StateFlow<PlannerUiState> = _plannerUiState.asStateFlow()

    // Viva Coach Voice/Oral Practice (PHASE 6 EXTENSIONS)
    private val _vivaUiState = MutableStateFlow<VivaUiState>(VivaUiState.Idle)
    val vivaUiState: StateFlow<VivaUiState> = _vivaUiState.asStateFlow()
    val vivaMessages: Flow<List<ChatMessage>> = repository.getChatMessages("VIVA_COACH")
    val vivaTopicContext = MutableStateFlow("Artificial Intelligence in Modern Computing")

    val allVivaSessions: StateFlow<List<VivaSessionEntity>> = repository.allVivaSessions
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val activeVivaSessionId = MutableStateFlow<String?>(null)
    val activeVivaSession = MutableStateFlow<VivaSessionEntity?>(null)
    val activeVivaQuestions = MutableStateFlow<List<VivaQuestionEntity>>(emptyList())
    val selectedVivaSessionDetails = MutableStateFlow<VivaSessionEntity?>(null)
    val selectedVivaQuestionsList = MutableStateFlow<List<VivaQuestionEntity>>(emptyList())

    // Voice recognition feeds
    val liveSpeechText = MutableStateFlow("")
    val isMicListening = MutableStateFlow(false)
    val recErrorMsg = MutableStateFlow<String?>(null)

    // Examiner stats and flows
    val currentVivaMode = MutableStateFlow("Subject Viva") // Subject Viva, Technical Interview, HR Interview, Placement Prep, Rapid Fire, Project Defense
    val currentVivaSubject = MutableStateFlow("Computer Science")
    val currentVivaTopic = MutableStateFlow("General Concept")
    val activeVivaQuestionText = MutableStateFlow("")
    val currentTurnIndex = MutableStateFlow(1)
    val currentVivaQuestionEntityId = MutableStateFlow("")

    // Real-time scores averages and parameters
    val realTimeConfidence = MutableStateFlow(80)
    val realTimeClarity = MutableStateFlow(80)
    val realTimeDepth = MutableStateFlow(80)
    val vivaTurnEvaluation = MutableStateFlow("")
    val isContradictionDetected = MutableStateFlow(false)
    val contradictionNote = MutableStateFlow("")
    val feedbackWeakAreas = MutableStateFlow<List<String>>(emptyList())
    val feedbackRevisionTopics = MutableStateFlow("Core Syllabus Topics")

    // Doubt solver / Image Doubt state
    private val _doubtUiState = MutableStateFlow<DoubtUiState>(DoubtUiState.Idle)
    val doubtUiState: StateFlow<DoubtUiState> = _doubtUiState.asStateFlow()

    // Assignments & Homework state
    private val _assignmentUiState = MutableStateFlow<AssignmentUiState>(AssignmentUiState.Idle)
    val assignmentUiState: StateFlow<AssignmentUiState> = _assignmentUiState.asStateFlow()

    // Mind Map layout state
    private val _mindMapUiState = MutableStateFlow<MindMapUiState>(MindMapUiState.Idle)
    val mindMapUiState: StateFlow<MindMapUiState> = _mindMapUiState.asStateFlow()

    // --- PHASE 7 MULTI-AGENT STATE VARIABLES ---
    private val agentCoordinator = AgentCoordinator(repository)

    private val _agentHubUiState = MutableStateFlow<AgentHubUiState>(AgentHubUiState.Idle)
    val agentHubUiState: StateFlow<AgentHubUiState> = _agentHubUiState.asStateFlow()

    val allAgentMemories: StateFlow<List<AgentMemoryEntity>> = repository.allAgentMemories
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val selectedActiveAgent = MutableStateFlow(AgentType.TEACHER)
    val activeAgentInputText = MutableStateFlow("")
    val activeAgentPdfContext = MutableStateFlow("")
    val unifiedStudentReport = MutableStateFlow<UnifiedStudentReport?>(null)

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
            checkKeyValidity()
        }
        setupVoiceServiceSubscribers()
    }

    private fun checkKeyValidity() {
        val key = BuildConfig.GEMINI_API_KEY
        val isInvalid = key.isEmpty() || key == "MY_GEMINI_API_KEY"
        apiKeyIsMissing.value = isInvalid
    }

    // --- Action Implementations ---

    // Notes Generation
    fun generateNotes(topic: String, noteType: String) {
        viewModelScope.launch {
            _notesUiState.value = NotesUiState.Generating
            val success = repository.generateAndSaveNotes(topic, noteType)
            if (success) {
                _notesUiState.value = NotesUiState.Success("Notes generated and saved successfully!")
            } else {
                _notesUiState.value = NotesUiState.Error("Failed to generate notes. Check internet connection or GEMINI_API_KEY initialization.")
            }
        }
    }

    // Smart Notes Generation Actions
    fun generateSmartNotes(
        documentId: String?,
        topic: String,
        noteType: String,
        subject: String,
        unit: String
    ) {
        viewModelScope.launch {
            _smartNotesUiState.value = SmartNotesUiState.Generating
            val response = repository.generateNotes(documentId, topic, noteType, subject, unit)
            
            if (response == "GEMINI_API_KEY_MISSING") {
                _smartNotesUiState.value = SmartNotesUiState.Error("Please configure your **GEMINI_API_KEY** in the AI Studio Secrets panel!")
            } else if (response.startsWith("API_CALL_ERROR")) {
                _smartNotesUiState.value = SmartNotesUiState.Error("Gemini Error: " + response.removePrefix("API_CALL_ERROR: "))
            } else {
                // Save to Room Database
                val notesId = java.util.UUID.randomUUID().toString()
                val notesEntity = NotesEntity(
                    id = notesId,
                    title = if (topic.isNotBlank()) "Notes: $topic" else "$noteType Study Guide ($subject)",
                    documentId = documentId,
                    noteType = noteType,
                    generatedContent = response,
                    generatedAt = System.currentTimeMillis(),
                    lastViewed = System.currentTimeMillis(),
                    subject = subject,
                    unit = unit,
                    favorite = false,
                    viewCount = 1
                )
                repository.saveGeneratedNotes(notesEntity)
                _smartNotesUiState.value = SmartNotesUiState.Success(notesEntity)
            }
        }
    }

    fun selectNotesEntity(notes: NotesEntity) {
        viewModelScope.launch {
            val updated = repository.loadNotes(notes.id)
            if (updated != null) {
                _smartNotesUiState.value = SmartNotesUiState.Success(updated)
            } else {
                _smartNotesUiState.value = SmartNotesUiState.Success(notes)
            }
        }
    }

    fun toggleFavoriteNotesEntity(id: String, favorite: Boolean) {
        viewModelScope.launch {
            repository.toggleNotesEntityFavorite(id, favorite)
            val current = _smartNotesUiState.value
            if (current is SmartNotesUiState.Success && current.notes.id == id) {
                _smartNotesUiState.value = SmartNotesUiState.Success(current.notes.copy(favorite = favorite))
            }
        }
    }

    fun deleteNotesEntity(id: String) {
        viewModelScope.launch {
            repository.deleteNotes(id)
            val current = _smartNotesUiState.value
            if (current is SmartNotesUiState.Success && current.notes.id == id) {
                _smartNotesUiState.value = SmartNotesUiState.Idle
            }
        }
    }

    fun clearNotesUiState() {
        _smartNotesUiState.value = SmartNotesUiState.Idle
    }

    fun saveDraftNote(title: String, topic: String, content: String, category: String) {
        viewModelScope.launch {
            repository.saveNoteDirectly(title, topic, content, category)
        }
    }

    fun deleteStudyNote(id: String) {
        viewModelScope.launch {
            repository.deleteNote(id)
        }
    }

    // PDF / Context Chat with RAG Pipeline
    fun uploadDocumentSimulation(fileName: String, content: String) {
        viewModelScope.launch {
            _chatUiState.value = ChatUiState.Loading
            repository.clearChatHistory("PDF_CHAT")
            val newDocId = repository.indexAndSaveDocument(fileName, content)
            activeDocumentId.value = newDocId
            docContextText.value = content
            _chatUiState.value = ChatUiState.Success("Document '$fileName' successfully chunked & RAG vector-indexed!")
        }
    }

    fun sendChatMessage(messageText: String) {
        if (messageText.isBlank()) return
        viewModelScope.launch {
            _chatUiState.value = ChatUiState.Loading
            repository.sendMessageInChat("PDF_CHAT", messageText, activeDocumentId.value)
            _chatUiState.value = ChatUiState.Idle
        }
    }

    fun selectActiveDocument(docId: String?, docTitle: String) {
        activeDocumentId.value = docId
        if (docId != null) {
            docContextText.value = "Selected indexed source: $docTitle"
        } else {
            docContextText.value = "Global retrieval index (all indexed documents searched)"
        }
    }

    fun clearPdfChat() {
        viewModelScope.launch {
            repository.clearChatHistory("PDF_CHAT")
        }
    }

    // Exam Prediction
    fun getExamPrediction(topic: String) {
        viewModelScope.launch {
            _predictorUiState.value = PredictorUiState.Loading
            val prediction = repository.generateExamPrediction(topic)
            if (prediction.startsWith("API_CALL_ERROR") || prediction == "GEMINI_API_KEY_MISSING") {
                _predictorUiState.value = PredictorUiState.Error("Unavailable. Verify API connection configuration.")
            } else {
                _predictorUiState.value = PredictorUiState.Success(prediction)
            }
        }
    }

    // Quiz Generator
    fun generateQuiz(topic: String) {
        viewModelScope.launch {
            _quizUiState.value = QuizUiState.Generating
            val success = repository.generateAndSaveQuiz(topic)
            if (success) {
                _quizUiState.value = QuizUiState.Idle
            } else {
                _quizUiState.value = QuizUiState.Error("Failed to auto-generate adaptive mock quiz.")
            }
        }
    }

    fun loadActiveQuiz(quiz: Quiz) {
        viewModelScope.launch {
            repository.getQuestionsForQuiz(quiz.id).collect { list ->
                activeQuizQuestions.value = list
                activeQuizScore.value = 0
                currentQuestionIndex.value = 0
                _quizUiState.value = QuizUiState.Answering(quiz)
            }
        }
    }

    fun selectQuizAnswer(question: QuizQuestion, answerIndex: String, totalQuestions: Int) {
        val updatedQuestions = activeQuizQuestions.value.map { q ->
            if (q.id == question.id) q.copy(selectedOption = answerIndex) else q
        }
        activeQuizQuestions.value = updatedQuestions

        // Check if selected is correct
        if (answerIndex == question.correctAnswer) {
            activeQuizScore.value = activeQuizScore.value + 1
        }
    }

    fun nextQuizQuestion(quiz: Quiz) {
        val index = currentQuestionIndex.value
        val questions = activeQuizQuestions.value
        if (index < questions.size - 1) {
            currentQuestionIndex.value = index + 1
        } else {
            // Save final quiz score
            viewModelScope.launch {
                repository.saveQuizScore(quiz, activeQuizScore.value)
                _quizUiState.value = QuizUiState.Finished(quiz, activeQuizScore.value, questions.size)
            }
        }
    }

    fun resetQuizGeneratorState() {
        _quizUiState.value = QuizUiState.Idle
        activeQuizQuestions.value = emptyList()
    }

    // Flashcards
    fun generateFlashcards(topic: String) {
        viewModelScope.launch {
            _flashcardUiState.value = FlashcardUiState.Generating
            val success = repository.generateAndSaveFlashcards(topic)
            if (success) {
                _flashcardUiState.value = FlashcardUiState.Idle
            } else {
                _flashcardUiState.value = FlashcardUiState.Error("Failed to generate. Ensure Gemini API key is valid.")
            }
        }
    }

    fun loadCardSet(setId: String) {
        viewModelScope.launch {
            repository.getCardsForSet(setId).collect { list ->
                activeFlashcards.value = list
                currentCardIndex.value = 0
                isCardFlipped.value = false
                _flashcardUiState.value = FlashcardUiState.Reviewing(setId)
            }
        }
    }

    fun rateCardDifficulty(difficulty: String) {
        val list = activeFlashcards.value
        val index = currentCardIndex.value
        if (list.isNotEmpty() && index < list.size) {
            val card = list[index]
            viewModelScope.launch {
                repository.updateFlashcardDifficulty(card, difficulty)
                
                if (index < list.size - 1) {
                    currentCardIndex.value = index + 1
                    isCardFlipped.value = false
                } else {
                    _flashcardUiState.value = FlashcardUiState.FinishedReviewing
                }
            }
        }
    }

    fun flipFlashcard() {
        isCardFlipped.value = !isCardFlipped.value
    }

    fun resetFlashcardsState() {
        _flashcardUiState.value = FlashcardUiState.Idle
        activeFlashcards.value = emptyList()
        activeDeckId.value = null
        activeDeckCards.value = emptyList()
        activeDeckIndex.value = 0
        isDeckCardFlipped.value = false
    }

    // --- Phase 5: Spaced Repetition Flashcard actions ---
    fun generatePhase5SpacedDecks(
        documentId: String?,
        subject: String,
        unit: String,
        topic: String,
        cardType: String,
        difficulty: String,
        notesId: String? = null,
        quizId: String? = null
    ) {
        viewModelScope.launch {
            _flashcardUiState.value = FlashcardUiState.Generating
            val deck = repository.generateSpacedFlashcardsDecks(
                documentId = documentId,
                subject = subject,
                unit = unit,
                topic = topic,
                cardType = cardType,
                difficulty = difficulty,
                notesId = notesId,
                quizId = quizId
            )
            if (deck != null) {
                _flashcardUiState.value = FlashcardUiState.Idle
                // Load the deck immediately
                startSpacedRevisionDeck(deck.id, "Classic")
            } else {
                _flashcardUiState.value = FlashcardUiState.Error("API Issue: Error constructing Spaced Flashcards. Please check internet connection or **GEMINI_API_KEY**!")
            }
        }
    }

    fun startSpacedRevisionDeck(deckId: String, mode: String) {
        viewModelScope.launch {
            val originalCards = repository.getFlashcardsForDeckList(deckId)
            // Apply learning mode filtering
            val filtered = when (mode) {
                "Weak Topics" -> originalCards.filter { it.easeFactor < 2.2f || it.successCount < 1 }
                "Favorites Only" -> originalCards.filter { it.isFavorite }
                "Exam Sprint" -> originalCards.sortedWith(compareByDescending<FlashcardEntity> { it.easeFactor }.thenBy { it.reviewInterval })
                "Rapid Revision" -> originalCards.sortedBy { it.reviewInterval }
                else -> originalCards // "Classic"
            }

            activeDeckId.value = deckId
            activeDeckCards.value = filtered
            activeDeckIndex.value = 0
            isDeckCardFlipped.value = false
            flashcardLearningMode.value = mode
            
            activeSessionReviewedCount.value = 0
            activeSessionSuccessCount.value = 0
            reviewSessionStartTime.value = System.currentTimeMillis()
            
            _flashcardUiState.value = FlashcardUiState.Reviewing(deckId)
            triggerMemoryCoachFeedback(deckId)
        }
    }

    fun flipDeckCard() {
        isDeckCardFlipped.value = !isDeckCardFlipped.value
    }

    fun rateDeckCard(rating: Int) {
        val cards = activeDeckCards.value
        val index = activeDeckIndex.value
        if (cards.isNotEmpty() && index < cards.size) {
            val card = cards[index]
            viewModelScope.launch {
                val updated = repository.submitFlashcardReview(card.id, rating)
                if (updated != null) {
                    // Update lists
                    activeDeckCards.value = cards.map { if (it.id == card.id) updated else it }
                }
                
                // Track review metrics
                activeSessionReviewedCount.value += 1
                if (rating >= 3) {
                    activeSessionSuccessCount.value += 1
                }

                if (index < cards.size - 1) {
                    activeDeckIndex.value = index + 1
                    isDeckCardFlipped.value = false
                } else {
                    // Save Review Session
                    saveActiveReviewSession()
                    _flashcardUiState.value = FlashcardUiState.FinishedReviewing
                }
            }
        }
    }

    private suspend fun saveActiveReviewSession() {
        val deckId = activeDeckId.value ?: return
        val durationSecs = (System.currentTimeMillis() - reviewSessionStartTime.value) / 1000L
        val totalReviewed = activeSessionReviewedCount.value
        val totalSuccess = activeSessionSuccessCount.value
        val score = if (totalReviewed > 0) (totalSuccess.toFloat() / totalReviewed.toFloat()) * 100f else 100f
        
        val session = ReviewSessionEntity(
            id = java.util.UUID.randomUUID().toString(),
            deckId = deckId,
            reviewedAt = System.currentTimeMillis(),
            duration = durationSecs.coerceAtLeast(1L),
            cardsReviewed = totalReviewed,
            retentionScore = score
        )
        repository.insertReviewSession(session)
    }

    fun toggleCardBookmarked(cardId: String) {
        viewModelScope.launch {
            val list = activeDeckCards.value
            val card = list.find { it.id == cardId } ?: return@launch
            val updatedVal = !card.isBookmarked
            repository.toggleFlashcardBookmark(cardId, updatedVal)
            activeDeckCards.value = list.map { if (it.id == cardId) it.copy(isBookmarked = updatedVal) else it }
        }
    }

    fun toggleCardFavorited(cardId: String) {
        viewModelScope.launch {
            val list = activeDeckCards.value
            val card = list.find { it.id == cardId } ?: return@launch
            val updatedVal = !card.isFavorite
            repository.toggleFlashcardFavorite(cardId, updatedVal)
            activeDeckCards.value = list.map { if (it.id == cardId) it.copy(isFavorite = updatedVal) else it }
        }
    }

    fun deleteStudyDeck(deckId: String) {
        viewModelScope.launch {
            repository.deleteFlashcardDeck(deckId)
            if (activeDeckId.value == deckId) {
                resetFlashcardsState()
            }
        }
    }

    fun triggerMemoryCoachFeedback(deckId: String) {
        viewModelScope.launch {
            aiMemoryCoachState.value = "Analyzing memory decay patterns with Gemini Memory Coach..."
            val deck = repository.allFlashcardDecks.firstOrNull()?.find { it.id == deckId }
            val cards = repository.getFlashcardsForDeckList(deckId)
            
            if (cards.isEmpty()) {
                aiMemoryCoachState.value = "No cards selected. Play is needed to produce memory analysis summaries."
                return@launch
            }
            
            val weak = cards.filter { it.easeFactor < 2.2f }.take(3)
            val weakText = if (weak.isNotEmpty()) weak.joinToString(", ") { it.frontText } else "None (Excellent Retention)"
            
            val prompt = """
                You are 'AI Study Memory Advisor'. Support the student reviewing these flashcard stats:
                - Deck: ${deck?.title ?: "Revision Pack"} (${deck?.topic ?: ""})
                - Subject: ${deck?.subject ?: "Default"}
                - Total studied items: ${cards.size}
                - Average Mastery: ${deck?.masteryLevel ?: 0f}%
                - Flagged weak terms: $weakText
                
                Please generate:
                1. Cognitive Weak Areas
                2. Spaced Repetition Optimization suggestion
                3. Motivating action tips for tomorrow
                Keep the content highly structured, scientific, and concise (under 160 words). No markdown code fencing.
            """.trimIndent()
            
            val response = repository.askGemini(prompt, "You are a professional Cognitive Psychology Professor and Memory Coach.")
            if (response != "GEMINI_API_KEY_MISSING" && !response.startsWith("API_CALL_ERROR")) {
                aiMemoryCoachState.value = response
            } else {
                aiMemoryCoachState.value = "💡 Tip: Review terms with low Ease Factor (< 2.5f) every day to shift from short-term to permanent semantic memory."
            }
        }
    }

    // Study Planner
    fun generateStudyPlan(examDate: String, goal: String) {
        viewModelScope.launch {
            _plannerUiState.value = PlannerUiState.Generating
            val success = repository.generateAndSaveStudyPlan(examDate, goal)
            if (success) {
                _plannerUiState.value = PlannerUiState.Idle
            } else {
                _plannerUiState.value = PlannerUiState.Error("Failed to generate schedules dynamically.")
            }
        }
    }

    fun toggleTaskCompletion(task: StudyTask) {
        viewModelScope.launch {
            repository.updateTaskStatus(task, !task.isCompleted)
        }
    }

    // --- PHASE 6 VIVA COACH VOX ENGINE ---

    private fun setupVoiceServiceSubscribers() {
        voiceService.onSpeechResults = { text ->
            if (vivaUiState.value == VivaUiState.Active && text.isNotBlank()) {
                liveSpeechText.value = text
                submitVivaSpeechAnswer(text)
            }
        }
        voiceService.onSpeechError = { error ->
            recErrorMsg.value = error
            isMicListening.value = false
        }
        voiceService.onSpeechStateChange = { listening ->
            isMicListening.value = listening
        }
    }

    fun triggerVoiceTtsSpeak(text: String) {
        voiceService.speak(text)
    }

    fun stopVoiceTtsSpeak() {
        voiceService.stopSpeaking()
    }

    fun startListeningToVoice() {
        recErrorMsg.value = null
        voiceService.startListening()
    }

    fun stopListeningToVoice() {
        voiceService.stopListening()
    }

    // Begin a full assessment
    fun beginVivaSession(mode: String, subject: String, topic: String) {
        currentVivaMode.value = mode
        currentVivaSubject.value = if (subject.isNotBlank()) subject else "Advanced Engineering"
        currentVivaTopic.value = if (topic.isNotBlank()) topic else "Syllabus Foundations"
        vivaTopicContext.value = topic
        currentTurnIndex.value = 1
        liveSpeechText.value = ""
        vivaTurnEvaluation.value = ""
        isContradictionDetected.value = false
        contradictionNote.value = ""

        val sessionId = java.util.UUID.randomUUID().toString()
        activeVivaSessionId.value = sessionId

        viewModelScope.launch {
            _vivaUiState.value = VivaUiState.Thinking
            repository.clearChatHistory("VIVA_COACH")

            // Create initial VivaSessionEntity in DB
            val session = VivaSessionEntity(
                id = sessionId,
                title = "$mode: $topic",
                subject = currentVivaSubject.value,
                topic = topic,
                startedAt = System.currentTimeMillis(),
                endedAt = 0L,
                duration = 0L,
                overallScore = 0,
                confidenceScore = 0,
                communicationScore = 0,
                technicalScore = 0,
                vivaMode = mode
            )
            repository.saveVivaSession(session)
            activeVivaSession.value = session

            // Format a simple welcome question
            val initialPrompt = """
                Generate the starting question for a $mode on subject '$subject', focusing on '$topic'.
                Tone should be like an academic oral assessor. Return the starting question as clean text.
            """.trimIndent()
            
            val welcomeText = repository.askGemini(
                prompt = initialPrompt,
                system = "You are a professional examiner. Be concise and ask an engaging, direct initial question."
            )

            // Save welcome msg
            repository.saveNoteDirectly("System Initializer", "Viva Voce initiation", "Let us begin.", "VIVA_COACH")
            val aiMsg = ChatMessage(sessionType = "VIVA_COACH", sender = "AI", text = welcomeText)
            db.appDao().insertChatMessage(aiMsg)

            activeVivaQuestionText.value = welcomeText
            currentVivaQuestionEntityId.value = java.util.UUID.randomUUID().toString()

            // Speak welcoming starting question
            voiceService.speak(welcomeText)

            _vivaUiState.value = VivaUiState.Active
        }
    }

    // Submit user response
    fun submitVivaSpeechAnswer(userAnswer: String) {
        if (userAnswer.isBlank()) return
        val sessionId = activeVivaSessionId.value ?: return
        val currentQuestion = activeVivaQuestionText.value
        val mode = currentVivaMode.value
        val subject = currentVivaSubject.value
        val topic = currentVivaTopic.value
        val turn = currentTurnIndex.value

        viewModelScope.launch {
            _vivaUiState.value = VivaUiState.Thinking
            voiceService.stopSpeaking()

            // Insert Student Answer into chat logs
            val userMsg = ChatMessage(sessionType = "VIVA_COACH", sender = "USER", text = userAnswer)
            db.appDao().insertChatMessage(userMsg)

            // Fetch last chat messages context
            var historyStr = ""
            db.appDao().getMessagesForSession("VIVA_COACH").collect { list ->
                historyStr = list.takeLast(6).joinToString("\n") { "${it.sender}: ${it.text}" }
            }

            // Call adaptive logic and scoring
            val turnResult = repository.generateVivaTurn(
                mode = mode,
                subject = subject,
                topic = topic,
                historyJson = historyStr,
                currentAnswer = userAnswer,
                currentQuestion = currentQuestion
            )

            if (turnResult != null) {
                val profSpeech = turnResult.optString("professorSpeech", "Let us move to the next topic.")
                val score = turnResult.optInt("evaluationScore", 75)
                val feedback = turnResult.optString("evaluationFeedback", "Fair response.")
                val adaptiveAction = turnResult.optString("adaptiveAction", "INCREASE_DIFFICULTY")
                val isContradiction = turnResult.optBoolean("inconsistencyDetected", false)
                val contradictionDetails = turnResult.optString("inconsistencyDetails", "")
                val estConfidence = turnResult.optInt("estimatedConfidence", 80)
                val commClarity = turnResult.optInt("communicationClarity", 80)
                val techDepth = turnResult.optInt("technicalDepth", 80)

                val weakArr = turnResult.optJSONArray("weakAreas")
                val weakList = mutableListOf<String>()
                if (weakArr != null) {
                    for (i in 0 until weakArr.length()) {
                        weakList.add(weakArr.getString(i))
                    }
                }
                feedbackWeakAreas.value = weakList
                feedbackRevisionTopics.value = turnResult.optString("suggestedRevision", "Core foundations")

                realTimeConfidence.value = estConfidence
                realTimeClarity.value = commClarity
                realTimeDepth.value = techDepth
                vivaTurnEvaluation.value = feedback
                isContradictionDetected.value = isContradiction
                contradictionNote.value = contradictionDetails

                // Save this question and evaluation to the database
                val questionEntity = VivaQuestionEntity(
                    id = currentVivaQuestionEntityId.value.ifEmpty { java.util.UUID.randomUUID().toString() },
                    sessionId = sessionId,
                    question = currentQuestion,
                    answer = userAnswer,
                    score = score,
                    feedback = "$feedback (Adaptive Path: $adaptiveAction)",
                    citation = "Adaptive metrics -> Confidence: $estConfidence, Clarity: $commClarity, Depth: $techDepth"
                )
                repository.saveVivaQuestion(questionEntity)

                // Insert Professor response to Chat messages
                val aiMsgText = if (isContradiction) {
                    "⚠️ [CONTRADICTION CHALLENGE] $contradictionDetails\n\n$profSpeech"
                } else {
                    "🎓 [Evaluation: $score%] $feedback\n\n$profSpeech"
                }
                val aiMsg = ChatMessage(sessionType = "VIVA_COACH", sender = "AI", text = aiMsgText)
                db.appDao().insertChatMessage(aiMsg)

                // Speak Next Question
                voiceService.speak(profSpeech)

                if (turn >= 5) {
                    finalizeVivaSessionExecution()
                } else {
                    currentTurnIndex.value = turn + 1
                    activeVivaQuestionText.value = profSpeech
                    currentVivaQuestionEntityId.value = java.util.UUID.randomUUID().toString()
                    _vivaUiState.value = VivaUiState.Active
                }
            } else {
                val fallbackQuestion = "Interesting answer. Let's look at another detail. Can you elaborate further on how this applies to modern computing systems?"
                val aiMsg = ChatMessage(sessionType = "VIVA_COACH", sender = "AI", text = "[Helper] $fallbackQuestion")
                db.appDao().insertChatMessage(aiMsg)
                voiceService.speak(fallbackQuestion)

                currentTurnIndex.value = turn + 1
                activeVivaQuestionText.value = fallbackQuestion
                currentVivaQuestionEntityId.value = java.util.UUID.randomUUID().toString()
                _vivaUiState.value = VivaUiState.Active
            }
        }
    }

    private suspend fun finalizeVivaSessionExecution() {
        val sessionId = activeVivaSessionId.value ?: return
        val started = activeVivaSession.value?.startedAt ?: System.currentTimeMillis()
        val durationSeconds = (System.currentTimeMillis() - started) / 1000

        val questions = repository.getQuestionsForVivaSessionList(sessionId)
        val overall = if (questions.isNotEmpty()) questions.map { it.score }.average().toInt() else 75
        
        val confidenceAgg = realTimeConfidence.value
        val communicationAgg = realTimeClarity.value
        val technicalAgg = realTimeDepth.value

        val finalSession = VivaSessionEntity(
            id = sessionId,
            title = "${currentVivaMode.value}: ${currentVivaTopic.value}",
            subject = currentVivaSubject.value,
            topic = currentVivaTopic.value,
            startedAt = started,
            endedAt = System.currentTimeMillis(),
            duration = durationSeconds,
            overallScore = overall,
            confidenceScore = confidenceAgg,
            communicationScore = communicationAgg,
            technicalScore = technicalAgg,
            vivaMode = currentVivaMode.value
        )
        repository.saveVivaSession(finalSession)
        activeVivaSession.value = finalSession

        selectedVivaSessionDetails.value = finalSession
        selectedVivaQuestionsList.value = questions

        _vivaUiState.value = VivaUiState.ResultsScreen
    }

    fun loadHistoricalSession(sessionId: String) {
        viewModelScope.launch {
            val session = repository.getVivaSessionById(sessionId)
            if (session != null) {
                selectedVivaSessionDetails.value = session
                val qList = repository.getQuestionsForVivaSessionList(sessionId)
                selectedVivaQuestionsList.value = qList
                _vivaUiState.value = VivaUiState.ResultsScreen
            }
        }
    }

    fun enterVivaTopic(vivaTopic: String) {
        beginVivaSession("Subject Viva", "Computer Science", vivaTopic)
    }

    fun submitVivaUserAnswer(text: String) {
        submitVivaSpeechAnswer(text)
    }

    fun clearVivaSession() {
        viewModelScope.launch {
            repository.clearChatHistory("VIVA_COACH")
            _vivaUiState.value = VivaUiState.Idle
        }
    }

    fun setVivaUiState(state: VivaUiState) {
        _vivaUiState.value = state
    }

    override fun onCleared() {
        super.onCleared()
        try {
            voiceService.destroy()
        } catch (e: Exception) {
            // suppress cleanup errors
        }
    }

    // --- PHASE 7 MULTI-AGENT FUNCTIONS ---
    fun askAgent(query: String, manualType: AgentType? = null, pdfContext: String = "") {
        if (query.isBlank()) return
        viewModelScope.launch {
            _agentHubUiState.value = AgentHubUiState.Thinking
            try {
                val response = agentCoordinator.processAgentRequest(query, manualType, pdfContext)
                _agentHubUiState.value = AgentHubUiState.MultiAgentInteraction(response)
                
                // Dynamically compile a report using any stored session memories
                val currentMemories = repository.allAgentMemories.first()
                if (currentMemories.isNotEmpty()) {
                    val fallbackResponses = currentMemories.take(5).map { memory ->
                        val parsedAgent = try { AgentType.valueOf(memory.agentType) } catch(e: Exception) { AgentType.TEACHER }
                        AgentResponse(
                            agentType = parsedAgent,
                            text = memory.summary,
                            summaryOfAction = memory.summary,
                            keyMetrics = mapOf("estimated_mastery" to 80),
                            suggestions = listOf("Deepen grasp on current core chapters.")
                        )
                    }
                    val compiledReport = agentCoordinator.generateStaticReportFromMemories(fallbackResponses, memoryHeading(currentMemories))
                    unifiedStudentReport.value = compiledReport
                }
            } catch (e: Exception) {
                _agentHubUiState.value = AgentHubUiState.Error("Agent interaction failed: ${e.message}")
            }
        }
    }

    private fun memoryHeading(memories: List<AgentMemoryEntity>): String {
        return memories.firstOrNull()?.topic ?: "Integrated Concepts"
    }

    fun triggerCollaborationWorkflow(topicOfStudy: String, pdfContext: String = "") {
        if (topicOfStudy.isBlank()) return
        viewModelScope.launch {
            _agentHubUiState.value = AgentHubUiState.Thinking
            try {
                val workflowResult = agentCoordinator.executeCollaborationWorkflow(topicOfStudy, pdfContext)
                _agentHubUiState.value = AgentHubUiState.CollaborationComplete(workflowResult)
                unifiedStudentReport.value = workflowResult.report
            } catch (e: Exception) {
                _agentHubUiState.value = AgentHubUiState.Error("Collaborative workflow failed: ${e.message}")
            }
        }
    }

    fun clearAgentHubMemories() {
        viewModelScope.launch {
            repository.clearAgentMemories()
            _agentHubUiState.value = AgentHubUiState.Idle
            unifiedStudentReport.value = null
        }
    }

    fun setAgentHubUiState(state: AgentHubUiState) {
        _agentHubUiState.value = state
    }

    // Doubt Solver
    fun solveDoubt(doubtText: String, simulatedImageUri: String? = null) {
        if (doubtText.isBlank()) return
        viewModelScope.launch {
            _doubtUiState.value = DoubtUiState.Thinking
            val contextNote = if (simulatedImageUri != null) "Analysis of attached schematic image and student query: " else ""
            val output = geminiService.generateNotes("$contextNote $doubtText", "Doubt Core Solution")
            
            if (output == "GEMINI_API_KEY_MISSING" || output.startsWith("API_CALL_ERROR")) {
                _doubtUiState.value = DoubtUiState.Error("Doubt execution failed. Missing key.")
            } else {
                _doubtUiState.value = DoubtUiState.Solved(output)
            }
        }
    }

    fun resetDoubtSolver() {
        _doubtUiState.value = DoubtUiState.Idle
    }

    // Assignment Writer
    fun writeAssignment(topic: String, formatRequirements: String) {
        viewModelScope.launch {
            _assignmentUiState.value = AssignmentUiState.Generating
            val response = repository.writeAssignment(topic, formatRequirements)
            if (response == "GEMINI_API_KEY_MISSING" || response.startsWith("API_CALL_ERROR")) {
                _assignmentUiState.value = AssignmentUiState.Error("An error occurred generating your paper layout. Please check config.")
            } else {
                _assignmentUiState.value = AssignmentUiState.Success(response)
            }
        }
    }

    fun resetAssignmentState() {
        _assignmentUiState.value = AssignmentUiState.Idle
    }

    // Mind Map
    fun generateMindMap(topic: String) {
        viewModelScope.launch {
            _mindMapUiState.value = MindMapUiState.Generating
            val response = repository.generateMindMap(topic)
            if (response == "GEMINI_API_KEY_MISSING" || response.startsWith("API_CALL_ERROR")) {
                _mindMapUiState.value = MindMapUiState.Error("Failed to map connections.")
            } else {
                _mindMapUiState.value = MindMapUiState.Success(response)
            }
        }
    }

    fun resetMindMapState() {
        _mindMapUiState.value = MindMapUiState.Idle
    }

    // --- AI Quiz & Assessment Engine states, timer ticker and gamification --
    
    val allQuizEntities: StateFlow<List<QuizEntity>> = repository.allQuizEntities
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
        
    val allQuizAttempts: StateFlow<List<QuizAttemptEntity>> = repository.allQuizAttempts
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Assessment State Machine: Idle, Generating, ERROR, ACTIVE_PLAY, REVIEW
    private val _assessmentState = MutableStateFlow<AssessmentState>(AssessmentState.Idle)
    val assessmentState: StateFlow<AssessmentState> = _assessmentState.asStateFlow()

    // Active playing values
    val playQuizEntity = MutableStateFlow<QuizEntity?>(null)
    val playQuestions = MutableStateFlow<List<QuestionEntity>>(emptyList())
    val playCurrentIndex = MutableStateFlow(0)
    val playTimerSeconds = MutableStateFlow(0L)
    val playBookmarks = MutableStateFlow<Set<String>>(emptySet())
    val playFlags = MutableStateFlow<Set<String>>(emptySet())
    val quizSelectedAnswers = MutableStateFlow<Map<String, String>>(emptyMap()) // questionId -> userAnswerChar

    private val prefs = getApplication<Application>().getSharedPreferences("smart_study_game_prefs", android.content.Context.MODE_PRIVATE)
    val userXp = MutableStateFlow(prefs.getInt("user_xp", 150))
    val dailyStreak = MutableStateFlow(prefs.getInt("daily_streak", 3))

    private var timerJob: kotlinx.coroutines.Job? = null

    // Setup Streak & Gamified variables
    init {
        updateStreakOnSessionStart()
    }

    private fun updateStreakOnSessionStart() {
        val todayStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
        val lastDate = prefs.getString("last_active_date", "")
        if (lastDate != todayStr) {
            val count = prefs.getInt("daily_streak", 3)
            val updated = if (lastDate == getDaysAgo(1)) count + 1 else 1
            prefs.edit()
                .putString("last_active_date", todayStr)
                .putInt("daily_streak", updated)
                .apply()
            dailyStreak.value = updated
        }
    }

    private fun getDaysAgo(days: Int): String {
        val cal = java.util.Calendar.getInstance()
        cal.add(java.util.Calendar.DATE, -days)
        return java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(cal.time)
    }

    fun addXpPoints(points: Int) {
        val current = prefs.getInt("user_xp", 150)
        val expanded = current + points
        prefs.edit().putInt("user_xp", expanded).apply()
        userXp.value = expanded
    }

    // Build assessment actions
    fun generateAssessmentQuiz(
        documentId: String?,
        subject: String,
        unit: String,
        topic: String,
        difficulty: String, // Easy, Medium, Hard, Expert
        questionType: String, // MCQ, TRUE_FALSE etc.
        questionCount: Int,
        examMode: String // "NONE", "UNIT_TEST", "MIDTERM_TEST", "END_SEMESTER", "MOCK_INTERVIEW"
    ) {
        viewModelScope.launch {
            _assessmentState.value = AssessmentState.Generating
            val quiz = repository.generateAiQuiz(
                documentId = documentId,
                subject = subject.ifBlank { "University Subject" },
                unit = unit.ifBlank { "Unit 1" },
                topic = topic.ifBlank { "General Syllabus" },
                difficulty = difficulty,
                questionType = questionType,
                questionCount = questionCount
            )

            if (quiz == null) {
                _assessmentState.value = AssessmentState.Error("API Issue: Error generating quiz with Gemini or raw format error. Please check your **GEMINI_API_KEY**!")
            } else {
                addXpPoints(40) // Generated Bonus reward
                selectQuizPlay(quiz)
            }
        }
    }

    fun selectQuizPlay(quiz: QuizEntity) {
        viewModelScope.launch {
            val questions = repository.getQuestionsForQuizEntityList(quiz.id)
            playQuizEntity.value = quiz
            playQuestions.value = questions
            playCurrentIndex.value = 0
            playTimerSeconds.value = 0L
            playBookmarks.value = emptySet()
            playFlags.value = emptySet()
            
            // Map saved responses
            val answersMap = questions.filter { it.userAns != null }.associate { it.id to it.userAns!! }
            quizSelectedAnswers.value = answersMap

            _assessmentState.value = AssessmentState.Playing(quiz)
            startQuizTimer()
        }
    }

    private fun startQuizTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                kotlinx.coroutines.delay(1000)
                playTimerSeconds.value = playTimerSeconds.value + 1
            }
        }
    }

    fun stopQuizTimer() {
        timerJob?.cancel()
    }

    fun saveSelectedAnswer(questionId: String, answer: String) {
        val currentMap = quizSelectedAnswers.value.toMutableMap()
        currentMap[questionId] = answer
        quizSelectedAnswers.value = currentMap

        viewModelScope.launch {
            repository.submitQuestionAnswer(questionId, answer)
        }
    }

    fun toggleBookmark(questionId: String) {
        val current = playBookmarks.value.toMutableSet()
        if (current.contains(questionId)) current.remove(questionId) else current.add(questionId)
        playBookmarks.value = current
    }

    fun toggleFlag(questionId: String) {
        val current = playFlags.value.toMutableSet()
        if (current.contains(questionId)) current.remove(questionId) else current.add(questionId)
        playFlags.value = current
    }

    fun submitAssessmentQuiz() {
        stopQuizTimer()
        val quiz = playQuizEntity.value ?: return
        val questions = playQuestions.value
        val answers = quizSelectedAnswers.value

        var correctCount = 0
        questions.forEach { question ->
            val userAns = answers[question.id]?.trim()?.lowercase()
            val correct = question.correctAnswer.trim().lowercase()
            if (userAns != null && userAns.isNotEmpty() && (userAns == correct || correct.contains(userAns))) {
                correctCount++
            }
        }

        viewModelScope.launch {
            repository.submitQuizAttempt(
                quizId = quiz.id,
                score = correctCount,
                totalQuestions = questions.size,
                durationSeconds = playTimerSeconds.value
            )
            // XP Reward
            val baseXP = 100
            val scoreXP = correctCount * 25
            addXpPoints(baseXP + scoreXP)

            val updatedQuiz = repository.getQuizEntity(quiz.id) ?: quiz.copy(score = correctCount, percentage = (correctCount.toFloat() / questions.size) * 100f, completionStatus = "COMPLETED")
            _assessmentState.value = AssessmentState.Finished(updatedQuiz, correctCount, questions.size, playTimerSeconds.value)
        }
    }

    fun exitToAssessmentHome() {
        stopQuizTimer()
        _assessmentState.value = AssessmentState.Idle
        playQuizEntity.value = null
        playQuestions.value = emptyList()
    }

    fun deleteEvaluationQuiz(id: String) {
        viewModelScope.launch {
            repository.deleteQuiz(id)
        }
    }
}

sealed interface AssessmentState {
    object Idle : AssessmentState
    object Generating : AssessmentState
    data class Playing(val quiz: QuizEntity) : AssessmentState
    data class Finished(val quiz: QuizEntity, val score: Int, val totalQuestions: Int, val timeSpentSeconds: Long) : AssessmentState
    data class Error(val message: String) : AssessmentState
}


// Sealed states representing robust UI behaviors
sealed interface NotesUiState {
    object Idle : NotesUiState
    object Generating : NotesUiState
    data class Success(val message: String) : NotesUiState
    data class Error(val error: String) : NotesUiState
}

sealed interface SmartNotesUiState {
    object Idle : SmartNotesUiState
    object Generating : SmartNotesUiState
    data class Success(val notes: NotesEntity) : SmartNotesUiState
    data class Error(val error: String) : SmartNotesUiState
}

sealed interface ChatUiState {
    object Idle : ChatUiState
    object Loading : ChatUiState
    data class Success(val message: String) : ChatUiState
    data class Error(val error: String) : ChatUiState
}

sealed interface PredictorUiState {
    object Idle : PredictorUiState
    object Loading : PredictorUiState
    data class Success(val rawResult: String) : PredictorUiState
    data class Error(val error: String) : PredictorUiState
}

sealed interface QuizUiState {
    object Idle : QuizUiState
    object Generating : QuizUiState
    data class Answering(val quiz: Quiz) : QuizUiState
    data class Finished(val quiz: Quiz, val score: Int, val totalQuestions: Int) : QuizUiState
    data class Error(val error: String) : QuizUiState
}

sealed interface FlashcardUiState {
    object Idle : FlashcardUiState
    object Generating : FlashcardUiState
    data class Reviewing(val setId: String) : FlashcardUiState
    object FinishedReviewing : FlashcardUiState
    data class Error(val error: String) : FlashcardUiState
}

sealed interface PlannerUiState {
    object Idle : PlannerUiState
    object Generating : PlannerUiState
    data class Error(val error: String) : PlannerUiState
}

sealed interface VivaUiState {
    object Idle : VivaUiState
    object Active : VivaUiState
    object Thinking : VivaUiState
    object ResultsScreen : VivaUiState
    object FeedbackScreen : VivaUiState
    object CareerPrep : VivaUiState
    data class Error(val error: String) : VivaUiState
}

sealed interface DoubtUiState {
    object Idle : DoubtUiState
    object Thinking : DoubtUiState
    data class Solved(val solutionMarkdown: String) : DoubtUiState
    data class Error(val error: String) : DoubtUiState
}

sealed interface AssignmentUiState {
    object Idle : AssignmentUiState
    object Generating : AssignmentUiState
    data class Success(val responseMarkdown: String) : AssignmentUiState
    data class Error(val error: String) : AssignmentUiState
}

sealed interface MindMapUiState {
    object Idle : MindMapUiState
    object Generating : MindMapUiState
    data class Success(val mindMapMarkdown: String) : MindMapUiState
    data class Error(val error: String) : MindMapUiState
}

sealed interface AgentHubUiState {
    object Idle : AgentHubUiState
    object Thinking : AgentHubUiState
    data class MultiAgentInteraction(val response: AgentResponse) : AgentHubUiState
    data class CollaborationComplete(val workflow: CollaborativeWorkflowResult) : AgentHubUiState
    data class Error(val error: String) : AgentHubUiState
}
