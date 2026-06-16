import 'dart:async';
import 'dart:convert';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../models/study_models.dart';
import '../services/database_service.dart';
import '../services/gemini_service.dart';

// Complete App UI State Container matching AppViewModel.kt
class AppState {
  final List<Course> courses;
  final List<Subject> subjects;
  final String selectedCourseId;
  final int onboardingStep;
  final String onboardingContext;

  final List<NotesEntity> notesList;
  final NotesEntity? activeNote;
  final bool isGeneratingNote;
  final String noteGenerationError;

  final List<QuizEntity> quizList;
  final QuizEntity? activeQuiz;
  final List<QuestionEntity> activeQuestions;
  final int activeQuestionIndex;
  final bool isGeneratingQuiz;
  final String quizError;
  final int quizTimerSeconds;

  final List<FlashcardDeckEntity> flashcardDecks;
  final FlashcardDeckEntity? activeDeck;
  final List<FlashcardEntity> activeDeckCards;
  final int activeDeckCardIndex;
  final bool isDeckCardFlipped;
  final bool isGeneratingFlashcards;

  final List<StudyPlan> studyPlans;
  final StudyPlan? activeStudyPlan;
  final List<StudyTask> activeStudyTasks;
  final bool isGeneratingStudyPlan;

  final List<VivaSessionEntity> vivaSessions;
  final VivaSessionEntity? activeVivaSession;
  final List<ChatMessage> pdfChatMessages;
  final List<ChatMessage> vivaChatMessages;
  final bool isVivaSessionActive;
  final int vivaXPPointsEarned;
  final String vivaSpeechFeedback;
  final String currentVivaProfessorSpeech;
  final bool isVoiceListening;
  final String recordedVoiceText;

  final List<AgentMemoryEntity> agentMemories;
  final String activeAgentType;
  final List<ChatMessage> agentChatHistory;
  final bool isAgentGenerating;

  final String assignmentOutput;
  final bool isGeneratingAssignment;
  final String mindMapOutput;
  final bool isGeneratingMindMap;

  final int userXp;
  final int userStreak;
  final bool isPremium;
  final bool isOffline;
  final String apiKey;

  AppState({
    required this.courses,
    required this.subjects,
    required this.selectedCourseId,
    this.onboardingStep = 1,
    this.onboardingContext = '',
    required this.notesList,
    this.activeNote,
    this.isGeneratingNote = false,
    this.noteGenerationError = '',
    required this.quizList,
    this.activeQuiz,
    required this.activeQuestions,
    this.activeQuestionIndex = 0,
    this.isGeneratingQuiz = false,
    this.quizError = '',
    this.quizTimerSeconds = 0,
    required this.flashcardDecks,
    this.activeDeck,
    required this.activeDeckCards,
    this.activeDeckCardIndex = 0,
    this.isDeckCardFlipped = false,
    this.isGeneratingFlashcards = false,
    required this.studyPlans,
    this.activeStudyPlan,
    required this.activeStudyTasks,
    this.isGeneratingStudyPlan = false,
    required this.vivaSessions,
    this.activeVivaSession,
    required this.pdfChatMessages,
    required this.vivaChatMessages,
    this.isVivaSessionActive = false,
    this.vivaXPPointsEarned = 0,
    this.vivaSpeechFeedback = '',
    this.currentVivaProfessorSpeech = '',
    this.isVoiceListening = false,
    this.recordedVoiceText = '',
    required this.agentMemories,
    this.activeAgentType = 'COMPUTER_SCIENCE',
    required this.agentChatHistory,
    this.isAgentGenerating = false,
    this.assignmentOutput = '',
    this.isGeneratingAssignment = false,
    this.mindMapOutput = '',
    this.isGeneratingMindMap = false,
    required this.userXp,
    required this.userStreak,
    required this.isPremium,
    required this.isOffline,
    required this.apiKey,
  });

