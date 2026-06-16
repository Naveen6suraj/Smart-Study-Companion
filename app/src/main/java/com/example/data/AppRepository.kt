package com.example.data

import android.util.Log
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class AppRepository(
    private val appDao: AppDao,
    private val geminiService: GeminiService
) {
    // Expose local states
    fun getDao(): AppDao = appDao

    val courses: Flow<List<Course>> = appDao.getAllCourses()
    val allNotes: Flow<List<StudyNote>> = appDao.getAllNotes()
    val flashcardSets: Flow<List<FlashcardSet>> = appDao.getAllFlashcardSets()
    val quizzes: Flow<List<Quiz>> = appDao.getAllQuizzes()
    val studyPlans: Flow<List<StudyPlan>> = appDao.getAllStudyPlans()
    val allTasks: Flow<List<StudyTask>> = appDao.getAllStudyTasks()

    fun getSubjectsForCourse(courseId: String): Flow<List<Subject>> = appDao.getSubjectsForCourse(courseId)
    fun getCardsForSet(setId: String): Flow<List<Flashcard>> = appDao.getCardsForSet(setId)
    fun getQuestionsForQuiz(quizId: String): Flow<List<QuizQuestion>> = appDao.getQuestionsForQuiz(quizId)
    fun getTasksForPlan(planId: String): Flow<List<StudyTask>> = appDao.getTasksForPlan(planId)
    fun getChatMessages(sessionType: String): Flow<List<ChatMessage>> = appDao.getMessagesForSession(sessionType)

    // Notes Generation
    suspend fun generateAndSaveNotes(topic: String, noteType: String): Boolean {
        val rawResponse = geminiService.generateNotes(topic, noteType)
        if (rawResponse == "GEMINI_API_KEY_MISSING" || rawResponse.startsWith("API_CALL_ERROR")) {
            return false
        }
        
        // Generate summary block from markdown (First 150 chars as visual preview)
        val cleanPreview = rawResponse.replace("#", "").replace("*", "").take(180) + "..."
        
        val newNote = StudyNote(
            id = UUID.randomUUID().toString(),
            title = "Notes: $topic",
            topic = topic,
            content = rawResponse,
            summary = cleanPreview,
            category = noteType,
            timestamp = System.currentTimeMillis()
        )
        appDao.insertNote(newNote)
        return true
    }

    suspend fun saveNoteDirectly(title: String, topic: String, content: String, category: String) {
        val newNote = StudyNote(
            id = UUID.randomUUID().toString(),
            title = title,
            topic = topic,
            content = content,
            summary = content.take(150),
            category = category,
            timestamp = System.currentTimeMillis()
        )
        appDao.insertNote(newNote)
    }

    suspend fun deleteNote(id: String) {
        appDao.deleteNoteById(id)
    }

    // PDF Chat with RAG Pipeline
    val allDocumentSources: Flow<List<DocumentSource>> = appDao.getAllDocumentSources()

    suspend fun indexAndSaveDocument(title: String, content: String): String {
        val documentId = UUID.randomUUID().toString()
        val docSource = DocumentSource(id = documentId, title = title, sourceUri = null, timestamp = System.currentTimeMillis())
        appDao.insertDocumentSource(docSource)

        // Chunking pipeline: splits raw text into contiguous chunks with overlaps
        val words = content.split(Regex("\\s+")).filter { it.isNotBlank() }
        val chunkSize = 120 // target words per chunk
        val overlap = 25
        var i = 0
        var chunkIndex = 0
        
        while (i < words.size) {
            val endIdx = minOf(i + chunkSize, words.size)
            val chunkWords = words.subList(i, endIdx)
            val chunkText = chunkWords.joinToString(" ")
            
            // Calculate a pseudo page reference
            val pageNumber = (i / 120) + 1
            val citationInfo = "$title (Page $pageNumber)"

            val chunk = DocumentChunk(
                id = UUID.randomUUID().toString(),
                documentId = documentId,
                chunkIndex = chunkIndex++,
                text = chunkText,
                pageNumber = pageNumber,
                citationInfo = citationInfo,
                timestamp = System.currentTimeMillis()
            )
            appDao.insertDocumentChunk(chunk)
            
            i += (chunkSize - overlap)
            if (chunkSize - overlap <= 0) break
        }
        return documentId
    }

    suspend fun searchAndRetrieveContext(query: String, docId: String? = null, limit: Int = 4): Pair<String, List<String>> {
        val allChunks = if (docId != null && docId.isNotBlank()) {
            appDao.getChunksForDocument(docId)
        } else {
            appDao.getAllChunks()
        }

        if (allChunks.isEmpty()) {
            return Pair("", emptyList())
        }

        val queryWords = query.lowercase()
            .replace(Regex("[^a-zA-Z0-9 ]"), "")
            .split(" ")
            .filter { it.isNotBlank() && it.length > 2 } // filter out small stop words

        // BM25 key-phrase matching approximation for semantic prioritization
        val scoredChunks = allChunks.map { chunk ->
            val textLower = chunk.text.lowercase()
            var score = 0.0
            queryWords.forEach { word ->
                if (textLower.contains(word)) {
                    val matches = textLower.split(word).size - 1
                    score += (matches * 1.5) / (matches + 0.5 + (1.5 * (chunk.text.length / 300.0)))
                }
            }
            Pair(chunk, score)
        }.filter { it.second > 0.0 }.sortedByDescending { it.second }.take(limit)

        val finalChunks = if (scoredChunks.isEmpty()) {
            allChunks.take(limit)
        } else {
            scoredChunks.map { it.first }
        }

        val contextBuilder = StringBuilder()
        val citations = mutableListOf<String>()
        finalChunks.forEachIndexed { idx, chunk ->
            contextBuilder.append("--- SOURCE BLOCK ${idx + 1} (${chunk.citationInfo}) ---\n")
            contextBuilder.append(chunk.text).append("\n\n")
            citations.add(chunk.citationInfo)
        }

        return Pair(contextBuilder.toString(), citations)
    }

    suspend fun sendMessageInChat(sessionType: String, text: String, activeDocId: String?): String {
        // 1. Insert User Message
        val userMsg = ChatMessage(sessionType = sessionType, sender = "USER", text = text)
        appDao.insertChatMessage(userMsg)

        // 2. Search relevant context
        val (retrievedContext, citations) = searchAndRetrieveContext(text, activeDocId)

        // 3. Query other messages
        var messageHistory = emptyList<ChatMessage>()
        appDao.getMessagesForSession(sessionType).collect {
            messageHistory = it
        }

        // 4. Request augmented response
        val contextForModel = if (retrievedContext.isNotBlank()) {
            "Here is the highly relevant retrieved textbook chunk source context:\n$retrievedContext\nUse these facts to generate your response."
        } else {
            "No textbook sources indexed yet. Suggest to student to upload or select a course material."
        }

        val response = geminiService.chatWithContext(messageHistory, text, contextForModel)
        val aiText = if (response == "GEMINI_API_KEY_MISSING") {
            "Please configure your **GEMINI_API_KEY** in the AI Studio Secrets panel to chat with your document!"
        } else if (response.startsWith("API_CALL_ERROR")) {
            "An error occurred: $response. Please verify your connection & try again."
        } else {
            val citationBlock = if (citations.isNotEmpty()) {
                "\n\n👉 **Sources Cited:**\n" + citations.distinct().joinToString("\n") { "• $it" }
            } else ""
            response + citationBlock
        }

        // 5. Save AI Response
        val aiMsg = ChatMessage(sessionType = sessionType, sender = "AI", text = aiText)
        appDao.insertChatMessage(aiMsg)
        return aiText
    }

    // Exam Predictor
    suspend fun generateExamPrediction(topic: String): String {
        return geminiService.predictExam(topic)
    }

    // Quiz Generator
    suspend fun generateAndSaveQuiz(topic: String): Boolean {
        val rawJson = geminiService.generateQuizJson(topic)
        if (rawJson == "GEMINI_API_KEY_MISSING" || rawJson.startsWith("API_CALL_ERROR")) {
            return false
        }

        return try {
            val jsonArray = JSONArray(rawJson)
            val quizId = UUID.randomUUID().toString()
            var savedQuestionCount = 0

            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val question = QuizQuestion(
                    id = UUID.randomUUID().toString(),
                    quizId = quizId,
                    text = obj.getString("text"),
                    optionA = obj.getString("optionA"),
                    optionB = obj.getString("optionB"),
                    optionC = obj.getString("optionC"),
                    optionD = obj.getString("optionD"),
                    correctAnswer = obj.getString("correctAnswer"),
                    explanation = obj.getString("explanation")
                )
                appDao.insertQuizQuestion(question)
                savedQuestionCount++
            }

            if (savedQuestionCount > 0) {
                val newQuiz = Quiz(
                    id = quizId,
                    title = "AI Quiz: $topic",
                    topic = topic,
                    score = 0,
                    totalQuestions = savedQuestionCount,
                    timestamp = System.currentTimeMillis()
                )
                appDao.insertQuiz(newQuiz)
                return true
            }
            false
        } catch (e: Exception) {
            Log.e("AppRepository", "Error parsing Quiz JSON: ${e.message}")
            false
        }
    }

    // Flashcard Generator
    suspend fun generateAndSaveFlashcards(topic: String): Boolean {
        val rawJson = geminiService.generateFlashcardsJson(topic)
        if (rawJson == "GEMINI_API_KEY_MISSING" || rawJson.startsWith("API_CALL_ERROR")) {
            return false
        }

        return try {
            val jsonArray = JSONArray(rawJson)
            val setId = UUID.randomUUID().toString()
            var cardCount = 0

            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val card = Flashcard(
                    id = UUID.randomUUID().toString(),
                    setId = setId,
                    front = obj.getString("front"),
                    back = obj.getString("back")
                )
                appDao.insertFlashcard(card)
                cardCount++
            }

            if (cardCount > 0) {
                val set = FlashcardSet(
                    id = setId,
                    title = "Flashcards: $topic",
                    topic = topic,
                    cardCount = cardCount,
                    timestamp = System.currentTimeMillis()
                )
                appDao.insertFlashcardSet(set)
                return true
            }
            false
        } catch (e: Exception) {
            Log.e("AppRepository", "Error parsing Flashcard JSON: ${e.message}")
            false
        }
    }

    // Study Planner
    suspend fun generateAndSaveStudyPlan(examDate: String, goal: String): Boolean {
        val rawJson = geminiService.generateStudyPlanJson(examDate, goal)
        if (rawJson == "GEMINI_API_KEY_MISSING" || rawJson.startsWith("API_CALL_ERROR")) {
            return false
        }

        return try {
            val jsonArray = JSONArray(rawJson)
            val planId = UUID.randomUUID().toString()
            var taskCount = 0

            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val task = StudyTask(
                    id = UUID.randomUUID().toString(),
                    planId = planId,
                    title = obj.getString("title"),
                    dueDate = obj.getString("dueDate"),
                    urgency = obj.optString("urgency", "Medium"),
                    isCompleted = false
                )
                appDao.insertStudyTask(task)
                taskCount++
            }

            if (taskCount > 0) {
                val plan = StudyPlan(
                    id = planId,
                    title = "Syllabus Plan: $goal",
                    examDate = examDate,
                    progress = 0.0f,
                    timestamp = System.currentTimeMillis()
                )
                appDao.insertStudyPlan(plan)
                return true
            }
            false
        } catch (e: Exception) {
            Log.e("AppRepository", "Error parsing Study Plan JSON: ${e.message}")
            false
        }
    }

    suspend fun updateTaskStatus(task: StudyTask, isCompleted: Boolean) {
        val updated = task.copy(isCompleted = isCompleted)
        appDao.insertStudyTask(updated)
    }

    suspend fun updateFlashcardDifficulty(card: Flashcard, difficulty: String) {
        val updated = card.copy(
            difficulty = difficulty,
            revisionCount = card.revisionCount + 1,
            nextRevision = System.currentTimeMillis() + when (difficulty) {
                "Easy" -> 86400000L * 4 // Revision in 4 days
                "Medium" -> 86400000L * 2 // Revision in 2 days
                else -> 3600000L * 4 // Revision in 4 hours
            }
        )
        appDao.insertFlashcard(updated)
    }

    suspend fun saveQuizScore(quiz: Quiz, score: Int) {
        val updated = quiz.copy(score = score)
        appDao.insertQuiz(updated)
    }

    // Viva Practice Voice / Conversation
    suspend fun sendVivaCoachResponse(userResponse: String, topicContext: String): ChatMessage {
        // 1. Fetch chat history
        var messageHistory = emptyList<ChatMessage>()
        appDao.getMessagesForSession("VIVA_COACH").collect {
            messageHistory = it
        }

        // 2. Request response
        val response = geminiService.generateVivaCoachResponse(messageHistory, userResponse, topicContext)
        val aiText = if (response == "GEMINI_API_KEY_MISSING") {
            "Viva prompt requires your standard **GEMINI_API_KEY** set up in your secrets panel."
        } else if (response.startsWith("API_CALL_ERROR")) {
            "An API issue occurred: $response"
        } else {
            response
        }

        // 3. Insert user & AI responses in database
        val userMsg = ChatMessage(sessionType = "VIVA_COACH", sender = "USER", text = userResponse)
        appDao.insertChatMessage(userMsg)

        val aiMsg = ChatMessage(sessionType = "VIVA_COACH", sender = "AI", text = aiText)
        appDao.insertChatMessage(aiMsg)

        return aiMsg
    }

    suspend fun writeAssignment(topic: String, formatRequirements: String): String {
        return geminiService.generateAssignmentWriteUp(topic, formatRequirements)
    }

    suspend fun generateMindMap(topic: String): String {
        return geminiService.generateMindMapHierarchy(topic)
    }

    suspend fun clearChatHistory(sessionType: String) {
        appDao.clearChatSession(sessionType)
    }

    // Seed initial demo database values (First run)
    suspend fun seedInitialDataIfEmpty() {
        // Seed standard courses & sample notes to give a premium pre-populated experience
        val defaultCourses = listOf(
            Course("course_cs", "Computer Science & Engineering", "Comprehensive engineering syllabi including AI, OS, and computer networks."),
            Course("course_med", "Medical & Anatomical Sciences", "Rigorous diagnostic medicine study, organic cellular biology, and pathology."),
            Course("course_comp", "Competitive Exam Aspirants", "UPSC, GRE, USMLE preparation material and important predictive question sets.")
        )
        for (c in defaultCourses) {
            appDao.insertCourse(c)
        }

        // Seed subjects
        appDao.insertSubject(Subject("sub_networks", "course_cs", "Computer Networks Protocol Syllabi", "CS-402"))
        appDao.insertSubject(Subject("sub_anatomy", "course_med", "Anatomy & Physiology", "MED-101"))
        appDao.insertSubject(Subject("sub_quant", "course_comp", "Quantitative Reasoning & Logic", "GRE-01"))

        // Seed default template note
        appDao.insertNote(
            StudyNote(
                id = "seeded_note_1",
                title = "Study Note: OSI Layer Architecture",
                topic = "Syllabus Section 2: OSI Model",
                content = """
                    # The 7 Layers of Open Systems Interconnection (OSI Model)
                    
                    The OSI model represents the canonical architectural framework for networking communication. It divides the network architecture into 7 distinct segments:
                    
                    ### 1. Physical Layer
                    Handles electrical, radio, and mechanical transmission of raw bit streams. E.g., Ethernet cables, hubs.
                    
                    ### 2. Data Link Layer
                    Responsible for node-to-node framing, flow control, and physical error recovery. Consists of MAC and LLC sublayers.
                    
                    ### 3. Network Layer
                    Handles routing and IP addressing. Determines the best physical path for transmitting packet data. E.g., IP, ICMP, routers.
                    
                    ### 4. Transport Layer
                    Ensures end-to-end reliable communication via flow regulation and segmentation. E.g., TCP, UDP.
                    
                    ### 5. Session Layer
                    Establishes, manages, and terminates conversation sessions between systems.
                    
                    ### 6. Presentation Layer
                    Translates, encrypts, and compresses data. Converts character sets so target services understand.
                    
                    ### 7. Application Layer
                    Directly interacts with client software. E.g., HTTPS, FTP, DNS.
                    
                    ---
                    **EXAM TIP**: Remember the network layers acronym: **P**lease **D**o **N**ot **T**hrow **S**ausage **P**izza **A**way (Physical ➔ Application).
                """.trimIndent(),
                summary = "Detailed visual summary of the Open Systems Interconnection model layers and key active protocols.",
                category = "Detailed"
            )
        )

        // Seed default textbook/document chapters for RAG pipeline
        indexAndSaveDocument(
            title = "Computer Networks Protocol Syllabi",
            content = "This module covers the TCP/IP suite. IP fragmentation occurs when packet data exceeds the maximum transmission unit (MTU). The header includes identification, flags, and fragment offset fields. Transmission Control Protocol (TCP) ensures reliable delivery by employing sequence numbers and acknowledgment indicators. Sliding window protocols dynamically manage congestion control by adjusting receiver window sizes (rwnd) and congestion window sizes (cwnd). Border Gateway Protocol (BGP) acts as an exterior routing protocol establishing pathways across autonomous network systems. User Datagram Protocol (UDP) offers lightweight connectionless communication, verified optional checksums. Domain Name System (DNS) performs authoritative mappings translating domain hosts into IP network destinations."
        )

        indexAndSaveDocument(
            title = "USMLE Human Medical Pathology",
            content = "Clinical pathology analysis of ischemic cardiovascular conditions. Atherogenesis begins with inflammatory endothelial cell injury, resulting in subendothelial lipid accumulation and macrophage foam cell infiltration. Fibrous plaques expand over decades, causing stenotic coronary blood flow deficiency. Myocardial infarction events trigger progressive left ventricular dynamic muscle remodeling, governed by regional necrosis, scar synthesis, and hypertrophic adaptation. Serum markers such as Cardiac Troponin I and T exhibit highly specific elevated kinetics within 3-4 hours post-ischemic damage. Serum lactic dehydrogenase isoenzymes demonstrate delayed peak patterns, optimizing diagnostic sensitivity over multi-day monitoring periods."
        )
    }

    // --- Smart Notes Generation Repository Layer ---

    val allNotesEntities: Flow<List<NotesEntity>> = appDao.getAllNotesEntities()

    fun getNotesEntitiesByDocument(docId: String): Flow<List<NotesEntity>> = appDao.getNotesEntitiesByDocument(docId)

    suspend fun saveGeneratedNotes(notes: NotesEntity) {
        appDao.insertNotesEntity(notes)
    }

    suspend fun deleteNotes(id: String) {
        appDao.deleteNotesEntityById(id)
    }

    suspend fun loadNotes(id: String): NotesEntity? {
        appDao.incrementNotesEntityViews(id, System.currentTimeMillis())
        return appDao.getNotesEntityById(id)
    }

    suspend fun toggleNotesEntityFavorite(id: String, favorite: Boolean) {
        appDao.setNotesEntityFavorite(id, favorite)
    }

    suspend fun generateNotes(
        documentId: String?,
        topic: String,
        noteType: String,
        subject: String,
        unit: String
    ): String {
        val searchFor = if (topic.isNotBlank()) "$topic $subject $unit" else "$subject $unit"
        val (retrievedContext, citations) = searchAndRetrieveContext(query = searchFor, docId = documentId, limit = 5)

        val baseContext = if (retrievedContext.isNotBlank()) {
            retrievedContext
        } else {
            "No direct local chunks found. Please formulate high-precision academic responses based on best standard scientific and general textbooks."
        }

        val systemInstruction = when (noteType) {
            "SHORT_NOTES" -> """
                You are a Senior Academic Lecturer. Generate comprehensive SHORT STUDY NOTES.
                Subject: $subject | Unit: $unit | Topic: $topic
                
                Requirements:
                - Focus strictly on high-density definitions, key bulleted facts, and concise core summaries.
                - Prevent any filler introduction or conversational chat.
                - Use citations where facts are derived from the context sources.
                - Format visually using Premium Markdown styling with clean bold headings.
            """.trimIndent()
            
            "DETAILED_NOTES" -> """
                You are a Subject Matter Specialist Professor. Generate detailed high-performance study notes.
                Subject: $subject | Unit: $unit | Topic: $topic
                
                Requirements:
                - Provide complete conceptual explanations, in-depth breakdowns, biochemical or technical system terminology maps, and diagrams described in text.
                - Guarantee 100% technical precision and base claims directly on cited source text to block hallucinations.
                - Lay out beautifully with headers, blockquotes, bullet points, and comparative tables.
            """.trimIndent()

            "EXAM_NOTES" -> """
                You are an elite Examination Board Director. Prepare EXAM-TARGETED notes.
                Subject: $subject | Unit: $unit | Topic: $topic
                
                Requirements:
                - Generate high-probability 2-Mark Question & Answer sets, 5-Mark detailed conceptual questions & analytical answers, and 10-Mark comprehensive essay blueprints with solved sections.
                - Direct the student on frequent pitfalls, scoring heuristics, and examiner insights.
                - Fully decorate with precise academic citations.
            """.trimIndent()

            "REVISION_NOTES" -> """
                You are a memory optimization scientist. Generate REVISION-OPTIMIZED active-recall review guides.
                Subject: $subject | Unit: $unit | Topic: $topic
                
                Requirements:
                - Employ Cornell Notes structure or Question-Side/Answer-Side active-recall pairing.
                - Organize formulas, algorithms, or chemical reaction equations into premium readable bullet blocks.
                - Format visually with highlighted blocks and robust citations.
            """.trimIndent()

            "CHEAT_SHEET" -> """
                You are a curriculum designer. Prepare an ultra-dense, 1-page rapid CHEAT SHEET & last-minute revision list.
                Subject: $subject | Unit: $unit | Topic: $topic
                
                Requirements:
                - Output only highly essential definitions, condensed formulas, key equations, and high-frequency facts.
                - Strict limit on verbose prose: use compact bullet structures and bold terminology labels.
            """.trimIndent()

            "TOPIC_SUMMARIZATION" -> """
                You are an executive documentation summarizer. Generate a multi-format TOPIC SUMMARIZATION.
                Subject: $subject | Unit: $unit | Topic: $topic
                
                Requirements:
                - Formulate a cohesive, rich paragraph synthesis summarizing the material.
                - Next, extract a complete, bulleted index enumerating core analytical findings.
                - Complete with an Exam Blueprint checklist.
            """.trimIndent()

            else -> """
                You are an advanced academic AI assistant. Generate robust study guides for $topic regarding $subject.
                Format cleanly with markdown and list exact citations.
            """.trimIndent()
        }

        val prompt = if (retrievedContext.isNotBlank()) {
            """
                === SOURCE DOCUMENTATION CONTEXT ===
                $baseContext
                
                Task: Relying strictly on the source facts above (and appending relevant citations like '[Computer Networks Protocol Syllabi (Page 1)]'), generate the optimized $noteType document.
            """.trimIndent()
        } else {
            """
                Task: Generate the optimized $noteType document for $subject (Unit $unit): $topic using best verified scientific textbooks.
            """.trimIndent()
        }

        return geminiService.customGenerate(prompt, systemInstruction)
    }

    suspend fun generateSummary(documentId: String?, topic: String, subject: String, unit: String): String =
        generateNotes(documentId, topic, "TOPIC_SUMMARIZATION", subject, unit)

    suspend fun generateRevisionNotes(documentId: String?, topic: String, subject: String, unit: String): String =
        generateNotes(documentId, topic, "REVISION_NOTES", subject, unit)

    suspend fun generateExamNotes(documentId: String?, topic: String, subject: String, unit: String): String =
        generateNotes(documentId, topic, "EXAM_NOTES", subject, unit)

    // --- AI Quiz & Assessment Engine ---

    val allQuizEntities: Flow<List<QuizEntity>> = appDao.getAllQuizEntities()
    val allQuizAttempts: Flow<List<QuizAttemptEntity>> = appDao.getAllQuizAttempts()

    suspend fun getQuizEntity(id: String): QuizEntity? = appDao.getQuizEntityById(id)

    fun getQuestionsForQuizFlow(quizId: String): Flow<List<QuestionEntity>> = appDao.getQuestionsForQuizEntity(quizId)

    suspend fun getQuestionsForQuizEntityList(quizId: String): List<QuestionEntity> = appDao.getQuestionsForQuizEntityList(quizId)

    suspend fun submitQuestionAnswer(questionId: String, userAns: String) {
        appDao.updateQuestionAnswer(questionId, userAns)
    }

    suspend fun insertQuizEntityDirectly(quiz: QuizEntity) {
        appDao.insertQuizEntity(quiz)
    }

    suspend fun deleteQuiz(id: String) {
        appDao.deleteQuizEntityById(id)
    }

    suspend fun submitQuizAttempt(
        quizId: String,
        score: Int,
        totalQuestions: Int,
        durationSeconds: Long
    ) {
        val percentage = if (totalQuestions > 0) (score.toFloat() / totalQuestions) * 100f else 0f
        appDao.updateQuizResults(quizId, score, percentage, "COMPLETED")

        val attemptId = UUID.randomUUID().toString()
        val attempt = QuizAttemptEntity(
            id = attemptId,
            quizId = quizId,
            attemptedAt = System.currentTimeMillis(),
            score = score,
            totalQuestions = totalQuestions,
            duration = durationSeconds,
            accuracy = percentage
        )
        appDao.insertQuizAttempt(attempt)
    }

    suspend fun generateAiQuiz(
        documentId: String?,
        subject: String,
        unit: String,
        topic: String,
        difficulty: String, // Easy, Medium, Hard, Expert
        questionType: String, // MCQ, TRUE_FALSE, FILL_BLANKS, SHORT_ANSWER, LONG_ANSWER, VIVA, MATCH_FOLLOWING
        questionCount: Int
    ): QuizEntity? {
        val searchQuery = if (topic.isNotBlank()) "$topic $subject $unit" else "$subject $unit"
        val (retrievedContext, citations) = searchAndRetrieveContext(query = searchQuery, docId = documentId, limit = 5)

        val contextBlock = if (retrievedContext.isNotBlank()) {
            "Rely strictly on these retrieved facts to form questions and answers:\n$retrievedContext"
        } else {
            "Generate standard high-precision curriculum questions for the topic: $topic."
        }

        val systemInstruction = """
            You are an elite academic curriculum software architect.
            Build a valid JSON array containing exactly $questionCount questions.
            Difficulty level: $difficulty
            Question Type: $questionType (Can be: MCQ, TRUE_FALSE, FILL_BLANKS, SHORT_ANSWER, LONG_ANSWER, VIVA, MATCH_FOLLOWING)
            Subject: $subject | Unit: $unit | Topic: $topic

            JSON Schema Requirement:
            Each object in the array must have exactly these fields:
            - "question": (String) The actual question text. For MATCH_FOLLOWING, present the pairs or lists clearly.
            - "optionA": (String) A choice text. Must be filled for MCQ or TRUE_FALSE ("True" / "False").
            - "optionB": (String) A choice text. Must be filled for MCQ or TRUE_FALSE ("True" / "False").
            - "optionC": (String) A choice text. Empty string if not applicable.
            - "optionD": (String) A choice text. Empty string if not applicable.
            - "correctAnswer": (String) For MCQ/TRUE_FALSE, must be exactly "A", "B", "C", or "D". For others, provide a precise correct answer string/text or phrase.
            - "explanation": (String) The rigorous tutorial explanation of why the answer is correct and details of the background topic.
            - "citation": (String) Citation based on sources, e.g. "$subject (Unit $unit)" or precise source citation.

            CRITICAL: Output ONLY a valid JSON array. Begin with '[' and end with ']'. Do not output markdown code formatting, comments, or extra explanations. Properly escape quotes inside key/value strings.
        """.trimIndent()

        val prompt = """
            $contextBlock
            
            Generate the $questionCount questions of type $questionType at $difficulty difficulty.
        """.trimIndent()

        val rawJson = geminiService.customGenerate(prompt, systemInstruction)
        if (rawJson == "GEMINI_API_KEY_MISSING" || rawJson.startsWith("API_CALL_ERROR")) {
            return null
        }

        return try {
            val cleanJson = rawJson.replace("```json", "").replace("```", "").trim()
            val jsonArray = JSONArray(cleanJson)
            
            val quizId = UUID.randomUUID().toString()
            val quiz = QuizEntity(
                id = quizId,
                title = if (topic.isNotBlank()) "Quiz: $topic" else "$questionType Assessment ($subject)",
                subject = subject,
                unit = unit,
                topic = topic,
                difficulty = difficulty,
                questionCount = jsonArray.length(),
                createdAt = System.currentTimeMillis(),
                sourceDocumentId = documentId,
                score = 0,
                percentage = 0f,
                completionStatus = "NOT_STARTED"
            )

            val questionsList = mutableListOf<QuestionEntity>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                questionsList.add(
                    QuestionEntity(
                        id = UUID.randomUUID().toString(),
                        quizId = quizId,
                        question = obj.optString("question", "Question placeholder $i?"),
                        optionA = obj.optString("optionA", ""),
                        optionB = obj.optString("optionB", ""),
                        optionC = obj.optString("optionC", ""),
                        optionD = obj.optString("optionD", ""),
                        correctAnswer = obj.optString("correctAnswer", "A"),
                        explanation = obj.optString("explanation", "No explanation available."),
                        difficulty = difficulty,
                        sourceCitation = obj.optString("citation", citations.firstOrNull() ?: "$subject Unit $unit"),
                        questionType = questionType
                    )
                )
            }

            appDao.insertQuizEntity(quiz)
            appDao.insertQuestionEntities(questionsList)
            quiz
        } catch (e: Exception) {
            Log.e("QuizCreation", "Error parsing questions JSON", e)
            null
        }
    }

    // --- Phase 5 Flashcard & Spaced Repetition Engine ---
    val allFlashcardDecks: Flow<List<FlashcardDeckEntity>> = appDao.getAllFlashcardDecks()
    val allFlashcardEntities: Flow<List<FlashcardEntity>> = appDao.getAllFlashcardEntitiesFlow()
    val allReviewSessions: Flow<List<ReviewSessionEntity>> = appDao.getAllReviewSessions()

    fun getFlashcardsForDeck(deckId: String): Flow<List<FlashcardEntity>> = appDao.getFlashcardsForDeck(deckId)
    suspend fun getFlashcardsForDeckList(deckId: String): List<FlashcardEntity> = appDao.getFlashcardsForDeckList(deckId)

    suspend fun toggleFlashcardBookmark(id: String, isBookmarked: Boolean) {
        appDao.toggleFlashcardBookmark(id, isBookmarked)
    }

    suspend fun toggleFlashcardFavorite(id: String, isFavorite: Boolean) {
        appDao.toggleFlashcardFavorite(id, isFavorite)
    }

    suspend fun insertReviewSession(session: ReviewSessionEntity) {
        appDao.insertReviewSession(session)
    }

    suspend fun deleteFlashcardDeck(deckId: String) {
        appDao.deleteFlashcardDeckById(deckId)
    }

    // SM-2 Spaced Repetition Algorithm calculations
    fun calculateNextReview(
        rating: Int, // rating range 1 to 5
        currentEF: Float,
        currentRepetition: Int,
        currentInterval: Int
    ): Triple<Float, Int, Int> {
        val q = rating.coerceIn(1, 5)
        val newRepetition: Int
        val newInterval: Int
        
        if (q >= 3) {
            newRepetition = currentRepetition + 1
            newInterval = when (newRepetition) {
                1 -> 1 // 1 day
                2 -> 6 // 6 days
                else -> Math.round(currentInterval * currentEF).coerceAtLeast(1)
            }
        } else {
            newRepetition = 0
            newInterval = 1 // reset interval
        }
        
        var newEF = currentEF + (0.1f - (5f - q) * (0.08f + (5f - q) * 0.02f))
        if (newEF < 1.3f) newEF = 1.3f
        
        return Triple(newEF, newRepetition, newInterval)
    }

    suspend fun submitFlashcardReview(cardId: String, rating: Int): FlashcardEntity? {
        val card = appDao.getFlashcardById(cardId) ?: return null
        
        val (newEF, newRepetition, newInterval) = calculateNextReview(
            rating = rating,
            currentEF = card.easeFactor,
            currentRepetition = card.repetitionCount,
            currentInterval = card.reviewInterval
        )
        
        val isSuccess = if (rating >= 3) 1 else 0
        val nextReviewDate = System.currentTimeMillis() + (newInterval * 24L * 60L * 60L * 1000L)
        
        val updatedCard = card.copy(
            easeFactor = newEF,
            repetitionCount = newRepetition,
            reviewInterval = newInterval,
            nextReviewDate = nextReviewDate,
            reviewCount = card.reviewCount + 1,
            successCount = card.successCount + isSuccess,
            difficulty = when {
                newEF < 1.7f -> "Hard"
                newEF < 2.3f -> "Medium"
                else -> "Easy"
            }
        )
        
        appDao.updateFlashcardReviewSM2(
            id = cardId,
            easeFactor = newEF,
            repetitionCount = newRepetition,
            reviewInterval = newInterval,
            nextReviewDate = nextReviewDate,
            successCount = updatedCard.successCount,
            reviewCount = updatedCard.reviewCount,
            difficulty = updatedCard.difficulty
        )
        
        // Recalculate Deck Level Mastery
        recalculateDeckMastery(card.deckId)
        
        return updatedCard
    }

    suspend fun recalculateDeckMastery(deckId: String) {
        val cards = appDao.getFlashcardsForDeckList(deckId)
        if (cards.isEmpty()) return
        
        val totalCards = cards.size
        
        // Percentage of average success rate across reviews
        val avgSuccessRate = cards.map {
            if (it.reviewCount > 0) (it.successCount.toFloat() / it.reviewCount.toFloat()) else 1.0f
        }.average().toFloat() * 100f
        
        appDao.updateFlashcardDeckMastery(
            id = deckId,
            masteryLevel = avgSuccessRate.coerceIn(0f, 100f),
            cardCount = totalCards
        )
    }

    suspend fun generateSpacedFlashcardsDecks(
        documentId: String?,
        subject: String,
        unit: String,
        topic: String,
        cardType: String, // "Definition Cards", "Formula Cards", "Concept Cards", "Algorithm Cards", "Theorem Cards", "Interview Cards", "Viva Cards"
        difficulty: String, // "Easy", "Medium", "Hard"
        notesId: String?,
        quizId: String?
    ): FlashcardDeckEntity? {
        val searchFor = if (topic.isNotBlank()) "$topic $subject $unit" else "$subject $unit"
        val (retrievedContext, citations) = searchAndRetrieveContext(query = searchFor, docId = documentId, limit = 5)
        
        val notesContext = if (notesId != null) {
            val note = appDao.getNotesEntityById(notesId)
            note?.generatedContent ?: ""
        } else {
            ""
        }
        
        val quizContext = if (quizId != null) {
            val questions = appDao.getQuestionsForQuizEntityList(quizId)
            questions.joinToString("\n") { q ->
                "Question: ${q.question} | Explanation: ${q.explanation} | Correct: ${q.correctAnswer} | UserAns: ${q.userAns ?: ""}"
            }
        } else {
            ""
        }
        
        val baseContext = if (retrievedContext.isNotBlank()) {
            retrievedContext
        } else {
            "No direct local chunks found. Prepare accurate scientific flashcards of type $cardType based on high-yield textbooks."
        }

        val systemInstruction = """
            You are a Memory Optimization Scientist and Spaced Repetition Design Expert.
            You must generate EXACTLY 6 professional, clear study flashcards.
            Subject: $subject | Unit: $unit | Topic: $topic
            Card Customization Type: $cardType
            Target Difficulty Level: $difficulty
            
            Follow strict instructions:
            - Avoid duplicates.
            - Ensure front and back text are concise, readable, and scientific.
            - Do not include any HTML formatting, markdown code blocks (like ```json), or chatter.
            - Return ONLY a raw valid minified JSON array of JSON objects.
            
            Each object in the JSON list MUST have these literal fields:
            - "front": accurate short concept, formula question, interview prompt, or definition keyword.
            - "back": complete answer, explanation, derivation, or exact definition.
            - "citation": reference info from citation sources or textbook.
        """.trimIndent()

        val prompt = """
            Database context content to use:
            === RETRIEVED RESOURCES ===
            ${baseContext.take(2000)}
            
            === ASSOCIATED STUDENT NOTES ===
            ${notesContext.take(1500)}
            
            === STUDENT QUIZ MISTAKES ===
            $quizContext
            
            Compose exactly 6 flashcards as a JSON array now.
        """.trimIndent()

        val rawResponse = geminiService.customGenerate(prompt, systemInstruction)
        if (rawResponse == "GEMINI_API_KEY_MISSING" || rawResponse.startsWith("API_CALL_ERROR")) {
            return null
        }

        return try {
            val cleanJson = rawResponse.trim().removePrefix("```json").removeSuffix("```").trim()
            val jsArray = JSONArray(cleanJson)
            
            val deckId = UUID.randomUUID().toString()
            val cardsList = mutableListOf<FlashcardEntity>()
            
            for (i in 0 until jsArray.length()) {
                val obj = jsArray.getJSONObject(i)
                cardsList.add(
                    FlashcardEntity(
                        id = UUID.randomUUID().toString(),
                        deckId = deckId,
                        frontText = obj.optString("front", "Term $i"),
                        backText = obj.optString("back", "Definition/Answer $i"),
                        difficulty = difficulty,
                        sourceCitation = obj.optString("citation", citations.firstOrNull() ?: "$subject Unit $unit"),
                        createdAt = System.currentTimeMillis(),
                        reviewCount = 0,
                        successCount = 0,
                        easeFactor = 2.5f,
                        repetitionCount = 0,
                        reviewInterval = 0,
                        nextReviewDate = System.currentTimeMillis() + (i * 1000L),
                        isBookmarked = false,
                        isFavorite = false,
                        cardType = cardType
                    )
                )
            }
            
            val deck = FlashcardDeckEntity(
                id = deckId,
                title = if (topic.isNotEmpty()) "$topic Pack ($cardType)" else "$cardType Premium Set",
                subject = subject,
                unit = unit,
                topic = topic,
                sourceDocumentId = documentId,
                createdAt = System.currentTimeMillis(),
                cardCount = cardsList.size,
                masteryLevel = 0f
            )
            
            appDao.insertFlashcardDeck(deck)
            appDao.insertFlashcardEntities(cardsList)
            deck
        } catch (e: Exception) {
            Log.e("FlashcardGeneration", "Error parsing flashcard responses", e)
            null
        }
    }

    suspend fun askGemini(prompt: String, system: String): String {
        return geminiService.customGenerate(prompt, system)
    }

    // --- PHASE 6 VIVA COACH FUNCTIONS ---
    val allVivaSessions: Flow<List<VivaSessionEntity>> = appDao.getAllVivaSessions()

    fun getQuestionsForVivaSession(sessionId: String): Flow<List<VivaQuestionEntity>> =
        appDao.getQuestionsForVivaSession(sessionId)

    suspend fun getQuestionsForVivaSessionList(sessionId: String): List<VivaQuestionEntity> =
        appDao.getQuestionsForVivaSessionList(sessionId)

    suspend fun saveVivaSession(session: VivaSessionEntity) {
        appDao.insertVivaSession(session)
    }

    suspend fun getVivaSessionById(id: String): VivaSessionEntity? =
        appDao.getVivaSessionById(id)

    suspend fun saveVivaQuestion(question: VivaQuestionEntity) {
        appDao.insertVivaQuestion(question)
    }

    suspend fun generateVivaTurn(
        mode: String,
        subject: String,
        topic: String,
        historyJson: String,
        currentAnswer: String,
        currentQuestion: String
    ): JSONObject? {
        val rawResponse = geminiService.generateVivaTurnJson(mode, subject, topic, historyJson, currentAnswer, currentQuestion)
        if (rawResponse == "GEMINI_API_KEY_MISSING" || rawResponse.startsWith("API_CALL_ERROR")) {
            return null
        }
        return try {
            JSONObject(rawResponse)
        } catch (e: Exception) {
            Log.e("AppRepository", "Error parsing turn JSON: $rawResponse", e)
            null
        }
    }

    // --- PHASE 7 MULTI-AGENT AI LEARNING SYSTEM ---
    val allAgentMemories: Flow<List<AgentMemoryEntity>> = appDao.getAllAgentMemories()

    fun getAgentMemoriesByType(agentType: String): Flow<List<AgentMemoryEntity>> =
        appDao.getAgentMemoriesByType(agentType)

    suspend fun saveAgentMemory(memory: AgentMemoryEntity) {
        appDao.insertAgentMemory(memory)
    }

    suspend fun clearAgentMemories() {
        appDao.clearAgentMemories()
    }
}

