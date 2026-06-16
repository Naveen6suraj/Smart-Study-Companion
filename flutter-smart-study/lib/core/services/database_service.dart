import 'dart:convert';
import 'package:shared_preferences/shared_preferences.dart';
import '../models/study_models.dart';

class DatabaseService {
  final SharedPreferences _prefs;

  DatabaseService(this._prefs) {
    _initDefaults();
  }

  static Future<DatabaseService> init() async {
    final prefs = await SharedPreferences.getInstance();
    return DatabaseService(prefs);
  }

  void _initDefaults() {
    // Populate default courses and subjects if empty (mirroring AppRepository.kt)
    if (_prefs.getString('courses') == null) {
      final defaultCourses = [
        Course(
          id: 'course_cs',
          title: 'Computer Science & Engineering',
          description: 'Comprehensive engineering syllabi including AI, OS, and computer networks.',
          timestamp: DateTime.now().millisecondsSinceEpoch,
        ),
        Course(
          id: 'course_med',
          title: 'Medical & Anatomical Sciences',
          description: 'Deep physiology, organic histology, histology reviews, and neuroanatomy.',
          timestamp: DateTime.now().millisecondsSinceEpoch,
        ),
        Course(
          id: 'course_comp',
          title: 'Competitive Exam Aspirants',
          description: 'Quant reasoning, critical analytical verbal comprehension, and logic.',
          timestamp: DateTime.now().millisecondsSinceEpoch,
        ),
      ];
      saveCourses(defaultCourses);
    }

    if (_prefs.getString('subjects') == null) {
      final defaultSubjects = [
        Subject(id: 'sub_networks', courseId: 'course_cs', title: 'Computer Networks', code: 'CS-402', lastStudied: DateTime.now().millisecondsSinceEpoch),
        Subject(id: 'sub_os', courseId: 'course_cs', title: 'Operating Systems', code: 'CS-302', lastStudied: DateTime.now().millisecondsSinceEpoch),
        Subject(id: 'sub_anatomy', courseId: 'course_med', title: 'Human Histology & Physiology', code: 'MED-101', lastStudied: DateTime.now().millisecondsSinceEpoch),
        Subject(id: 'sub_neuro', courseId: 'course_med', title: 'General Neuroanatomy', code: 'MED-204', lastStudied: DateTime.now().millisecondsSinceEpoch),
        Subject(id: 'sub_quant', courseId: 'course_comp', title: 'Quantitative Aptitude', code: 'Q-445', lastStudied: DateTime.now().millisecondsSinceEpoch),
        Subject(id: 'sub_logical', courseId: 'course_comp', title: 'Logical Reasoning & Verbal Clues', code: 'L-211', lastStudied: DateTime.now().millisecondsSinceEpoch),
      ];
      saveSubjects(defaultSubjects);
    }
  }

  // --- Courses ---
  List<Course> getCourses() {
    final raw = _prefs.getString('courses');
    if (raw == null) return [];
    final List decoded = jsonDecode(raw);
    return decoded.map((e) => Course.fromJson(e)).toList();
  }

  Future<void> saveCourses(List<Course> list) async {
    final raw = jsonEncode(list.map((e) => e.toJson()).toList());
    await _prefs.setString('courses', raw);
  }

  // --- Subjects ---
  List<Subject> getSubjects() {
    final raw = _prefs.getString('subjects');
    if (raw == null) return [];
    final List decoded = jsonDecode(raw);
    return decoded.map((e) => Subject.fromJson(e)).toList();
  }

  Future<void> saveSubjects(List<Subject> list) async {
    final raw = jsonEncode(list.map((e) => e.toJson()).toList());
    await _prefs.setString('subjects', raw);
  }

  // --- NotesEntity ---
  List<NotesEntity> getNotes() {
    final raw = _prefs.getString('notes_entities');
    if (raw == null) return [];
    final List decoded = jsonDecode(raw);
    return decoded.map((e) => NotesEntity.fromJson(e)).toList();
  }

  Future<void> saveNotes(List<NotesEntity> list) async {
    final raw = jsonEncode(list.map((e) => e.toJson()).toList());
    await _prefs.setString('notes_entities', raw);
  }

  Future<void> insertNote(NotesEntity note) async {
    final current = getNotes();
    current.removeWhere((element) => element.id == note.id);
    current.add(note);
    await saveNotes(current);
  }

  Future<void> deleteNote(String id) async {
    final current = getNotes();
    current.removeWhere((element) => element.id == id);
    await saveNotes(current);
  }

