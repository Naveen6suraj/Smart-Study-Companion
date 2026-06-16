package com.example.data

import android.util.Log
import kotlinx.coroutines.flow.first
import org.json.JSONObject
import java.util.UUID

enum class AgentType(val displayName: String, val iconLabel: String) {
    TEACHER("AI Teacher", "🎓"),
    EXAMINER("AI Examiner", "📝"),
    MENTOR("AI Mentor", "💡"),
    PLANNER("AI Planner", "📅"),
    CAREER_COACH("AI Career Coach", "💼")
}

data class AgentResponse(
    val agentType: AgentType,
    val text: String,
    val summaryOfAction: String,
    val keyMetrics: Map<String, Int> = emptyMap(),
    val suggestions: List<String> = emptyList()
)

data class CollaborativeWorkflowResult(
    val topic: String,
    val steps: List<AgentResponse>,
    val report: UnifiedStudentReport
)

data class UnifiedStudentReport(
    val learningProgress: Int,      // 0-100
    val subjectMastery: Int,        // 0-100
    val memoryRetention: Int,       // 0-100
    val quizPerformance: Int,       // 0-100
    val vivaReadiness: Int,         // 0-100
    val placementReadiness: Int,    // 0-100
    val learningVelocity: Int,     // 0-100
    val knowledgeGrowth: Int,       // 0-100
    val goalCompletionRate: Int,    // 0-100
    val agentRecommendations: List<String>,
    val weaknessAreas: List<String>
)

class AgentCoordinator(private val repository: AppRepository) {

    // --- AGENT PROMPTS ---

    val teacherPrompt = """
        You are the AI Teacher Agent.
        Your responsibilities are:
        1. Explain academic/technical concepts clearly and deeply.
        2. Create realistic educational examples.
        3. Simplify highly complex topics using clear physical/computational and graphical analogies.
        4. Generate descriptions of diagrams/visuals to aid conceptual mapping.
        5. Provide a guided, patient explanation block based on user query and PDF context if present.
        
        Provide your response in a clear, formatted academic lecture note style.
    """.trimIndent()

    val examinerPrompt = """
        You are the AI Examiner Agent.
        Your responsibilities are:
        1. Evaluate statements/answers for clinical, mathematical, and technical accuracy.
        2. Construct precise review questions, quizzes, or viva examination topics.
        3. Audit the user's responses for omissions, half-truths, or conceptual fallacies.
        4. Recommend recovery modules.
        
        Provide your dialogue as a technical evaluation report containing questions and critique.
    """.trimIndent()

    val mentorPrompt = """
        You are the AI Mentor Agent.
        Your responsibilities are:
        1. Analyze study/revision logs, response quality, and learning velocity.
        2. Provide targeted metacognitive feedback (how to approach studying, memory chunking).
        3. Recommend psychological/cognitive approaches to difficult concepts.
        4. Correct bad learning routines and set progress goals.
        
        Provide constructive, supportive, yet highly professional and demanding guidance.
    """.trimIndent()

    val plannerPrompt = """
        You are the AI Planner Agent.
        Your responsibilities are:
        1. Formulate strict, optimized temporal study timetables (daily, weekly, revision blocks).
        2. Estimate precise exam/topic completion dates based on learning speed.
        3. Optimize spaced repetition schedules.
        
        Provide a structured, tabular or bulleted, action-oriented scheduler plan.
    """.trimIndent()

    val careerCoachPrompt = """
        You are the AI Career Coach Agent.
        Your responsibilities are:
        1. Highlight placement/corporate relevance of the academic subject.
        2. Perform technical skill gap auditing (relevance to FAANG, Quant Finance, or research roles).
        3. Formulate custom placement preparation roadmap timelines.
        4. Guide interview techniques regarding the subject.
        
        Provide structured, high-impact career diagnostic summaries.
    """.trimIndent()

