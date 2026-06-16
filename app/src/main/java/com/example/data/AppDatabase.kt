package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Courses
    @Query("SELECT * FROM courses ORDER BY timestamp DESC")
    fun getAllCourses(): Flow<List<Course>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: Course)

    // Subjects
    @Query("SELECT * FROM subjects WHERE courseId = :courseId ORDER BY lastStudied DESC")
    fun getSubjectsForCourse(courseId: String): Flow<List<Subject>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subject: Subject)

    // Notes
    @Query("SELECT * FROM notes WHERE category = :category ORDER BY timestamp DESC")
    fun getNotesByCategory(category: String): Flow<List<StudyNote>>

    @Query("SELECT * FROM notes ORDER BY timestamp DESC")
    fun getAllNotes(): Flow<List<StudyNote>>

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    suspend fun getNoteById(id: String): StudyNote?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: StudyNote)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNoteById(id: String)

    // Flashcards
    @Query("SELECT * FROM flashcard_sets ORDER BY timestamp DESC")
    fun getAllFlashcardSets(): Flow<List<FlashcardSet>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlashcardSet(set: FlashcardSet)

    @Query("SELECT * FROM flashcards WHERE setId = :setId")
    fun getCardsForSet(setId: String): Flow<List<Flashcard>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlashcard(card: Flashcard)

    // Quizzes
    @Query("SELECT * FROM quizzes ORDER BY timestamp DESC")
    fun getAllQuizzes(): Flow<List<Quiz>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuiz(quiz: Quiz)

    @Query("SELECT * FROM quiz_questions WHERE quizId = :quizId")
    fun getQuestionsForQuiz(quizId: String): Flow<List<QuizQuestion>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizQuestion(question: QuizQuestion)

    // Study Plans
    @Query("SELECT * FROM study_plans ORDER BY timestamp DESC")
    fun getAllStudyPlans(): Flow<List<StudyPlan>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyPlan(plan: StudyPlan)

    @Query("SELECT * FROM study_tasks WHERE planId = :planId ORDER BY dueDate ASC")
    fun getTasksForPlan(planId: String): Flow<List<StudyTask>>

    @Query("SELECT * FROM study_tasks ORDER BY dueDate ASC")
    fun getAllStudyTasks(): Flow<List<StudyTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyTask(task: StudyTask)

    // Chat Messages
    @Query("SELECT * FROM chat_messages WHERE sessionType = :sessionType ORDER BY timestamp ASC")
    fun getMessagesForSession(sessionType: String): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessage)

    @Query("DELETE FROM chat_messages WHERE sessionType = :sessionType")
    suspend fun clearChatSession(sessionType: String)

    // Document Sources & Chunks
    @Query("SELECT * FROM document_sources ORDER BY timestamp DESC")
    fun getAllDocumentSources(): Flow<List<DocumentSource>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocumentSource(source: DocumentSource)

    @Query("DELETE FROM document_sources WHERE id = :id")
    suspend fun deleteDocumentSource(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocumentChunk(chunk: DocumentChunk)

    @Query("SELECT * FROM document_chunks WHERE documentId = :documentId ORDER BY chunkIndex ASC")
    suspend fun getChunksForDocument(documentId: String): List<DocumentChunk>

    @Query("SELECT * FROM document_chunks ORDER BY timestamp DESC")
    suspend fun getAllChunks(): List<DocumentChunk>

    @Query("DELETE FROM document_chunks WHERE documentId = :documentId")
    suspend fun deleteChunksByDocumentId(documentId: String)

    // NotesEntity Operations
    @Query("SELECT * FROM notes_entities ORDER BY generatedAt DESC")
    fun getAllNotesEntities(): Flow<List<NotesEntity>>

    @Query("SELECT * FROM notes_entities WHERE documentId = :documentId ORDER BY generatedAt DESC")
    fun getNotesEntitiesByDocument(documentId: String): Flow<List<NotesEntity>>

    @Query("SELECT * FROM notes_entities WHERE id = :id LIMIT 1")
    suspend fun getNotesEntityById(id: String): NotesEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotesEntity(notes: NotesEntity)

    @Query("DELETE FROM notes_entities WHERE id = :id")
    suspend fun deleteNotesEntityById(id: String)

    @Query("UPDATE notes_entities SET viewCount = viewCount + 1, lastViewed = :timestamp WHERE id = :id")
    suspend fun incrementNotesEntityViews(id: String, timestamp: Long)

    @Query("UPDATE notes_entities SET favorite = :favorite WHERE id = :id")
    suspend fun setNotesEntityFavorite(id: String, favorite: Boolean)

    // QuizEngine Operations
    @Query("SELECT * FROM quiz_entities ORDER BY createdAt DESC")
    fun getAllQuizEntities(): Flow<List<QuizEntity>>

    @Query("SELECT * FROM quiz_entities WHERE id = :id LIMIT 1")
    suspend fun getQuizEntityById(id: String): QuizEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizEntity(quiz: QuizEntity)

    @Query("UPDATE quiz_entities SET score = :score, percentage = :percentage, completionStatus = :status WHERE id = :id")
    suspend fun updateQuizResults(id: String, score: Int, percentage: Float, status: String)

    @Query("DELETE FROM quiz_entities WHERE id = :id")
    suspend fun deleteQuizEntityById(id: String)

    @Query("SELECT * FROM question_entities WHERE quizId = :quizId ORDER BY id ASC")
    fun getQuestionsForQuizEntity(quizId: String): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM question_entities WHERE quizId = :quizId ORDER BY id ASC")
    suspend fun getQuestionsForQuizEntityList(quizId: String): List<QuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestionEntities(questions: List<QuestionEntity>)

    @Query("UPDATE question_entities SET userAns = :userAns WHERE id = :id")
    suspend fun updateQuestionAnswer(id: String, userAns: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempt(attempt: QuizAttemptEntity)

    @Query("SELECT * FROM quiz_attempt_entities ORDER BY attemptedAt DESC")
    fun getAllQuizAttempts(): Flow<List<QuizAttemptEntity>>

    // --- Phase 5 Flashcard Operations ---
    @Query("SELECT * FROM flashcard_deck_entities ORDER BY createdAt DESC")
    fun getAllFlashcardDecks(): Flow<List<FlashcardDeckEntity>>

    @Query("SELECT * FROM flashcard_deck_entities WHERE id = :id LIMIT 1")
    suspend fun getFlashcardDeckById(id: String): FlashcardDeckEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlashcardDeck(deck: FlashcardDeckEntity)

    @Query("UPDATE flashcard_deck_entities SET masteryLevel = :masteryLevel, cardCount = :cardCount WHERE id = :id")
    suspend fun updateFlashcardDeckMastery(id: String, masteryLevel: Float, cardCount: Int)

    @Query("DELETE FROM flashcard_deck_entities WHERE id = :id")
    suspend fun deleteFlashcardDeckById(id: String)

    @Query("SELECT * FROM flashcard_entities WHERE deckId = :deckId ORDER BY id ASC")
    fun getFlashcardsForDeck(deckId: String): Flow<List<FlashcardEntity>>

    @Query("SELECT * FROM flashcard_entities WHERE deckId = :deckId ORDER BY id ASC")
    suspend fun getFlashcardsForDeckList(deckId: String): List<FlashcardEntity>

    @Query("SELECT * FROM flashcard_entities WHERE id = :id LIMIT 1")
    suspend fun getFlashcardById(id: String): FlashcardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlashcardEntities(cards: List<FlashcardEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlashcardEntitySingle(card: FlashcardEntity)

    @Query("DELETE FROM flashcard_entities WHERE id = :id")
    suspend fun deleteFlashcardEntityById(id: String)

    @Query("UPDATE flashcard_entities SET easeFactor = :easeFactor, repetitionCount = :repetitionCount, reviewInterval = :reviewInterval, nextReviewDate = :nextReviewDate, successCount = :successCount, reviewCount = :reviewCount, difficulty = :difficulty WHERE id = :id")
    suspend fun updateFlashcardReviewSM2(id: String, easeFactor: Float, repetitionCount: Int, reviewInterval: Int, nextReviewDate: Long, successCount: Int, reviewCount: Int, difficulty: String)

    @Query("UPDATE flashcard_entities SET isBookmarked = :isBookmarked WHERE id = :id")
    suspend fun toggleFlashcardBookmark(id: String, isBookmarked: Boolean)

    @Query("UPDATE flashcard_entities SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun toggleFlashcardFavorite(id: String, isFavorite: Boolean)

    @Query("SELECT * FROM flashcard_entities")
    fun getAllFlashcardEntitiesFlow(): Flow<List<FlashcardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReviewSession(session: ReviewSessionEntity)

    @Query("SELECT * FROM review_session_entities ORDER BY reviewedAt DESC")
    fun getAllReviewSessions(): Flow<List<ReviewSessionEntity>>

    // Viva Operations
    @Query("SELECT * FROM viva_session_entities ORDER BY startedAt DESC")
    fun getAllVivaSessions(): Flow<List<VivaSessionEntity>>

    @Query("SELECT * FROM viva_session_entities WHERE id = :id LIMIT 1")
    suspend fun getVivaSessionById(id: String): VivaSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVivaSession(session: VivaSessionEntity)

    @Query("SELECT * FROM viva_question_entities WHERE sessionId = :sessionId ORDER BY id ASC")
    fun getQuestionsForVivaSession(sessionId: String): Flow<List<VivaQuestionEntity>>

    @Query("SELECT * FROM viva_question_entities WHERE sessionId = :sessionId ORDER BY id ASC")
    suspend fun getQuestionsForVivaSessionList(sessionId: String): List<VivaQuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVivaQuestion(question: VivaQuestionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVivaQuestions(questions: List<VivaQuestionEntity>)

    // Multi-Agent Memory Operations
    @Query("SELECT * FROM agent_memory_entities ORDER BY timestamp DESC")
    fun getAllAgentMemories(): Flow<List<AgentMemoryEntity>>

    @Query("SELECT * FROM agent_memory_entities WHERE agentType = :agentType ORDER BY timestamp DESC")
    fun getAgentMemoriesByType(agentType: String): Flow<List<AgentMemoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAgentMemory(memory: AgentMemoryEntity)

    @Query("DELETE FROM agent_memory_entities")
    suspend fun clearAgentMemories()
}

@Database(
    entities = [
        Course::class,
        Subject::class,
        StudyNote::class,
        FlashcardSet::class,
        Flashcard::class,
        Quiz::class,
        QuizQuestion::class,
        StudyPlan::class,
        StudyTask::class,
        ChatMessage::class,
        DocumentSource::class,
        DocumentChunk::class,
        NotesEntity::class,
        QuizEntity::class,
        QuestionEntity::class,
        QuizAttemptEntity::class,
        FlashcardDeckEntity::class,
        FlashcardEntity::class,
        ReviewSessionEntity::class,
        VivaSessionEntity::class,
        VivaQuestionEntity::class,
        AgentMemoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "smart_study_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
