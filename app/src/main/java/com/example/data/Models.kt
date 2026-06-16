package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "courses")
data class Course(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey val id: String,
    val courseId: String,
    val title: String,
    val code: String,
    val lastStudied: Long = System.currentTimeMillis()
)

@Entity(tableName = "notes")
data class StudyNote(
    @PrimaryKey val id: String,
    val title: String,
    val topic: String,
    val content: String,
    val summary: String,
    val category: String, // Short, Detailed, Exam, Revision
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "flashcard_sets")
data class FlashcardSet(
    @PrimaryKey val id: String,
    val title: String,
    val topic: String,
    val cardCount: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "flashcards")
data class Flashcard(
    @PrimaryKey val id: String,
    val setId: String,
    val front: String,
    val back: String,
    var difficulty: String = "Medium", // Easy, Medium, Hard
    var nextRevision: Long = System.currentTimeMillis(),
    var revisionCount: Int = 0
)

@Entity(tableName = "quizzes")
data class Quiz(
    @PrimaryKey val id: String,
    val title: String,
    val topic: String,
    var score: Int = 0,
    var totalQuestions: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_questions")
data class QuizQuestion(
    @PrimaryKey val id: String,
    val quizId: String,
    val text: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctAnswer: String, // A, B, C, D
    val explanation: String,
    var selectedOption: String? = null
)

@Entity(tableName = "study_plans")
data class StudyPlan(
    @PrimaryKey val id: String,
    val title: String,
    val examDate: String,
    val progress: Float = 0.0f,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_tasks")
data class StudyTask(
    @PrimaryKey val id: String,
    val planId: String,
    val title: String,
    val dueDate: String,
    var isCompleted: Boolean = false,
    val urgency: String = "Medium" // High, Medium, Low
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sessionType: String, // PDF_CHAT, VIVA_COACH, DOUBT_SOLVER
    val sender: String, // USER, AI
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val payload: String? = null // For structured attachments, feedback etc.
)

@Entity(tableName = "document_sources")
data class DocumentSource(
    @PrimaryKey val id: String,
    val title: String,
    val sourceUri: String?,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "document_chunks")
data class DocumentChunk(
    @PrimaryKey val id: String,
    val documentId: String,
    val chunkIndex: Int,
    val text: String,
    val pageNumber: Int,
    val citationInfo: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "notes_entities")
data class NotesEntity(
    @PrimaryKey val id: String,
    val title: String,
    val documentId: String?,
    val noteType: String, // SHORT_NOTES, DETAILED_NOTES, EXAM_NOTES, REVISION_NOTES, CHEAT_SHEET, TOPIC_SUMMARIZATION
    val generatedContent: String,
    val generatedAt: Long = System.currentTimeMillis(),
    val lastViewed: Long = System.currentTimeMillis(),
    val subject: String,
    val unit: String,
    val favorite: Boolean = false,
    val viewCount: Int = 0
)

@Entity(tableName = "quiz_entities")
data class QuizEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subject: String,
    val unit: String,
    val topic: String,
    val difficulty: String, // Easy, Medium, Hard, Expert
    val questionCount: Int,
    val createdAt: Long = System.currentTimeMillis(),
    val sourceDocumentId: String?,
    val score: Int = 0,
    val percentage: Float = 0f,
    val completionStatus: String = "NOT_STARTED" // NOT_STARTED, IN_PROGRESS, COMPLETED
)

@Entity(tableName = "question_entities")
data class QuestionEntity(
    @PrimaryKey val id: String,
    val quizId: String,
    val question: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctAnswer: String, // A, B, C, D (or Correct text/answer for others)
    val explanation: String,
    val difficulty: String,
    val sourceCitation: String,
    val questionType: String, // MCQ, TRUE_FALSE, FILL_BLANKS, SHORT_ANSWER, LONG_ANSWER, VIVA, MATCH_FOLLOWING
    var userAns: String? = null // To track screen state / response
)

@Entity(tableName = "quiz_attempt_entities")
data class QuizAttemptEntity(
    @PrimaryKey val id: String,
    val quizId: String,
    val attemptedAt: Long = System.currentTimeMillis(),
    val score: Int,
    val totalQuestions: Int,
    val duration: Long, // Duration in seconds
    val accuracy: Float
)

@Entity(tableName = "flashcard_deck_entities")
data class FlashcardDeckEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subject: String,
    val unit: String,
    val topic: String,
    val sourceDocumentId: String?,
    val createdAt: Long = System.currentTimeMillis(),
    val cardCount: Int = 0,
    val masteryLevel: Float = 0f
)

@Entity(tableName = "flashcard_entities")
data class FlashcardEntity(
    @PrimaryKey val id: String,
    val deckId: String,
    val frontText: String,
    val backText: String,
    val difficulty: String, // "Easy", "Medium", "Hard", "Expert" or calculated
    val sourceCitation: String,
    val createdAt: Long = System.currentTimeMillis(),
    val reviewCount: Int = 0,
    val successCount: Int = 0,
    // Spaced repetition tracking: SM-2 fields
    val easeFactor: Float = 2.5f,
    val repetitionCount: Int = 0,
    val reviewInterval: Int = 0, // Days
    val nextReviewDate: Long = System.currentTimeMillis(),
    val isBookmarked: Boolean = false,
    val isFavorite: Boolean = false,
    val cardType: String = "Concept Cards" // "Definition Cards", "Formula Cards", "Concept Cards", "Algorithm Cards", "Theorem Cards", "Interview Cards", "Viva Cards"
)

@Entity(tableName = "review_session_entities")
data class ReviewSessionEntity(
    @PrimaryKey val id: String,
    val deckId: String,
    val reviewedAt: Long = System.currentTimeMillis(),
    val duration: Long, // seconds
    val cardsReviewed: Int,
    val retentionScore: Float // percentage
)

@Entity(tableName = "viva_session_entities")
data class VivaSessionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subject: String,
    val topic: String,
    val startedAt: Long,
    val endedAt: Long,
    val duration: Long,
    val overallScore: Int,
    val confidenceScore: Int,
    val communicationScore: Int,
    val technicalScore: Int,
    val vivaMode: String
)

@Entity(tableName = "viva_question_entities")
data class VivaQuestionEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val question: String,
    val answer: String,
    val score: Int,
    val feedback: String,
    val citation: String
)

@Entity(tableName = "agent_memory_entities")
data class AgentMemoryEntity(
    @PrimaryKey val id: String,
    val agentType: String,
    val topic: String,
    val summary: String,
    val timestamp: Long
)