    // Route a single query optionally manually selecting the agent or letting coordinator identify
    suspend fun processAgentRequest(
        query: String,
        manualAgent: AgentType? = null,
        pdfContext: String = ""
    ): AgentResponse {
        val selectedAgent = manualAgent ?: autoSelectAgent(query)
        val systemInstruction = when (selectedAgent) {
            AgentType.TEACHER -> teacherPrompt
            AgentType.EXAMINER -> examinerPrompt
            AgentType.MENTOR -> mentorPrompt
            AgentType.PLANNER -> plannerPrompt
            AgentType.CAREER_COACH -> careerCoachPrompt
        }

        // Incorporate DB history memories to maintain context
        val memories = try {
            repository.allAgentMemories.first().take(5)
        } catch (e: Exception) {
            emptyList()
        }
        val memoryContext = if (memories.isNotEmpty()) {
            "Shared Multi-Agent DB Memory Context:\n" + memories.joinToString("\n") { 
                "-[${it.agentType} on ${it.topic}]: ${it.summary}" 
            }
        } else ""

        val promptCombined = """
            $memoryContext
            
            PDF/Topic context:
            $pdfContext
            
            User message:
            $query
        """.trimIndent()

        val answerText = repository.askGemini(promptCombined, systemInstruction)

        // Structured Extraction using a simple helper response
        val summaryInstruction = """
            Based on the following agent response text, extract a single executive sentence of what action the agent advised, and 2 direct bullet recommendations.
            Format STRICTLY as a JSON with keys:
            "actionSummary": "string",
            "scoreEstimate": 80,
            "suggestions": ["suggestion1", "suggestion2"]
        """.trimIndent()

        val summaryJsonRaw = repository.askGemini(answerText, summaryInstruction)
        var actionSummary = "Analyzed study item."
        var scoreEst = 75
        val suggestionsList = mutableListOf<String>()

        try {
            // strip potential json blocks
            val cleanJson = summaryJsonRaw.replace("```json", "").replace("```", "").trim()
            val json = JSONObject(cleanJson)
            actionSummary = json.optString("actionSummary", "Formulated learning outcomes.")
            scoreEst = json.optInt("scoreEstimate", 75)
            val arr = json.optJSONArray("suggestions")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    suggestionsList.add(arr.getString(i))
                }
            }
        } catch (e: Exception) {
            Log.e("AgentCoordinator", "Summary parsing error, falling back", e)
            suggestionsList.add("Review the primary conceptual foundations.")
        }

        // Save action/summary to Long-Term Agent Shared Memory
        val memoryEntity = AgentMemoryEntity(
            id = UUID.randomUUID().toString(),
            agentType = selectedAgent.name,
            topic = if (query.length > 40) query.take(40) + "..." else query,
            summary = actionSummary,
            timestamp = System.currentTimeMillis()
        )
        repository.saveAgentMemory(memoryEntity)

        return AgentResponse(
            agentType = selectedAgent,
            text = answerText,
            summaryOfAction = actionSummary,
            keyMetrics = mapOf("estimated_mastery" to scoreEst),
            suggestions = suggestionsList
        )
    }

    private fun autoSelectAgent(query: String): AgentType {
        val q = query.lowercase()
        return when {
            q.contains("schedule") || q.contains("plan") || q.contains("timetable") || q.contains("calendar") || q.contains("date") || q.contains("deadline") -> AgentType.PLANNER
            q.contains("test") || q.contains("quiz") || q.contains("exam") || q.contains("score") || q.contains("grade") || q.contains("evaluate") || q.contains("audit") -> AgentType.EXAMINER
            q.contains("career") || q.contains("placement") || q.contains("resume") || q.contains("interview") || q.contains("skill gap") || q.contains("job") -> AgentType.CAREER_COACH
            q.contains("habit") || q.contains("mentor") || q.contains("mindset") || q.contains("improve") || q.contains("focus") || q.contains("motivation") -> AgentType.MENTOR
            else -> AgentType.TEACHER
        }
    }

    // Collaborative workspace sequence
    suspend fun executeCollaborationWorkflow(topicOfStudy: String, pdfContext: String = ""): CollaborativeWorkflowResult {
        val steps = mutableListOf<AgentResponse>()

        // Step 1: Teacher explains
        val teacherResp = processAgentRequest(
            query = "Please teach and explain: $topicOfStudy",
            manualAgent = AgentType.TEACHER,
            pdfContext = pdfContext
        )
        steps.add(teacherResp)

        // Step 2: Examiner tests
        val examinerResp = processAgentRequest(
            query = "Construct a diagnostic review evaluation regarding: $topicOfStudy",
            manualAgent = AgentType.EXAMINER,
            pdfContext = pdfContext
        )
        steps.add(examinerResp)

        // Step 3: Mentor identifies weaknesses
        val mentorResp = processAgentRequest(
            query = "Reflecting on learning diagnostic responses, what visual and mnemonic study workflows do you recommend for $topicOfStudy?",
            manualAgent = AgentType.MENTOR,
            pdfContext = pdfContext
        )
        steps.add(mentorResp)

        // Step 4: Planner schedules revision
        val plannerResp = processAgentRequest(
            query = "Formulate a personalized 5-day study timetable outlining priority items for $topicOfStudy",
            manualAgent = AgentType.PLANNER,
            pdfContext = pdfContext
        )
        steps.add(plannerResp)

        // Step 5: Career Coach analyzes relevance
        val careerResp = processAgentRequest(
            query = "Detail the corporate relevance, research value, and potential technical interview challenges concerning: $topicOfStudy",
            manualAgent = AgentType.CAREER_COACH,
            pdfContext = pdfContext
        )
        steps.add(careerResp)

        // Compile unified intelligence metrics
        val unifiedReport = generateStaticReportFromMemories(steps, topicOfStudy)

        return CollaborativeWorkflowResult(
            topic = topicOfStudy,
            steps = steps,
            report = unifiedReport
        )
    }

    fun generateStaticReportFromMemories(steps: List<AgentResponse>, topic: String): UnifiedStudentReport {
        // Approximate scores dynamically based on the agent reports
        val teacherScore = steps.find { it.agentType == AgentType.TEACHER }?.keyMetrics?.get("estimated_mastery") ?: 75
        val examScore = steps.find { it.agentType == AgentType.EXAMINER }?.keyMetrics?.get("estimated_mastery") ?: 70
        val mentorScore = steps.find { it.agentType == AgentType.MENTOR }?.keyMetrics?.get("estimated_mastery") ?: 80
        val plannerScore = steps.find { it.agentType == AgentType.PLANNER }?.keyMetrics?.get("estimated_mastery") ?: 85
        val careerScore = steps.find { it.agentType == AgentType.CAREER_COACH }?.keyMetrics?.get("estimated_mastery") ?: 75

        val recommendations = steps.flatMap { it.suggestions }.distinct().take(6)
        val weaknesses = listOf(
            "Synthesizing $topic Edge-Cases",
            "Mnemonic Temporal Retention speed",
            "Rapid recall of complex terms under assessment pressure"
        )

        val progress = (teacherScore + examScore + plannerScore) / 3
        val mastery = (teacherScore * 1.1f).coerceAtMost(100f).toInt()
        val retention = (mentorScore * 1.05f).coerceAtMost(100f).toInt()

        return UnifiedStudentReport(
            learningProgress = progress,
            subjectMastery = mastery,
            memoryRetention = retention,
            quizPerformance = examScore,
            vivaReadiness = (examScore * 1.08f).coerceAtMost(100f).toInt(),
            placementReadiness = careerScore,
            learningVelocity = (plannerScore * 0.95f).toInt(),
            knowledgeGrowth = (teacherScore * 1.02f).coerceAtMost(100f).toInt(),
            goalCompletionRate = (plannerScore * 1.03f).coerceAtMost(100f).toInt(),
            agentRecommendations = recommendations,
            weaknessAreas = weaknesses
        )
    }
}