  AppState copyWith({
    List<Course>? courses,
    List<Subject>? subjects,
    String? selectedCourseId,
    int? onboardingStep,
    String? onboardingContext,
    List<NotesEntity>? notesList,
    NotesEntity? activeNote,
    bool? isGeneratingNote,
    String? noteGenerationError,
    List<QuizEntity>? quizList,
    QuizEntity? activeQuiz,
    List<QuestionEntity>? activeQuestions,
    int? activeQuestionIndex,
    bool? isGeneratingQuiz,
    String? quizError,
    int? quizTimerSeconds,
    List<FlashcardDeckEntity>? flashcardDecks,
    FlashcardDeckEntity? activeDeck,
    List<FlashcardEntity>? activeDeckCards,
    int? activeDeckCardIndex,
    bool? isDeckCardFlipped,
    bool? isGeneratingFlashcards,
    List<StudyPlan>? studyPlans,
    StudyPlan? activeStudyPlan,
    List<StudyTask>? activeStudyTasks,
    bool? isGeneratingStudyPlan,
    List<VivaSessionEntity>? vivaSessions,
    VivaSessionEntity? activeVivaSession,
    List<ChatMessage>? pdfChatMessages,
    List<ChatMessage>? vivaChatMessages,
    bool? isVivaSessionActive,
    int? vivaXPPointsEarned,
    String? vivaSpeechFeedback,
    String? currentVivaProfessorSpeech,
    bool? isVoiceListening,
    String? recordedVoiceText,
    List<AgentMemoryEntity>? agentMemories,
    String? activeAgentType,
    List<ChatMessage>? agentChatHistory,
    bool? isAgentGenerating,
    String? assignmentOutput,
    bool? isGeneratingAssignment,
    String? mindMapOutput,
    bool? isGeneratingMindMap,
    int? userXp,
    int? userStreak,
    bool? isPremium,
    bool? isOffline,
    String? apiKey,
  }) {
    return AppState(
      courses: courses ?? this.courses,
      subjects: subjects ?? this.subjects,
      selectedCourseId: selectedCourseId ?? this.selectedCourseId,
      onboardingStep: onboardingStep ?? this.onboardingStep,
      onboardingContext: onboardingContext ?? this.onboardingContext,
      notesList: notesList ?? this.notesList,
      activeNote: activeNote, // Nullable override
      isGeneratingNote: isGeneratingNote ?? this.isGeneratingNote,
      noteGenerationError: noteGenerationError ?? this.noteGenerationError,
      quizList: quizList ?? this.quizList,
      activeQuiz: activeQuiz, // Nullable override
      activeQuestions: activeQuestions ?? this.activeQuestions,
      activeQuestionIndex: activeQuestionIndex ?? this.activeQuestionIndex,
      isGeneratingQuiz: isGeneratingQuiz ?? this.isGeneratingQuiz,
      quizError: quizError ?? this.quizError,
      quizTimerSeconds: quizTimerSeconds ?? this.quizTimerSeconds,
      flashcardDecks: flashcardDecks ?? this.flashcardDecks,
      activeDeck: activeDeck, // Nullable override
      activeDeckCards: activeDeckCards ?? this.activeDeckCards,
      activeDeckCardIndex: activeDeckCardIndex ?? this.activeDeckCardIndex,
      isDeckCardFlipped: isDeckCardFlipped ?? this.isDeckCardFlipped,
      isGeneratingFlashcards: isGeneratingFlashcards ?? this.isGeneratingFlashcards,
      studyPlans: studyPlans ?? this.studyPlans,
      activeStudyPlan: activeStudyPlan, // Nullable override
      activeStudyTasks: activeStudyTasks ?? this.activeStudyTasks,
      isGeneratingStudyPlan: isGeneratingStudyPlan ?? this.isGeneratingStudyPlan,
      vivaSessions: vivaSessions ?? this.vivaSessions,
      activeVivaSession: activeVivaSession, // Nullable override
      pdfChatMessages: pdfChatMessages ?? this.pdfChatMessages,
      vivaChatMessages: vivaChatMessages ?? this.vivaChatMessages,
      isVivaSessionActive: isVivaSessionActive ?? this.isVivaSessionActive,
      vivaXPPointsEarned: vivaXPPointsEarned ?? this.vivaXPPointsEarned,
      vivaSpeechFeedback: vivaSpeechFeedback ?? this.vivaSpeechFeedback,
      currentVivaProfessorSpeech: currentVivaProfessorSpeech ?? this.currentVivaProfessorSpeech,
      isVoiceListening: isVoiceListening ?? this.isVoiceListening,
      recordedVoiceText: recordedVoiceText ?? this.recordedVoiceText,
      agentMemories: agentMemories ?? this.agentMemories,
      activeAgentType: activeAgentType ?? this.activeAgentType,
      agentChatHistory: agentChatHistory ?? this.agentChatHistory,
      isAgentGenerating: isAgentGenerating ?? this.isAgentGenerating,
      assignmentOutput: assignmentOutput ?? this.assignmentOutput,
      isGeneratingAssignment: isGeneratingAssignment ?? this.isGeneratingAssignment,
      mindMapOutput: mindMapOutput ?? this.mindMapOutput,
      isGeneratingMindMap: isGeneratingMindMap ?? this.isGeneratingMindMap,
      userXp: userXp ?? this.userXp,
      userStreak: userStreak ?? this.userStreak,
      isPremium: isPremium ?? this.isPremium,
      isOffline: isOffline ?? this.isOffline,
      apiKey: apiKey ?? this.apiKey,
    );
  }
}

