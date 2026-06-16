package com.example.data

import com.example.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// --- Gemini API Contracts ---

data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
    val systemInstruction: Content? = null
)

data class Content(
    val parts: List<Part>
)

data class Part(
    val text: String? = null
)

data class GenerationConfig(
    val responseMimeType: String? = null,
    val temperature: Float? = null,
    val maxOutputTokens: Int? = null
)

data class GenerateContentResponse(
    val candidates: List<Candidate>? = null
)

data class Candidate(
    val content: Content? = null
)

interface GeminiApi {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val api: GeminiApi by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
        retrofit.create(GeminiApi::class.java)
    }
}

class GeminiService {
    private val apiKey: String = BuildConfig.GEMINI_API_KEY

    suspend fun generateNotes(topicOrContext: String, noteType: String): String {
        val instruction = """
            You are an expert academic tutor and subject matter expert. Generate thorough, high-performance study notes on the given topic.
            Category requested: $noteType (Short, Detailed, Exam, Revision-optimized).
            Structure the notes beautifully using Markdown. Use clear headings, bullet points, study tips, terminology tables, and potential examiner's warnings to make these notes look startup-edtech quality, futuristic, and premium.
        """.trimIndent()

        val prompt = "Generate $noteType notes on: $topicOrContext"
        return executeGeminiCall(prompt, instruction)
    }

    suspend fun chatWithContext(chatHistory: List<ChatMessage>, currentMessage: String, documentContext: String): String {
        val instruction = """
            You are 'Smart Study Prompt Engine' - an advanced academic AI assistant. 
            You must answer questions strictly regarding the uploaded document text.
            Here is the document context:
            === START CONTEXT ===
            $documentContext
            === END CONTEXT ===
            
            Synthesize your answer clearly. Format with Markdown. Use bold sections, cite specific parts of the context if possible, and provide helpful follow-up concepts.
        """.trimIndent()

        // Combine history
        val promptBuilder = StringBuilder()
        chatHistory.takeLast(10).forEach { msg ->
            val roleName = if (msg.sender == "USER") "Student" else "AI Tutor"
            promptBuilder.append("$roleName: ${msg.text}\n")
        }
        promptBuilder.append("Student: $currentMessage\nAI Tutor:")

        return executeGeminiCall(promptBuilder.toString(), instruction)
    }

    suspend fun predictExam(topicOrContext: String): String {
        val instruction = """
            You are a Chairman of the Academic Examination Board. Based on the syllabus or course material context provided, predict the exam questions.
            Structure your output into a beautiful Markdown guide containing:
            1. Unit-wise analysis of core concepts.
            2. High-probability questions (Categorized into 10-Mark Long Questions, 5-Mark Medium Questions, and 2-Mark Short Questions) with expected weightage.
            3. Repeated exam question detection (topics that examiners focus on standardly).
            Make the tone authoritative, encouraging, and highly analytical.
        """.trimIndent()

        val prompt = "Analyze and predict exam questions for: $topicOrContext"
        return executeGeminiCall(prompt, instruction)
    }

    suspend fun generateQuizJson(topicOrContext: String): String {
        val instruction = """
            You are an automated curriculum developer. Generate a quiz about the provided topic.
            You MUST return a JSON list of EXACTLY 5 questions. Do not wrap in markdown tags or ```json blocks - return raw JSON text only.
            
            JSON format:
            [
              {
                "text": "What is the primary function of DNA?",
                "optionA": "Energy storage",
                "optionB": "Protein synthesis instruction",
                "optionC": "Cell structure protection",
                "optionD": "Toxin expulsion",
                "correctAnswer": "B",
                "explanation": "DNA contains the genetic codes which guide cells in protein synthesis."
              }
            ]
        """.trimIndent()

        val prompt = "Generate a 5-question comprehensive quiz on: $topicOrContext"
        return executeGeminiCall(prompt, instruction, useJsonMime = true)
    }

    suspend fun generateFlashcardsJson(topicOrContext: String): String {
        val instruction = """
            You are a memory optimization scientist. Create interactive flashcards utilizing spaced repetition principles.
            You MUST return a JSON list of EXACTLY 6 flashcards. Do not wrap in markdown tags or ```json blocks - return raw JSON text only.
            
            JSON format:
            [
              {
                "front": "Anatomy definition",
                "back": "The branch of science concerned with the bodily structure of humans, animals, and other living organisms."
              }
            ]
        """.trimIndent()

        val prompt = "Generate flashcards on: $topicOrContext"
        return executeGeminiCall(prompt, instruction, useJsonMime = true)
    }

    suspend fun generateStudyPlanJson(examDate: String, topicOrGoal: String): String {
        val instruction = """
            You are an AI learning coordinator. Prepare an adaptive, progressive daily study calendar leading to the exam.
            You MUST return a JSON list of tasks. Do not wrap in markdown tags or ```json blocks - return raw JSON text only.
            
            JSON format:
            [
              {
                "title": "Core Foundations & Historical Overview",
                "dueDate": "Day 1 - Setup",
                "urgency": "High"
              },
              {
                 "title": "Intermediate Theories & Diagnostic Challenges",
                 "dueDate": "Day 2 - Focus",
                 "urgency": "Medium"
              },
              {
                 "title": "Full Synthesis & Sample Question Papers",
                 "dueDate": "Day 3 - Review",
                 "urgency": "Low"
              }
            ]
        """.trimIndent()

        val prompt = "Plan a study routine for testing on $topicOrGoal by $examDate"
        return executeGeminiCall(prompt, instruction, useJsonMime = true)
    }