  // --- QuizEntity & QuestionEntity ---
  List<QuizEntity> getQuizzes() {
    final raw = _prefs.getString('quiz_entities');
    if (raw == null) return [];
    final List decoded = jsonDecode(raw);
    return decoded.map((e) => QuizEntity.fromJson(e)).toList();
  }

  Future<void> saveQuizzes(List<QuizEntity> list) async {
    final raw = jsonEncode(list.map((e) => e.toJson()).toList());
    await _prefs.setString('quiz_entities', raw);
  }

  Future<void> insertQuiz(QuizEntity quiz) async {
    final current = getQuizzes();
    current.removeWhere((element) => element.id == quiz.id);
    current.add(quiz);
    await saveQuizzes(current);
  }

  Future<void> deleteQuiz(String id) async {
    final current = getQuizzes();
    current.removeWhere((element) => element.id == id);
    await saveQuizzes(current);
  }

  List<QuestionEntity> getQuestions() {
    final raw = _prefs.getString('question_entities');
    if (raw == null) return [];
    final List decoded = jsonDecode(raw);
    return decoded.map((e) => QuestionEntity.fromJson(e)).toList();
  }

  Future<void> saveQuestions(List<QuestionEntity> list) async {
    final raw = jsonEncode(list.map((e) => e.toJson()).toList());
    await _prefs.setString('question_entities', raw);
  }

  Future<void> insertQuestions(List<QuestionEntity> list) async {
    final current = getQuestions();
    final ids = list.map((e) => e.id).toSet();
    current.removeWhere((element) => ids.contains(element.id));
    current.addAll(list);
    await saveQuestions(current);
  }

  // --- FlashcardDecks & Cards ---
  List<FlashcardDeckEntity> getDecks() {
    final raw = _prefs.getString('flashcard_decks');
    if (raw == null) return [];
    final List decoded = jsonDecode(raw);
    return decoded.map((e) => FlashcardDeckEntity.fromJson(e)).toList();
  }

  Future<void> saveDecks(List<FlashcardDeckEntity> list) async {
    final raw = jsonEncode(list.map((e) => e.toJson()).toList());
    await _prefs.setString('flashcard_decks', raw);
  }

  Future<void> insertDeck(FlashcardDeckEntity deck) async {
    final current = getDecks();
    current.removeWhere((element) => element.id == deck.id);
    current.add(deck);
    await saveDecks(current);
  }

  Future<void> deleteDeck(String id) async {
    final current = getDecks();
    current.removeWhere((element) => element.id == id);
    await saveDecks(current);
  }

  List<FlashcardEntity> getCards() {
    final raw = _prefs.getString('flashcard_entities');
    if (raw == null) return [];
    final List decoded = jsonDecode(raw);
    return decoded.map((e) => FlashcardEntity.fromJson(e)).toList();
  }

  Future<void> saveCards(List<FlashcardEntity> list) async {
    final raw = jsonEncode(list.map((e) => e.toJson()).toList());
    await _prefs.setString('flashcard_entities', raw);
  }

  Future<void> insertCards(List<FlashcardEntity> cards) async {
    final current = getCards();
    final ids = cards.map((e) => e.id).toSet();
    current.removeWhere((element) => ids.contains(element.id));
    current.addAll(cards);
    await saveCards(current);
  }

  Future<void> updateCard(FlashcardEntity card) async {
    final current = getCards();
    final index = current.indexWhere((element) => element.id == card.id);
    if (index >= 0) {
      current[index] = card;
    } else {
      current.add(card);
    }
    await saveCards(current);
  }

  // --- ChatMessages ---
  List<ChatMessage> getChatMessages(String sessionType) {
    final raw = _prefs.getString('chat_messages_$sessionType');
    if (raw == null) return [];
    final List decoded = jsonDecode(raw);
    return decoded.map((e) => ChatMessage.fromJson(e)).toList();
  }

  Future<void> saveChatMessages(String sessionType, List<ChatMessage> list) async {
    final raw = jsonEncode(list.map((e) => e.toJson()).toList());
    await _prefs.setString('chat_messages_$sessionType', raw);
  }

  Future<void> insertChatMessage(String sessionType, ChatMessage message) async {
    final current = getChatMessages(sessionType);
    current.add(message);
    await saveChatMessages(sessionType, current);
  }

  Future<void> clearChatMessages(String sessionType) async {
    await _prefs.remove('chat_messages_$sessionType');
  }

  // --- VivaVoce Sessions ---
  List<VivaSessionEntity> getVivaSessions() {
    final raw = _prefs.getString('viva_sessions');
    if (raw == null) return [];
    final List decoded = jsonDecode(raw);
    return decoded.map((e) => VivaSessionEntity.fromJson(e)).toList();
  }