// Database and Service Providers
final databaseServiceProvider = Provider<DatabaseService>((ref) {
  throw UnimplementedError('DatabaseService should be initialized in main()');
});

final geminiServiceProvider = Provider<GeminiService>((ref) {
  final db = ref.watch(databaseServiceProvider);
  return GeminiService(
    apiKeyProvider: () => db.getApiKey(),
    offlineModeProvider: () => db.isOfflineMode(),
  );
});

// App Engine State Notifier (The ViewModel equivalent)
class AppViewModel extends StateNotifier<AppState> {
  final DatabaseService _db;
  final GeminiService _gemini;
  Timer? _quizTimer;

  AppViewModel(this._db, this._gemini)
      : super(AppState(
          courses: _db.getCourses(),
          subjects: _db.getSubjects(),
          selectedCourseId: 'course_cs', // Corrected fix from native Kotlin check
          notesList: _db.getNotes(),
          quizList: _db.getQuizzes(),
          activeQuestions: [],
          flashcardDecks: _db.getDecks(),
          activeDeckCards: [],
          studyPlans: _db.getStudyPlans(),
          activeStudyTasks: [],
          vivaSessions: _db.getVivaSessions(),
          pdfChatMessages: _db.getChatMessages('PDF_CHAT'),
          vivaChatMessages: _db.getChatMessages('VIVA_COACH'),
          agentMemories: _db.getAgentMemories(),
          agentChatHistory: _db.getChatMessages('AGENT_HUB'),
          userXp: _db.getXp(),
          userStreak: _db.getStreak(),
          isPremium: _db.isPremium(),
          isOffline: _db.isOfflineMode(),
          apiKey: _db.getApiKey(),
        )) {
    // Check if initial settings exist
    if (state.apiKey.isEmpty) {
      _db.setApiKey('AI_STUDIO_MOCK_DEV_KEY');
      state = state.copyWith(apiKey: 'AI_STUDIO_MOCK_DEV_KEY');
    }
  }

  // --- Onboarding & Profile ---
  void selectCourse(String courseId) {
    state = state.copyWith(selectedCourseId: courseId);
  }

  void setOnboardingStep(int step) {
    state = state.copyWith(onboardingStep: step);
  }

  void setOnboardingContext(String text) {
    state = state.copyWith(onboardingContext: text);
  }

  void addXp(int points) {
    final updatedXp = state.userXp + points;
    _db.setXp(updatedXp);
    state = state.copyWith(userXp: updatedXp);
  }

  // --- Notes Management ---
  Future<void> generateNotes(String topic, String noteType) async {
    state = state.copyWith(isGeneratingNote: true, noteGenerationError: '');
    try {
      final content = await _gemini.generateNotes(topic, noteType);

      if (content == "GEMINI_API_KEY_MISSING") {
        state = state.copyWith(
          isGeneratingNote: false,
          noteGenerationError: "API Key plays a security key role. Visit settings to configure your Gemini Key.",
        );
        return;
      }

      final mockNote = NotesEntity(
        id: 'note_${DateTime.now().millisecondsSinceEpoch}',
        title: '$noteType Note: $topic',
        noteType: noteType,
        generatedContent: content == "OFFLINE_MODE_FALLBACK" 
            ? "### [Offline Draft Status]\nThis draft is preloaded offline on **$topic**. Complete notes require connecting an internet API Gateway." 
            : content,
        generatedAt: DateTime.now().millisecondsSinceEpoch,
        lastViewed: DateTime.now().millisecondsSinceEpoch,
        subject: state.subjects.firstWhere((element) => element.courseId == state.selectedCourseId, orElse: () => state.subjects.first).title,
        unit: 'Unit 1 Foundations',
      );

      await _db.insertNote(mockNote);
      state = state.copyWith(
        isGeneratingNote: false,
        notesList: _db.getNotes(),
        activeNote: mockNote,
      );
    } catch (e) {
      state = state.copyWith(
        isGeneratingNote: false,
        noteGenerationError: "Failed to generate: ${e.toString()}",
      );
    }
  }

  void selectNote(NotesEntity note) {
    state = state.copyWith(activeNote: note);
  }

  Future<void> toggleFavoriteNote(String id) async {
    final updated = state.notesList.map((e) {
      if (e.id == id) {
        final newFav = !e.favorite;
        final res = e.copyWith(favorite: newFav);
        _db.insertNote(res);
        return res;
      }
      return e;
    }).toList();
    state = state.copyWith(notesList: updated);
  }