    suspend fun generateVivaCoachResponse(chatHistory: List<ChatMessage>, userResponse: String, topicContext: String): String {
        val instruction = """
            You are an AI Viva Voce Coach (acting as an affectionate but strict Oral Exam Professor).
            Topic of conversation: $topicContext
            
            Conduct an interactive viva practice:
            1. Analyze the student's text response for precision, terminology, and logical structure.
            2. Provide coaching, point out misconceptions, and give an intuitive 'Confidence / Accuracy Metrics' block.
            3. Ask the next challenging academic follow-up question. Keep the flow crisp and conversational.
        """.trimIndent()

        val promptBuilder = StringBuilder()
        chatHistory.takeLast(10).forEach { msg ->
            val roleName = if (msg.sender == "USER") "Student" else "Professor"
            promptBuilder.append("$roleName: ${msg.text}\n")
        }
        promptBuilder.append("Student: $userResponse\nProfessor:")

        return executeGeminiCall(promptBuilder.toString(), instruction)
    }

    suspend fun generateAssignmentWriteUp(topic: String, formatRequirements: String): String {
        val instruction = """
            You are an elite academic assistant and publication specialist.
            Draft a complete, premium homework assignment or research paper response.
            Format cleanly with Markdown:
            - Professional Thesis Statement
            - Structured Multi-Section Body paragraphs
            - Documented In-Text Citations (Harvard/APA style)
            - References & Bibliography
            Adhere strictly to standard formatting guidelines.
        """.trimIndent()

        val prompt = "Write assignment on: $topic. Secondary requirements: $formatRequirements"
        return executeGeminiCall(prompt, instruction)
    }

    suspend fun generateMindMapHierarchy(topic: String): String {
        val instruction = """
            You are a cognitive map architect. Formulate a textual mind map depicting logical linkages, nodes, and topic concepts.
            Format using standard markdown hierarchy with emojis representing types of connections and entities, plus a structured text explanation summarizing how the nodes link together. Make it look beautiful and easy to trace.
        """.trimIndent()

        val prompt = "Build mind map coordinates and links for: $topic"
        return executeGeminiCall(prompt, instruction)
    }

    suspend fun customGenerate(prompt: String, systemInstruction: String): String {
        return executeGeminiCall(prompt, systemInstruction)
    }

    suspend fun generateVivaTurnJson(
        mode: String,
        subject: String,
        topic: String,
        historyJson: String,
        currentAnswer: String,
        currentQuestion: String
    ): String {
        val instruction = """
            You are a rigorous, highly experienced Academic Dean and Technical Examiner conducting a Viva Voce evaluation.
            Mode: $mode
            Subject: $subject
            Topic Focus: $topic
            
            Current Turn Details:
            - Previous Question Asked: $currentQuestion
            - Student's Answer: $currentAnswer
            
            You must evaluate the student's answer and decide the NEXT question adaptively in the voice of the examiner.
            
            ADAPTIVE LOGIC:
            1. If the answer is highly correct and displays high technical depth -> Increment difficulty for the next question.
            2. If the answer is weak or incomplete -> Ask a probing, constructive progress question.
            3. If the answer is incorrect -> Briefly explain the fundamental concept, state that we are backtracking, and ask a simplified/fundamental question on the same topic.
            4. If the student's answer contradicts something they said/implied in the chat history, flag it in 'inconsistencyDetected' with a polite, professional challenge (e.g. "You previously mentioned... yet now you state...").
            
            Analyze standard academic speech characteristics (response completeness, technical depth, communication clarity) to calculate scores.
            
            You MUST respond with a valid, single compressed RFC-compliant JSON object containing EXACTLY:
            {
              "professorSpeech": "Your spoken feedback and NEXT question text",
              "evaluationScore": 85,
              "evaluationFeedback": "Brief critique pointing out specific strengths and omissions in their response",
              "adaptiveAction": "INCREASE_DIFFICULTY" or "ASK_FOLLOW_UP" or "SIMPLIFY_CONCEPT" or "INITIAL_QUESTION",
              "inconsistencyDetected": false,
              "inconsistencyDetails": "Specific note on inconsistency if true",
              "estimatedConfidence": 80,
              "communicationClarity": 85,
              "technicalDepth": 75,
              "weakAreas": ["exact topic points missed"],
              "suggestedRevision": "Recommended topic for recovery"
            }
            Do NOT include any markdown blocks or conversational wrappers outside the JSON string itself.
        """.trimIndent()

        val prompt = """
            Chat History context:
            $historyJson
            
            Student's answer: $currentAnswer
        """.trimIndent()

        return executeGeminiCall(prompt, instruction, useJsonMime = true)
    }

    private suspend fun executeGeminiCall(
        prompt: String,
        systemInstruction: String,
        useJsonMime: Boolean = false
    ): String {
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "GEMINI_API_KEY_MISSING"
        }

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = Content(parts = listOf(Part(text = systemInstruction))),
            generationConfig = GenerationConfig(
                responseMimeType = if (useJsonMime) "application/json" else "text/plain",
                temperature = 0.4f
            )
        )

        return try {
            val response = GeminiClient.api.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "No response content generated by Smart Study Prompt Engine."
        } catch (e: Exception) {
            "API_CALL_ERROR: ${e.localizedMessage ?: e.message}"
        }
    }
}