  Future<void> saveVivaSessions(List<VivaSessionEntity> list) async {
    final raw = jsonEncode(list.map((e) => e.toJson()).toList());
    await _prefs.setString('viva_sessions', raw);
  }

  Future<void> insertVivaSession(VivaSessionEntity session) async {
    final current = getVivaSessions();
    current.removeWhere((element) => element.id == session.id);
    current.add(session);
    await saveVivaSessions(current);
  }

  // --- Study Plans & Tasks ---
  List<StudyPlan> getStudyPlans() {
    final raw = _prefs.getString('study_plans');
    if (raw == null) return [];
    final List decoded = jsonDecode(raw);
    return decoded.map((e) => StudyPlan.fromJson(e)).toList();
  }

  Future<void> saveStudyPlans(List<StudyPlan> list) async {
    final raw = jsonEncode(list.map((e) => e.toJson()).toList());
    await _prefs.setString('study_plans', raw);
  }

  Future<void> insertStudyPlan(StudyPlan plan) async {
    final current = getStudyPlans();
    current.removeWhere((element) => element.id == plan.id);
    current.add(plan);
    await saveStudyPlans(current);
  }

  List<StudyTask> getStudyTasks(String planId) {
    final raw = _prefs.getString('study_tasks_$planId');
    if (raw == null) return [];
    final List decoded = jsonDecode(raw);
    return decoded.map((e) => StudyTask.fromJson(e)).toList();
  }

  Future<void> saveStudyTasks(String planId, List<StudyTask> list) async {
    final raw = jsonEncode(list.map((e) => e.toJson()).toList());
    await _prefs.setString('study_tasks_$planId', raw);
  }

  Future<void> insertStudyTasks(String planId, List<StudyTask> list) async {
    final current = getStudyTasks(planId);
    final ids = list.map((e) => e.id).toSet();
    current.removeWhere((element) => ids.contains(element.id));
    current.addAll(list);
    await saveStudyTasks(planId, current);
  }

  Future<void> updateStudyTask(String planId, StudyTask task) async {
    final current = getStudyTasks(planId);
    final idx = current.indexWhere((element) => element.id == task.id);
    if (idx >= 0) {
      current[idx] = task;
    } else {
      current.add(task);
    }
    await saveStudyTasks(planId, current);
  }

  // --- Agent Memories ---
  List<AgentMemoryEntity> getAgentMemories() {
    final raw = _prefs.getString('agent_memories');
    if (raw == null) return [];
    final List decoded = jsonDecode(raw);
    return decoded.map((e) => AgentMemoryEntity.fromJson(e)).toList();
  }

  Future<void> saveAgentMemories(List<AgentMemoryEntity> list) async {
    final raw = jsonEncode(list.map((e) => e.toJson()).toList());
    await _prefs.setString('agent_memories', raw);
  }

  Future<void> insertAgentMemory(AgentMemoryEntity memory) async {
    final current = getAgentMemories();
    current.add(memory);
    await saveAgentMemories(current);
  }

  Future<void> clearAgentMemories() async {
    await _prefs.remove('agent_memories');
  }

  // --- Config and API keys ---
  String getApiKey() {
    return _prefs.getString('gemini_api_key') ?? '';
  }

  Future<void> setApiKey(String key) async {
    await _prefs.setString('gemini_api_key', key);
  }

  bool isPremium() {
    return _prefs.getBool('is_premium_active') ?? false;
  }

  Future<void> setPremium(bool val) async {
    await _prefs.setBool('is_premium_active', val);
  }

  bool isOfflineMode() {
    return _prefs.getBool('is_offline_mode') ?? false;
  }

  Future<void> setOfflineMode(bool val) async {
    await _prefs.setBool('is_offline_mode', val);
  }

  int getXp() {
    return _prefs.getInt('user_xp') ?? 120;
  }

  Future<void> setXp(int xp) async {
    await _prefs.setInt('user_xp', xp);
  }

  int getStreak() {
    return _prefs.getInt('user_streak') ?? 3;
  }

  Future<void> setStreak(int streak) async {
    await _prefs.setInt('user_streak', streak);
  }

  Future<void> purgeDatabase() async {
    await _prefs.remove('notes_entities');
    await _prefs.remove('quiz_entities');
    await _prefs.remove('question_entities');
    await _prefs.remove('flashcard_decks');
    await _prefs.remove('flashcard_entities');
    await _prefs.remove('agent_memories');
    await _prefs.remove('viva_sessions');
    await _prefs.remove('study_plans');
    _initDefaults();
  }
}