  Future<void> deleteNote(String id) async {
    await _db.deleteNote(id);
    state = state.copyWith(notesList: _db.getNotes(), activeNote: null);
  }

  // --- Quiz Actions ---
  Future<void> generateQuiz(String topic) async {
    state = state.copyWith(isGeneratingQuiz: true, quizError: '');
    try {
      final responseText = await _gemini.generateQuizJson(topic);

      if (responseText == "GEMINI_API_KEY_MISSING") {
        state = state.copyWith(
          isGeneratingQuiz: false,
          quizError: "Gemini credential configuration required to unlock dynamic quiz generation.",
        );
        return;
      }

      List<QuestionEntity> questions = [];
      if (responseText == "OFFLINE_MODE_FALLBACK") {
        // Pre-create some offline mock questions
        questions = [
          QuestionEntity(
            id: 'q1', quizId: 'quiz_offline',
            question: "Question 1 (Offline Mock): What core layer manages routing?",
            optionA: "Network Layer", optionB: "Application Layer", optionC: "Physical Layer", optionD: "Link Layer",
            correctAnswer: 'A', explanation: "The Network Layer manages routing logic standardly.",
            questionType: "MCQ", sourceCitation: "Classic CS Syllabi"
          ),
          QuestionEntity(
            id: 'q2', quizId: 'quiz_offline',
            question: "Question 2 (Offline Mock): In modern databases, ACID stands for?",
            optionA: "Atomic, Basic, Isolated, Deadlock",
            optionB: "Atomicity, Consistency, Isolation, Durability",
            optionC: "Active, Constant, Internal, Dynamic",
            optionD: "Algorithm, Cluster, Index, Density",
            correctAnswer: 'B', explanation: "Atomicity, Consistency, Isolation, and Durability ensure transaction resilience.",
            questionType: "MCQ", sourceCitation: "Intro to DB"
          )
        ];
      } else {
        final List parsed = jsonDecode(responseText);
        questions = parsed.map((e) => QuestionEntity.fromJson(e)..copyWith(quizId: 'quiz_new')).toList();
      }

      final mockQuiz = QuizEntity(
        id: 'quiz_${DateTime.now().millisecondsSinceEpoch}',
        title: 'Quiz: $topic',
        subject: 'General Study',
        unit: 'Diagnostic Synthesis',
        topic: topic,
        difficulty: 'Medium',
        questionCount: questions.length,
        createdAt: DateTime.now().millisecondsSinceEpoch,
      );

      // Re-map correct quizId to matching questions
      final finalQuestions = questions.map((e) => e.copyWith(quizId: mockQuiz.id)).toList();

      await _db.insertQuiz(mockQuiz);
      await _db.insertQuestions(finalQuestions);

      state = state.copyWith(
        isGeneratingQuiz: false,
        quizList: _db.getQuizzes(),
        activeQuiz: mockQuiz,
        activeQuestions: finalQuestions,
        activeQuestionIndex: 0,
        quizTimerSeconds: 0,
      );
      _startQuizTimer();
    } catch (e) {
      state = state.copyWith(isGeneratingQuiz: false, quizError: "System Error: ${e.toString()}");
    }
  }

  void _startQuizTimer() {
    _quizTimer?.cancel();
    _quizTimer = Timer.periodic(const Duration(seconds: 1), (timer) {
      state = state.copyWith(quizTimerSeconds: state.quizTimerSeconds + 1);
    });
  }

  void submitQuestionAnswer(String answer) {
    if (state.activeQuiz == null) return;
    final currentQuestions = [...state.activeQuestions];
    final idx = state.activeQuestionIndex;
    currentQuestions[idx] = currentQuestions[idx].copyWith(userAns: answer);
    state = state.copyWith(activeQuestions: currentQuestions);
  }

  void nextQuestion() {
    if (state.activeQuestionIndex < state.activeQuestions.length - 1) {
      state = state.copyWith(activeQuestionIndex: state.activeQuestionIndex + 1);
    } else {
      _finalizeQuiz();
    }
  }

  void _finalizeQuiz() {
    _quizTimer?.cancel();
    final quiz = state.activeQuiz;
    if (quiz == null) return;

    int correct = 0;
    for (var q in state.activeQuestions) {
      if (q.userAns == q.correctAnswer) {
        correct++;
      }
    }

    final scorePerc = (correct / state.activeQuestions.length) * 100.0;
    final updatedQuiz = quiz.copyWith(
      score: correct,
      percentage: scorePerc,
      completionStatus: 'COMPLETED',
    );

    _db.insertQuiz(updatedQuiz);
    addXp(correct * 15);

    state = state.copyWith(
      quizList: _db.getQuizzes(),
      activeQuiz: updatedQuiz,
    );
  }

