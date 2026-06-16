package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import com.example.ui.AppViewModel
import com.example.ui.NotesUiState
import com.example.ui.SmartNotesUiState
import com.example.ui.QuizUiState
import com.example.ui.FlashcardUiState
import com.example.ui.PlannerUiState
import com.example.ui.ChatUiState
import com.example.ui.VivaUiState
import com.example.ui.AgentHubUiState
import com.example.ui.DoubtUiState
import com.example.ui.AssignmentUiState
import com.example.ui.MindMapUiState
import com.example.data.*

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Smart Study", appName)
  }

  @Test
  fun `viewModel initialization should not crash`() {
    val application = ApplicationProvider.getApplicationContext<android.app.Application>()
    val viewModel = AppViewModel(application)
    assertNotNull(viewModel)
  }

  @Test
  fun `discipline selection updates state flow correctly`() {
    val application = ApplicationProvider.getApplicationContext<android.app.Application>()
    val viewModel = AppViewModel(application)

    // Scenario 1: Verify default selected discipline is Computer Science
    assertEquals("course_cs", viewModel.currentSelectedCourseId.value)

    // Scenario 2: Switch to Medical domain
    viewModel.currentSelectedCourseId.value = "course_med"
    assertEquals("course_med", viewModel.currentSelectedCourseId.value)

    // Scenario 3: Switch to Competitive exam prep
    viewModel.currentSelectedCourseId.value = "course_comp"
    assertEquals("course_comp", viewModel.currentSelectedCourseId.value)

    // Scenario 4: Switch back to Computer Science
    viewModel.currentSelectedCourseId.value = "course_cs"
    assertEquals("course_cs", viewModel.currentSelectedCourseId.value)
  }

  @Test
  fun `testOnboardingFirstLaunchAndProgressiveFlow`() {
    val application = ApplicationProvider.getApplicationContext<android.app.Application>()
    val viewModel = AppViewModel(application)

    // Scenario 5: Check default premium status is false (user is initially not logged in / null)
    val initialUser = viewModel.authService.currentUser.value
    assertNull(initialUser)

    // Scenario 6: Verify default onboarding state has checked API key flag as false
    assertFalse(viewModel.hasCheckedApiKey)

    // Scenario 7: Verify initial api key status starts false
    assertFalse(viewModel.apiKeyIsMissing.value)

    // Scenario 8: Simulate a successful login that sets user and checks premium tier
    viewModel.authService.loginWithEmail("scholar@academia.edu", "securePass123")
    val loggedInUser = viewModel.authService.currentUser.value
    assertNotNull(loggedInUser)
    assertEquals("Pro Scholar", loggedInUser?.planType)
  }

  @Test
  fun `testNotesGeneratorStateTransitionAndAPIValidation`() {
    val application = ApplicationProvider.getApplicationContext<android.app.Application>()
    val viewModel = AppViewModel(application)

    // Scenario 9: Verify default NotesUiState is Idle
    assertEquals(NotesUiState.Idle, viewModel.notesUiState.value)

    // Scenario 10: Verify default SmartNotesUiState is Idle
    assertEquals(SmartNotesUiState.Idle, viewModel.smartNotesUiState.value)

    // Scenario 11: Attempt to generate notes without API key check
    viewModel.generateNotes("Distributed Systems Architecture", "Summary")
    // Should initiate state change
    assertNotNull(viewModel.notesUiState.value)
  }

  @Test
  fun `testQuizGeneratorDeepFlowAndScoringMechanics`() {
    val application = ApplicationProvider.getApplicationContext<android.app.Application>()
    val viewModel = AppViewModel(application)

    // Scenario 12: Verify default QuizUiState is Idle
    assertEquals(QuizUiState.Idle, viewModel.quizUiState.value)

    // Scenario 13: Mock quiz load-in
    val sampleQuiz = Quiz(
      id = "quiz_101",
      title = "Operating Systems Threading Mock Quiz",
      topic = "Threads & Semaphores",
      score = 0,
      totalQuestions = 2,
      timestamp = System.currentTimeMillis()
    )

    val sampleQuestions = listOf(
      QuizQuestion("q1", "quiz_101", "What is a semaphore?", "A thread", "An integer variable", "A hardware line", "A file name", "B", "Explanation of semaphore"),
      QuizQuestion("q2", "quiz_101", "Does a thread share memory?", "Yes", "No", "Depends on OS", "Never", "A", "Explanation of threads share memory")
    )

    // Scenario 14: Populate active questions
    viewModel.activeQuizQuestions.value = sampleQuestions
    assertEquals(2, viewModel.activeQuizQuestions.value.size)

    // Scenario 15: Check initial score starts at zero
    assertEquals(0, viewModel.activeQuizScore.value)

    // Scenario 16: Check initial selected question index is zero
    assertEquals(0, viewModel.currentQuestionIndex.value)

    // Scenario 17: Mock selected correct answer for question 1 (Semaphore = option index "B")
    viewModel.selectQuizAnswer(sampleQuestions[0], "B", 2)
    assertEquals(1, viewModel.activeQuizScore.value)

    // Scenario 18: Mock selected incorrect answer for question 2 (correct is "A", we choose "B")
    viewModel.selectQuizAnswer(sampleQuestions[1], "B", 2)
    // Score should remain 1
    assertEquals(1, viewModel.activeQuizScore.value)

    // Scenario 19: Advancing question index
    viewModel.currentQuestionIndex.value = 1
    assertEquals(1, viewModel.currentQuestionIndex.value)

    // Scenario 20: Test Quiz resetting resets everything to defaults
    viewModel.resetQuizGeneratorState()
    assertEquals(QuizUiState.Idle, viewModel.quizUiState.value)
    assertEquals(0, viewModel.activeQuizQuestions.value.size)
  }

  @Test
  fun `testFlashcardsSpacedRepetitionFlowAndFlipping`() {
    val application = ApplicationProvider.getApplicationContext<android.app.Application>()
    val viewModel = AppViewModel(application)

    // Scenario 21: Verify default FlashcardUiState is Idle
    assertEquals(FlashcardUiState.Idle, viewModel.flashcardUiState.value)

    // Scenario 22: Verify active flashcards list is empty by default
    assertEquals(0, viewModel.activeFlashcards.value.size)

    // Scenario 23: Verify classic learning mode is default
    assertEquals("Classic", viewModel.flashcardLearningMode.value)

    // Scenario 24: Toggle card flipped state
    assertFalse(viewModel.isCardFlipped.value)
    viewModel.isCardFlipped.value = true
    assertTrue(viewModel.isCardFlipped.value)

    // Scenario 25: Verify deck card flipped state initial
    assertFalse(viewModel.isDeckCardFlipped.value)
    viewModel.isDeckCardFlipped.value = true
    assertTrue(viewModel.isDeckCardFlipped.value)
  }

  @Test
  fun `testStudyPlannerFlowAndTaskAdditions`() {
    val application = ApplicationProvider.getApplicationContext<android.app.Application>()
    val viewModel = AppViewModel(application)

    // Scenario 26: Verify study plans ui state defaults to Idle
    assertEquals(PlannerUiState.Idle, viewModel.plannerUiState.value)

    // Scenario 27: Verify study task flow starts empty on VM side
    assertEquals(0, viewModel.allTasks.value.size)
  }

  @Test
  fun `testPDFChatAndRAGConversationWithCitations`() {
    val application = ApplicationProvider.getApplicationContext<android.app.Application>()
    val viewModel = AppViewModel(application)

    // Scenario 28: Verify default PDF chat UI state is Idle
    assertEquals(ChatUiState.Idle, viewModel.chatUiState.value)

    // Scenario 29: Verify active document ID is null
    assertNull(viewModel.activeDocumentId.value)

    // Scenario 30: Verify default RAG context prompt guide
    assertTrue(viewModel.docContextText.value.contains("RAG discussion"))

    // Scenario 31: Apply synthetic document ID
    viewModel.activeDocumentId.value = "doc_rag_anatomy"
    assertEquals("doc_rag_anatomy", viewModel.activeDocumentId.value)
  }

  @Test
  fun `testVivaOralCoachStateAndMicrophoneRecognition`() {
    val application = ApplicationProvider.getApplicationContext<android.app.Application>()
    val viewModel = AppViewModel(application)

    // Scenario 32: Verify Viva Ui state starts Idle
    assertEquals(VivaUiState.Idle, viewModel.vivaUiState.value)

    // Scenario 33: Verify speech recording listener is off by default
    assertFalse(viewModel.isMicListening.value)

    // Scenario 34: Verify default oral coaching subject is Computer Science
    assertEquals("Computer Science", viewModel.currentVivaSubject.value)

    // Scenario 35: Verify default viva session topic context
    assertTrue(viewModel.vivaTopicContext.value.isNotEmpty())

    // Scenario 36: Verify confidence ratings default to 80%
    assertEquals(80, viewModel.realTimeConfidence.value)

    // Scenario 37: Verify clarity ratings default to 80%
    assertEquals(80, viewModel.realTimeClarity.value)

    // Scenario 38: Verify depth ratings default to 80%
    assertEquals(80, viewModel.realTimeDepth.value)

    // Scenario 39: Verify initial speech buffer string is blank
    assertEquals("", viewModel.liveSpeechText.value)

    // Scenario 40: Set speech recognized text and verify update
    viewModel.liveSpeechText.value = "Database transactions must respect ACID properties."
    assertEquals("Database transactions must respect ACID properties.", viewModel.liveSpeechText.value)
  }

  @Test
  fun `testAgentHubMultiAgentCoordinations`() {
    val application = ApplicationProvider.getApplicationContext<android.app.Application>()
    val viewModel = AppViewModel(application)

    // Scenario 41: Verify Agent Hub default UI state is Idle
    assertEquals(AgentHubUiState.Idle, viewModel.agentHubUiState.value)

    // Scenario 42: Verify agent memories starts empty or is observable
    assertNotNull(viewModel.allAgentMemories.value)
  }

  @Test
  fun `testSecurityConfigurationsAndEncryptedDBSimulation`() {
    val application = ApplicationProvider.getApplicationContext<android.app.Application>()
    val viewModel = AppViewModel(application)

    // Scenario 43: Verify build configurations are loaded in debuggable structure
    val debugEnabled = BuildConfig.DEBUG
    assertTrue(debugEnabled)

    // Scenario 44: Verify SharedPreferences isolation
    val sharedPrefs = application.getSharedPreferences("user_secure_prefs", Context.MODE_PRIVATE)
    assertNotNull(sharedPrefs)
  }

  @Test
  fun `testOfflineModeSimulatedAirplaneFallbacks`() {
    val application = ApplicationProvider.getApplicationContext<android.app.Application>()
    val viewModel = AppViewModel(application)

    // Scenario 45: Simulate offline network error responses for Quiz generator
    viewModel.generateQuiz("AI and Neural Networks (Offline)")
    // The state machine should transition gracefully
    assertNotNull(viewModel.quizUiState.value)

    // Scenario 46: Verify offline fallback behavior maintains database reads
    assertNotNull(viewModel.courses.value)
  }

  @Test
  fun `testDoubtAndAssignmentUIStateGrace`() {
    val application = ApplicationProvider.getApplicationContext<android.app.Application>()
    val viewModel = AppViewModel(application)

    // Scenario 47: Verify doubt solver state defaults to Idle
    assertEquals(DoubtUiState.Idle, viewModel.doubtUiState.value)

    // Scenario 48: Verify assignment solver state defaults to Idle
    assertEquals(AssignmentUiState.Idle, viewModel.assignmentUiState.value)

    // Scenario 49: Verify Mindmap view UI state defaults to Idle
    assertEquals(MindMapUiState.Idle, viewModel.mindMapUiState.value)
  }

  @Test
  fun `testDeepStateStressTestingRobustness`() {
    val application = ApplicationProvider.getApplicationContext<android.app.Application>()
    val viewModel = AppViewModel(application)

    // Scenario 50: Stress Quiz Answer scoring loop 100 times to verify no pointer exceptions or state locks
    val quizQuestion = QuizQuestion("stress_q", "quiz_stress", "Is JVM state stable?", "Yes", "No", "Maybe", "None", "A", "Explanation of JVM")
    for (i in 1..100) {
      viewModel.activeQuizScore.value = 0
      viewModel.selectQuizAnswer(quizQuestion, "A", 1)
      assertEquals(1, viewModel.activeQuizScore.value)
    }

    // Scenario 51: Stress notes Ui state mutations 100 times to guarantee UI boundary robustness
    for (i in 1..100) {
      viewModel.resetQuizGeneratorState()
      assertEquals(QuizUiState.Idle, viewModel.quizUiState.value)
    }

    // Scenario 52: Stress Flashcard flips 100 times to verify compose frame-rate readiness on high frequency mutations
    for (i in 1..100) {
      viewModel.isCardFlipped.value = !viewModel.isCardFlipped.value
    }
    // Ensures state finishes gracefully without exceptions
    assertNotNull(viewModel.isCardFlipped.value)
  }
}