  void exitQuiz() {
    _quizTimer?.cancel();
    state = state.copyWith(activeQuiz: null, activeQuestions: []);
  }

  // --- Spaced Repetition Decks ---
  Future<void> generateFlashcards(String topic) async {
    state = state.copyWith(isGeneratingFlashcards: true);
    try {
      final responseText = await _gemini.generateFlashcardsJson(topic);
      List<FlashcardEntity> cards = [];

      if (responseText == "GEMINI_API_KEY_MISSING") {
        state = state.copyWith(isGeneratingFlashcards: false);
        return;
      }

      final deckId = 'deck_${DateTime.now().millisecondsSinceEpoch}';

      if (responseText == "OFFLINE_MODE_FALLBACK") {
        cards = [
          FlashcardEntity(
            id: 'fc1', deckId: deckId,
            frontText: "Artificial Intelligence",
            backText: "The simulation of human intelligence processes by machines, especially computer systems.",
            difficulty: "Medium", sourceCitation: "AI Intro", nextReviewDate: DateTime.now().millisecondsSinceEpoch
          ),
          FlashcardEntity(
            id: 'fc2', deckId: deckId,
            frontText: "Polymorphism",
            backText: "The provision of a single interface to entities of different types.",
            difficulty: "Medium", sourceCitation: "OO Concept", nextReviewDate: DateTime.now().millisecondsSinceEpoch
          )
        ];
      } else {
        final List parsed = jsonDecode(responseText);
        cards = parsed.map((e) => FlashcardEntity.fromJson(e)..copyWith(deckId: deckId)).toList();
      }

      final mockDeck = FlashcardDeckEntity(
        id: deckId,
        title: 'Spaced Cards: $topic',
        subject: 'General Knowledge',
        unit: 'Unit 1 Retention',
        topic: topic,
        createdAt: DateTime.now().millisecondsSinceEpoch,
        cardCount: cards.length,
      );

      final finalCards = cards.map((e) => e.copyWith(deckId: mockDeck.id)).toList();

      await _db.insertDeck(mockDeck);
      await _db.insertCards(finalCards);

      state = state.copyWith(
        isGeneratingFlashcards: false,
        flashcardDecks: _db.getDecks(),
        activeDeck: mockDeck,
        activeDeckCards: finalCards,
        activeDeckCardIndex: 0,
        isDeckCardFlipped: false,
      );
    } catch (e) {
      state = state.copyWith(isGeneratingFlashcards: false);
    }
  }

  void flipCard() {
    state = state.copyWith(isDeckCardFlipped: !state.isDeckCardFlipped);
  }

  Future<void> rateCardDifficulty(String rating) async {
    final index = state.activeDeckCardIndex;
    if (state.activeDeckCards.isEmpty || index >= state.activeDeckCards.length) return;

    final currentCard = state.activeDeckCards[index];
    final updatedCard = currentCard.copyWith(difficulty: rating);

    await _db.updateCard(updatedCard);

    final updatedDetails = [...state.activeDeckCards];
    updatedDetails[index] = updatedCard;

    if (index < state.activeDeckCards.length - 1) {
      state = state.copyWith(
        activeDeckCards: updatedDetails,
        activeDeckCardIndex: index + 1,
        isDeckCardFlipped: false,
      );
    } else {
      // Finished deck
      addXp(50);
      state = state.copyWith(
        activeDeckCards: updatedDetails,
        activeDeck: null,
      );
    }
  }

  void exitFlashcards() {
    state = state.copyWith(activeDeck: null, activeDeckCards: []);
  }

  // --- Document Simulation & Chat ---
  Future<void> uploadDocumentSimulation(String fileName, String content) async {
    final welcomeMessage = ChatMessage(
        sender: 'AI',
        sessionType: 'PDF_CHAT',
        text: "Document **$fileName** uploaded successfully! Ask any specific academic questions directly matching the context.",
        timestamp: DateTime.now().millisecondsSinceEpoch,
        payload: content
    );
    await _db.insertChatMessage('PDF_CHAT', welcomeMessage);
    state = state.copyWith(pdfChatMessages: _db.getChatMessages('PDF_CHAT'));
  }

  Future<void> sendPdfChatMessage(String messageText) async {
    if (messageText.trim().isEmpty) return;

    final userMsg = ChatMessage(
      sender: 'USER',
      sessionType: 'PDF_CHAT',
      text: messageText,
      timestamp: DateTime.now().millisecondsSinceEpoch,
    );

    await _db.insertChatMessage('PDF_CHAT', userMsg);
    state = state.copyWith(pdfChatMessages: _db.getChatMessages('PDF_CHAT'));

    // Try to locate document payload inside the last AI message
    String docContext = "General Context";
    for (var msg in state.pdfChatMessages.reversed) {
      if (msg.payload != null) {
        docContext = msg.payload!;
        break;
      }
    }

    final aiReply = await _gemini.chatWithContext(state.pdfChatMessages, messageText, docContext);

    final aiMsg = ChatMessage(
      sender: 'AI',
      sessionType: 'PDF_CHAT',
      text: aiReply == "GEMINI_API_KEY_MISSING" 
          ? "Configure API credentials in screen settings to trigger automated query scanning." 
          : aiReply,
      timestamp: DateTime.now().millisecondsSinceEpoch,
    );

    await _db.insertChatMessage('PDF_CHAT', aiMsg);
    state = state.copyWith(pdfChatMessages: _db.getChatMessages('PDF_CHAT'));
  }

  Future<void> clearPdfChat() async {
    await _db.clearChatMessages('PDF_CHAT');
    state = state.copyWith(pdfChatMessages: []);
  }

  // --- Study Plans Planner ---
  Future<void> generateStudyPlan(String examDate, String targetGoal) async {
    state = state.copyWith(isGeneratingStudyPlan: true);
    try {
      final responseText = await _gemini.generateStudyPlanJson(examDate, targetGoal);
      List<StudyTask> tasks = [];
      final planId = 'plan_${DateTime.now().millisecondsSinceEpoch}';

      if (responseText == "GEMINI_API_KEY_MISSING") {
        state = state.copyWith(isGeneratingStudyPlan: false);
        return;
      }

      if (responseText == "OFFLINE_MODE_FALLBACK") {
        tasks = [
          StudyTask(id: 't1', planId: planId, title: "Review Core Definitions", dueDate: "Day 1", urgency: "High"),
          StudyTask(id: 't2', planId: planId, title: "Practice Formula Mock Sheets", dueDate: "Day 2", urgency: "Medium"),
          StudyTask(id: 't3', planId: planId, title: "Attempt Diagnostic Sample Paper", dueDate: "Day 3", urgency: "Low"),
        ];
      } else {
        final List parsed = jsonDecode(responseText);
        tasks = parsed.map((e) => StudyTask.fromJson(e)..copyWith(planId: planId)).toList();
      }

      final plan = StudyPlan(
        id: planId,
        title: 'Study Routine: $targetGoal',
        examDate: examDate,
        progress: 0.0,
        timestamp: DateTime.now().millisecondsSinceEpoch,
      );

      await _db.insertStudyPlan(plan);
      await _db.insertStudyTasks(planId, tasks);

      state = state.copyWith(
        isGeneratingStudyPlan: false,
        studyPlans: _db.getStudyPlans(),
        activeStudyPlan: plan,
        activeStudyTasks: tasks,
      );
    } catch (e) {
      state = state.copyWith(isGeneratingStudyPlan: false);
    }
  }

  Future<void> toggleTask(StudyTask task) async {
    final updatedTask = task.copyWith(isCompleted: !task.isCompleted);
    await _db.updateStudyTask(task.planId, updatedTask);

    final tasks = _db.getStudyTasks(task.planId);
    final completedCount = tasks.where((element) => element.isCompleted).length;
    final progress = tasks.isEmpty ? 0.0 : completedCount / tasks.length;

    // Update study plan progress
    final plans = state.studyPlans.map((p) {
      if (p.id == task.planId) {
        final updatedPlan = p.copyWith(progress: progress);
        _db.insertStudyPlan(updatedPlan);
        return updatedPlan;
      }
      return p;
    }).toList();

    state = state.copyWith(
      studyPlans: plans,
      activeStudyTasks: tasks,
    );
  }

  // --- Agent Hub ---
  void setAgentType(String type) {
    state = state.copyWith(activeAgentType: type);
  }

  Future<void> askAgent(String question) async {
    if (question.trim().isEmpty) return;

    final userMsg = ChatMessage(
        sender: 'USER',
        sessionType: 'AGENT_HUB',
        text: question,
        timestamp: DateTime.now().millisecondsSinceEpoch
    );

    await _db.insertChatMessage('AGENT_HUB', userMsg);
    state = state.copyWith(
      agentChatHistory: _db.getChatMessages('AGENT_HUB'),
      isAgentGenerating: true,
    );

    final response = await _gemini.askAgent(
      agentName: state.activeAgentType == 'COMPUTER_SCIENCE' 
          ? "CS Dean Turing" 
          : state.activeAgentType == 'MEDICAL' 
              ? "Dr. Elizabeth Anatomy" 
              : "Competitive Exam Coach Stern",
      agentRole: state.activeAgentType == 'COMPUTER_SCIENCE' 
          ? "Algorithm optimization expert" 
          : state.activeAgentType == 'MEDICAL' 
              ? "Clinical surgery & human physiological dean" 
              : "Analytical mathematical problem trainer",
      query: question,
      memories: state.agentMemories.where((element) => element.agentType == state.activeAgentType).toList(),
    );

    final aiMsg = ChatMessage(
        sender: 'AI',
        sessionType: 'AGENT_HUB',
        text: response == "GEMINI_API_KEY_MISSING" 
            ? "Provide API key in application parameters." 
            : response,
        timestamp: DateTime.now().millisecondsSinceEpoch
    );

    // Save useful snippets to long term Agent Memory representation if offline mode isn't active
    if (response != "GEMINI_API_KEY_MISSING" && response != "OFFLINE_MODE_FALLBACK") {
      final memory = AgentMemoryEntity(
        id: 'mem_${DateTime.now().millisecondsSinceEpoch}',
        agentType: state.activeAgentType,
        topic: question,
        summary: response.length > 100 ? response.substring(0, 97) + "..." : response,
        timestamp: DateTime.now().millisecondsSinceEpoch,
      );
      await _db.insertAgentMemory(memory);
    }

    await _db.insertChatMessage('AGENT_HUB', aiMsg);
    state = state.copyWith(
      agentChatHistory: _db.getChatMessages('AGENT_HUB'),
      agentMemories: _db.getAgentMemories(),
      isAgentGenerating: false,
    );
  }

  Future<void> clearAgentHub() async {
    await _db.clearChatMessages('AGENT_HUB');
    await _db.clearAgentMemories();
    state = state.copyWith(agentChatHistory: [], agentMemories: []);
  }

  // --- Viva Voce Coach Verbal Engine ---
  Future<void> startVivaSession(String mode, String subject, String topic) async {
    state = state.copyWith(
      vivaChatMessages: [],
      isVivaSessionActive: true,
      currentVivaProfessorSpeech: "Preparing Viva Session parameters Adaptively...",
    );

    final initProfMsg = ChatMessage(
      sender: 'AI',
      sessionType: 'VIVA_COACH',
      text: "Welcome, Student. I am your Viva Voce Examiner for today. Let us perform a diagnosis of your technical depth. Let us begin with our first inquiry:\n\n**Explain your comprehension of: $topic**",
      timestamp: DateTime.now().millisecondsSinceEpoch,
    );

    await _db.insertChatMessage('VIVA_COACH', initProfMsg);
    state = state.copyWith(
      vivaChatMessages: _db.getChatMessages('VIVA_COACH'),
      currentVivaProfessorSpeech: initProfMsg.text,
    );
  }

  Future<void> submitVivaSpeechAnswer(String userAnswer) async {
    if (userAnswer.trim().isEmpty) return;

    final studentMsg = ChatMessage(
      sender: 'USER',
      sessionType: 'VIVA_COACH',
      text: userAnswer,
      timestamp: DateTime.now().millisecondsSinceEpoch,
    );

    await _db.insertChatMessage('VIVA_COACH', studentMsg);
    state = state.copyWith(
      vivaChatMessages: _db.getChatMessages('VIVA_COACH'),
      recordedVoiceText: userAnswer,
    );

    final historyJson = jsonEncode(state.vivaChatMessages.map((e) => e.toJson()).toList());
    final currentQuestion = state.vivaChatMessages.reversed.firstWhere((element) => element.sender == 'AI', orElse: () => ChatMessage(sender: 'AI', sessionType: 'VIVA_COACH', text: "Start", timestamp: 0)).text;

    final response = await _gemini.generateVivaTurnJson(
      mode: 'EXAM',
      subject: 'Specialized Discipline Focus',
      topic: 'Adaptive Assessment',
      historyJson: historyJson,
      currentAnswer: userAnswer,
      currentQuestion: currentQuestion,
    );

    if (response == "GEMINI_API_KEY_MISSING") {
      final failMsg = ChatMessage(
        sender: 'AI',
        sessionType: 'VIVA_COACH',
        text: "Credentials missing. Unable to complete evaluation.",
        timestamp: DateTime.now().millisecondsSinceEpoch,
      );
      await _db.insertChatMessage('VIVA_COACH', failMsg);
      state = state.copyWith(vivaChatMessages: _db.getChatMessages('VIVA_COACH'));
      return;
    }

    try {
      final parsed = jsonDecode(response == "OFFLINE_MODE_FALLBACK" 
          ? '{"professorSpeech": "Your offline answer has been collected. Next question: Can you contrast structural paradigms?", "evaluationScore": 85, "evaluationFeedback": "Structured terminology checked offline. Good focus."}'
          : response);

      final nextSpeechOutput = parsed['professorSpeech'] ?? '';
      final feedback = parsed['evaluationFeedback'] ?? '';

      final profNextMsg = ChatMessage(
        sender: 'AI',
        sessionType: 'VIVA_COACH',
        text: nextSpeechOutput,
        timestamp: DateTime.now().millisecondsSinceEpoch,
        payload: feedback,
      );

      await _db.insertChatMessage('VIVA_COACH', profNextMsg);
      addXp(15);

      state = state.copyWith(
        vivaChatMessages: _db.getChatMessages('VIVA_COACH'),
        vivaSpeechFeedback: feedback,
        currentVivaProfessorSpeech: nextSpeechOutput,
      );
    } catch (e) {
      final errorMsg = ChatMessage(
        sender: 'AI',
        sessionType: 'VIVA_COACH',
        text: "Adaptive analysis completed. Let us address: Can you detail the core operational properties of your solution?",
        timestamp: DateTime.now().millisecondsSinceEpoch,
      );
      await _db.insertChatMessage('VIVA_COACH', errorMsg);
      state = state.copyWith(vivaChatMessages: _db.getChatMessages('VIVA_COACH'));
    }
  }

  void stopVivaSession() {
    state = state.copyWith(isVivaSessionActive: false, activeVivaSession: null);
  }

  // --- Voice Simulator ---
  void startListeningSimulator() {
    state = state.copyWith(isVoiceListening: true, recordedVoiceText: "Listening...");
    // Simulate speech detection
    Future.delayed(const Duration(seconds: 3), () {
      if (state.isVoiceListening) {
        state = state.copyWith(
          isVoiceListening: false,
          recordedVoiceText: "Object-oriented layouts ensure architectural modularity.",
        );
      }
    });
  }

  void stopListeningSimulator() {
    state = state.copyWith(isVoiceListening: false);
  }

  // --- Premium & Key settings ---
  Future<void> updateApiKey(String key) async {
    await _db.setApiKey(key);
    state = state.copyWith(apiKey: key);
  }

  Future<void> switchPremium(bool val) async {
    await _db.setPremium(val);
    state = state.copyWith(isPremium: val);
  }

  Future<void> switchOffline(bool val) async {
    await _db.setOfflineMode(val);
    state = state.copyWith(isOffline: val);
  }

  Future<void> resetAllData() async {
    await _db.purgeDatabase();
    state = AppState(
      courses: _db.getCourses(),
      subjects: _db.getSubjects(),
      selectedCourseId: 'course_cs',
      notesList: _db.getNotes(),
      quizList: _db.getQuizzes(),
      activeQuestions: [],
      flashcardDecks: _db.getDecks(),
      activeDeckCards: [],
      studyPlans: _db.getStudyPlans(),
      activeStudyTasks: [],
      vivaSessions: _db.getVivaSessions(),
      pdfChatMessages: [],
      vivaChatMessages: [],
      agentMemories: [],
      agentChatHistory: [],
      userXp: _db.getXp(),
      userStreak: _db.getStreak(),
      isPremium: _db.isPremium(),
      isOffline: _db.isOfflineMode(),
      apiKey: _db.getApiKey(),
    );
  }

  // --- Assignment Writer & Mindmap ---
  Future<void> generateAssignment(String topic, String format) async {
    state = state.copyWith(isGeneratingAssignment: true);
    final text = await _gemini.generateAssignmentWriteUp(topic, format);
    state = state.copyWith(
      isGeneratingAssignment: false,
      assignmentOutput: text == "OFFLINE_MODE_FALLBACK"
          ? "### Offline Draft Generated\nTopic study on **$topic** under constraints: **$format**."
          : text,
    );
  }

  Future<void> generateMindMap(String topic) async {
    state = state.copyWith(isGeneratingMindMap: true);
    final text = await _gemini.generateMindMapHierarchy(topic);
    state = state.copyWith(
      isGeneratingMindMap: false,
      mindMapOutput: text == "OFFLINE_MODE_FALLBACK"
          ? "# Root Node: $topic\n  - 🌟 Intermediate concepts\n  - 🎯 Experimental practices"
          : text,
    );
  }
}

// Global App ViewModel Provider
final appViewModelProvider = StateNotifierProvider<AppViewModel, AppState>((ref) {
  final db = ref.watch(databaseServiceProvider);
  final gemini = ref.watch(geminiServiceProvider);
  return AppViewModel(db, gemini);
});
