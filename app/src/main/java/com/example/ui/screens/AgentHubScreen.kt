package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.AgentHubUiState
import com.example.ui.AppViewModel
import com.example.ui.theme.*

@Composable
fun AgentHubScreen(viewModel: AppViewModel) {
    var activeTab by remember { mutableStateOf(0) }
    val agentHubState by viewModel.agentHubUiState.collectAsState()
    val allMemories by viewModel.allAgentMemories.collectAsState()
    val selectedAgent by viewModel.selectedActiveAgent.collectAsState()
    val currentReport by viewModel.unifiedStudentReport.collectAsState()

    var textQuery by remember { mutableStateOf("") }
    var pdfContextText by remember { mutableStateOf("") }
    var collaborationTopic by remember { mutableStateOf("") }

    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .statusBarsPadding()
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Autonomous AI Agents",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoftWhite,
                        modifier = Modifier.testTag("agent_hub_title")
                    )
                    Text(
                        text = "Multi-Agent Educational Intelligence Layer",
                        fontSize = 12.sp,
                        color = VividCyan
                    )
                }

                // Quick clear button
                IconButton(
                    onClick = { viewModel.clearAgentHubMemories() },
                    modifier = Modifier.testTag("clear_memories_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = "Clear Session Memory",
                        tint = ElectricMagenta
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Scrollable Tab bar
            ScrollableTabRow(
                selectedTabIndex = activeTab,
                containerColor = Color.Transparent,
                contentColor = VividCyan,
                edgePadding = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text("Active Agents", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("tab_active_agents")
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = { Text("Collaboration Hub", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("tab_collaboration")
                )
                Tab(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    text = { Text("Unified Report", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("tab_unified_report")
                )
                Tab(
                    selected = activeTab == 3,
                    onClick = { activeTab = 3 },
                    text = { Text("Memory Timeline (${allMemories.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("tab_memory_timeline")
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Content Area based on selected Tab
            Box(modifier = Modifier.weight(1f)) {
                when (activeTab) {
                    0 -> ActiveAgentsTab(
                        viewModel = viewModel,
                        selectedAgent = selectedAgent,
                        agentHubState = agentHubState,
                        queryText = textQuery,
                        onQueryChange = { textQuery = it },
                        pdfContext = pdfContextText,
                        onPdfContextChange = { pdfContextText = it }
                    )
                    1 -> CollaborationTab(
                        viewModel = viewModel,
                        agentHubState = agentHubState,
                        topic = collaborationTopic,
                        onTopicChange = { collaborationTopic = it }
                    )
                    2 -> UnifiedReportTab(
                        currentReport = currentReport,
                        recentMemories = allMemories
                    )
                    3 -> MemoryTimelineTab(
                        memories = allMemories,
                        onClearAll = { viewModel.clearAgentHubMemories() }
                    )
                }
            }
        }
    }
}

// ==================== TAB 1: ACTIVE AGENTS ====================
@Composable
fun ActiveAgentsTab(
    viewModel: AppViewModel,
    selectedAgent: AgentType,
    agentHubState: AgentHubUiState,
    queryText: String,
    onQueryChange: (String) -> Unit,
    pdfContext: String,
    onPdfContextChange: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // Agent Selector Row
        item {
            Text(
                text = "Select Specialized Agent Role",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = SoftWhite
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AgentType.values().forEach { agent ->
                    val isSelected = selectedAgent == agent
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (isSelected) CyberIndigo else DeepSpaceBlue.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) VividCyan else Color.Transparent,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable {
                                viewModel.selectedActiveAgent.value = agent
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("agent_select_${agent.name}")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = agent.iconLabel, fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = agent.displayName,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else SoftWhite.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
        }

        // Agent Definition Banner
        item {
            val description = when (selectedAgent) {
                AgentType.TEACHER -> "Explains complex academic theories, teaches from PDF inputs, simplifies formulas, and creates real-world analogies."
                AgentType.EXAMINER -> "Generates review queries, evaluates responses for errors/biases, conducts mock examinations, and rates topic mastery."
                AgentType.MENTOR -> "Analyzes learning patterns, identifies gaps, provides motivational cues, and guides effective spatial study workflows."
                AgentType.PLANNER -> "Calculates revision paces, automates timetables, tracks deadlines, and predicts chapter completion timelines."
                AgentType.CAREER_COACH -> "Audits core skills, outlines professional roadmaps, evaluates placements potential, and provides interview diagnostic tips."
            }
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = selectedAgent.iconLabel,
                        fontSize = 32.sp,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                    Column {
                        Text(
                            text = "${selectedAgent.displayName} Core Directives",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyberIndigo
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = description,
                            fontSize = 12.sp,
                            color = SoftWhite.copy(alpha = 0.8f),
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        // Inputs
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Query Text Input
                OutlinedTextField(
                    value = queryText,
                    onValueChange = onQueryChange,
                    label = { Text("What would you like assistance with?", color = SoftWhite.copy(alpha = 0.6f)) },
                    placeholder = { Text("e.g. Simplify Backpropagation or schedule my math midterm revision", color = SoftWhite.copy(alpha = 0.4f)) },
                    textStyle = TextStyle(color = SoftWhite, fontSize = 14.sp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .testTag("agent_query_input"),
                    shape = RoundedCornerShape(16.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = DeepSpaceBlue.copy(alpha = 0.4f),
                        unfocusedContainerColor = DeepSpaceBlue.copy(alpha = 0.2f),
                        focusedIndicatorColor = VividCyan,
                        unfocusedIndicatorColor = SoftWhite.copy(alpha = 0.1f)
                    )
                )

                // Optional PDF Context
                OutlinedTextField(
                    value = pdfContext,
                    onValueChange = onPdfContextChange,
                    label = { Text("Optional Context / PDF Syllabus Text", color = SoftWhite.copy(alpha = 0.6f)) },
                    placeholder = { Text("Paste textbook/syllabus extract here to focus agent responses...", color = SoftWhite.copy(alpha = 0.4f)) },
                    textStyle = TextStyle(color = SoftWhite, fontSize = 12.sp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(85.dp)
                        .testTag("agent_pdf_context_input"),
                    shape = RoundedCornerShape(16.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = DeepSpaceBlue.copy(alpha = 0.4f),
                        unfocusedContainerColor = DeepSpaceBlue.copy(alpha = 0.2f),
                        focusedIndicatorColor = CyberIndigo,
                        unfocusedIndicatorColor = SoftWhite.copy(alpha = 0.1f)
                    )
                )

                // Ask Button
                Button(
                    onClick = {
                        viewModel.askAgent(queryText, selectedAgent, pdfContext)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("ask_agent_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberIndigo),
                    enabled = queryText.isNotBlank() && agentHubState !is AgentHubUiState.Thinking
                ) {
                    if (agentHubState is AgentHubUiState.Thinking) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Orchestrating...", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(imageVector = Icons.Default.Send, contentDescription = "Send")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Dispatch Request to ${selectedAgent.displayName}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }

        // Output Status Viewer
        item {
            AnimatedContent(targetState = agentHubState, label = "AgentResponseRenderer") { state ->
                when (state) {
                    is AgentHubUiState.Thinking -> {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(color = VividCyan)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Routing through Master Orchestrator...", color = SoftWhite, fontSize = 13.sp)
                                Text("Analyzing memory parameters & drafting solution...", color = VividCyan, fontSize = 11.sp, textAlign = TextAlign.Center)
                            }
                        }
                    }
                    is AgentHubUiState.MultiAgentInteraction -> {
                        val response = state.response
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Active Agent Response Output",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = SoftWhite
                            )

                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = response.agentType.iconLabel, fontSize = 24.sp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = response.agentType.displayName,
                                            fontWeight = FontWeight.Bold,
                                            color = CyberIndigo,
                                            fontSize = 16.sp
                                        )
                                    }

                                    // Metric Score Badge
                                    val score = response.keyMetrics["estimated_mastery"] ?: 75
                                    Box(
                                        modifier = Modifier
                                            .background(CyberIndigo.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "Topic Fit: $score%",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = VividCyan
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Main Text Response Markdown
                                Text(
                                    text = response.text,
                                    fontSize = 13.sp,
                                    color = SoftWhite,
                                    lineHeight = 20.sp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("agent_response_text")
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Suggestion Box
                                if (response.suggestions.isNotEmpty()) {
                                    Divider(color = LightGlassStroke.copy(alpha = 0.3f))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Action Plan Suggestions:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VividCyan)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    response.suggestions.forEach { suggestion ->
                                        Row(
                                            modifier = Modifier.padding(vertical = 2.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Text("• ", color = ElectricMagenta, fontWeight = FontWeight.Bold)
                                            Text(text = suggestion, fontSize = 11.sp, color = SoftWhite.copy(alpha = 0.9f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                    is AgentHubUiState.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Red.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                                .border(1.dp, Color.Red.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                                .padding(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Error, contentDescription = "Error", tint = Color.Red)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = state.error, color = SoftWhite, fontSize = 12.sp)
                            }
                        }
                    }
                    else -> {
                        // Empty / Idle
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, SoftWhite.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Enter a query above to initiate multi-agent academic workflows.",
                                color = SoftWhite.copy(alpha = 0.5f),
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==================== TAB 2: COLLABORATIVE HUB ====================
@Composable
fun CollaborationTab(
    viewModel: AppViewModel,
    agentHubState: AgentHubUiState,
    topic: String,
    onTopicChange: (String) -> Unit
) {
    var expandedStepIndex by remember { mutableStateOf(-1) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Text(
                text = "Multi-Agent Collaboration Engine",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = SoftWhite
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Provide a topic of study. Five expert agents will automatically compile, audit, evaluate, schedule, and alignment-match your subject into a single cohesive output loop.",
                fontSize = 12.sp,
                color = SoftWhite.copy(alpha = 0.7f),
                lineHeight = 16.sp
            )
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Collaboration Setup",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberIndigo
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = topic,
                    onValueChange = onTopicChange,
                    label = { Text("Core Study Topic Description", color = SoftWhite.copy(alpha = 0.6f)) },
                    placeholder = { Text("e.g. Fluid Dynamics or Advanced Database Sharding Protocols", color = SoftWhite.copy(alpha = 0.4f)) },
                    textStyle = TextStyle(color = SoftWhite, fontSize = 13.sp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("collaboration_topic_input"),
                    shape = RoundedCornerShape(16.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = DeepSpaceBlue.copy(alpha = 0.4f),
                        unfocusedContainerColor = DeepSpaceBlue.copy(alpha = 0.2f),
                        unfocusedIndicatorColor = LightGlassStroke
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { viewModel.triggerCollaborationWorkflow(topic) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("run_collaboration_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberIndigo),
                    shape = RoundedCornerShape(16.dp),
                    enabled = topic.isNotBlank() && agentHubState !is AgentHubUiState.Thinking
                ) {
                    if (agentHubState is AgentHubUiState.Thinking) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Executing Pipeline...", fontSize = 13.sp)
                    } else {
                        Icon(imageVector = Icons.Default.Hub, contentDescription = "Collaborate")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Trigger Collaboration Loop", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        // Progression State Viewer
        item {
            AnimatedContent(targetState = agentHubState, label = "CollaborationTimelineRenderer") { state ->
                when (state) {
                    is AgentHubUiState.Thinking -> {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    "Collaborative Work Pipeline Active",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = SoftWhite
                                )
                                LinearProgressIndicator(
                                    color = VividCyan,
                                    trackColor = DeepSpaceBlue,
                                    modifier = Modifier.fillMaxWidth().height(4.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("✓ [1/5] AI Teacher formulating baseline outline...", fontSize = 11.sp, color = VividCyan)
                                    Text("⟳ [2/5] AI Examiner auditing logical fallacies...", fontSize = 11.sp, color = SoftWhite.copy(alpha = 0.5f))
                                    Text("• [3/5] AI Mentor preparing cognitive memory aids...", fontSize = 11.sp, color = SoftWhite.copy(alpha = 0.5f))
                                    Text("• [4/5] AI Planner scheduling study intervals...", fontSize = 11.sp, color = SoftWhite.copy(alpha = 0.5f))
                                    Text("• [5/5] AI Career Coach matching job boards...", fontSize = 11.sp, color = SoftWhite.copy(alpha = 0.5f))
                                }
                            }
                        }
                    }
                    is AgentHubUiState.CollaborationComplete -> {
                        val result = state.workflow
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Collaboration Loop Completed!",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SoftWhite
                                )
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFF00C853).copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("Status: Finalized", color = Color(0xFF00C853), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Dynamic expand collapse item sequence
                            result.steps.forEachIndexed { index, step ->
                                val isExpanded = expandedStepIndex == index
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(DeepSpaceBlue.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                                        .border(
                                            width = 1.dp,
                                            color = if (isExpanded) CyberIndigo else LightGlassStroke.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clickable {
                                            expandedStepIndex = if (isExpanded) -1 else index
                                        }
                                        .padding(14.dp)
                                        .testTag("collab_step_$index")
                                ) {
                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(text = step.agentType.iconLabel, fontSize = 20.sp)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column {
                                                    Text(
                                                        text = step.agentType.displayName,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp,
                                                        color = SoftWhite
                                                    )
                                                    Text(
                                                        text = "Task: ${step.summaryOfAction}",
                                                        fontSize = 11.sp,
                                                        color = VividCyan,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                            Icon(
                                                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                                contentDescription = "Expand",
                                                tint = SoftWhite
                                            )
                                        }

                                        if (isExpanded) {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Divider(color = LightGlassStroke.copy(alpha = 0.3f))
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Text(
                                                text = step.text,
                                                fontSize = 12.sp,
                                                color = SoftWhite.copy(alpha = 0.9f),
                                                lineHeight = 18.sp
                                            )
                                            if (step.suggestions.isNotEmpty()) {
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text("Suggestions:", fontSize = 11.sp, color = VividCyan, fontWeight = FontWeight.Bold)
                                                step.suggestions.forEach { suggestion ->
                                                    Text("• $suggestion", fontSize = 11.sp, color = SoftWhite.copy(alpha = 0.8f))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> {}
                }
            }
        }
    }
}

// ==================== TAB 3: UNIFIED STUDENT REPORT ====================
@Composable
fun UnifiedReportTab(
    currentReport: UnifiedStudentReport?,
    recentMemories: List<AgentMemoryEntity>
) {
    if (currentReport == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(imageVector = Icons.Default.Analytics, contentDescription = "No report", modifier = Modifier.size(64.dp), tint = SoftWhite.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "No report compiled yet.",
                    color = SoftWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Commit queries inside Active Agents or execute a Collaborative Loop to construct dynamic cognitive metrics.",
                    color = SoftWhite.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item {
                Text(
                    text = "Unified Educational Intelligence Metrics",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = SoftWhite
                )
            }

            // Advanced Analytics Progress meters
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Subject Cognitive Assessments",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberIndigo
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ReportProgressBar("Overall Learning Progress", currentReport.learningProgress, CyberIndigo)
                        ReportProgressBar("Subject Core Mastery", currentReport.subjectMastery, VividCyan)
                        ReportProgressBar("Memory Retention Index", currentReport.memoryRetention, ElectricMagenta)
                        ReportProgressBar("Adaptive Quiz Performance", currentReport.quizPerformance, Color(0xFFFBC02D))
                        ReportProgressBar("Viva Voce Oral Readiness", currentReport.vivaReadiness, Color(0xFF8E24AA))
                        ReportProgressBar("Career Job Readiness Match", currentReport.placementReadiness, Color(0xFF00C853))
                    }
                }
            }

            // Velocity & Growth
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(DeepSpaceBlue.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                            .border(1.dp, LightGlassStroke.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        Column {
                            Text("Learning Velocity", fontSize = 11.sp, color = VividCyan)
                            Text("${currentReport.learningVelocity} pt/hr", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Speed of concepts chunking", fontSize = 10.sp, color = SoftWhite.copy(alpha = 0.6f))
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(DeepSpaceBlue.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                            .border(1.dp, LightGlassStroke.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        Column {
                            Text("Knowledge Growth", fontSize = 11.sp, color = ElectricMagenta)
                            Text("+${currentReport.knowledgeGrowth}% MoM", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Cross-topic conceptual depth", fontSize = 10.sp, color = SoftWhite.copy(alpha = 0.6f))
                        }
                    }
                }
            }

            // STUDY RECOMMENDATIONS LIST
            if (currentReport.agentRecommendations.isNotEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Recommended Actions", tint = Color(0xFF00C853))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Actionable Agent Recommendations",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = SoftWhite
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        currentReport.agentRecommendations.forEach { recommendation ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text("✓ ", color = Color(0xFF00C853), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = recommendation,
                                    fontSize = 12.sp,
                                    color = SoftWhite.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                }
            }

            // DETECTED WEAKNESS AREAS
            if (currentReport.weaknessAreas.isNotEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Warning, contentDescription = "Weak Areas", tint = ElectricMagenta)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Audited Priority Weakness Gaps",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = SoftWhite
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        currentReport.weaknessAreas.forEach { weakness ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(ElectricMagenta, RoundedCornerShape(3.dp))
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = weakness,
                                    fontSize = 12.sp,
                                    color = SoftWhite.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReportProgressBar(label: String, progress: Int, color: Color) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, fontSize = 12.sp, color = SoftWhite.copy(alpha = 0.9f))
            Text(text = "$progress%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = progress / 100f,
            color = color,
            trackColor = DeepSpaceBlue,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}

// ==================== TAB 4: SHARED MEMORY TIMELINE ====================
@Composable
fun MemoryTimelineTab(
    memories: List<AgentMemoryEntity>,
    onClearAll: () -> Unit
) {
    if (memories.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(imageVector = Icons.Default.EventNote, contentDescription = "No memories", modifier = Modifier.size(64.dp), tint = SoftWhite.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Shared Knowledge Memory Blank",
                    color = SoftWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Interact with active agents. Room DB logs agent sessions here directly to retain long-term continuity.",
                    color = SoftWhite.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Long-Term Knowledge Timeline",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = SoftWhite
                )
                TextButton(
                    onClick = onClearAll,
                    modifier = Modifier.testTag("clear_memories_footer")
                ) {
                    Text("Clear All Logs", color = ElectricMagenta, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(memories) { memory ->
                    val type = try { AgentType.valueOf(memory.agentType) } catch(e: Exception) { AgentType.TEACHER }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("memory_item_${memory.id}"),
                        verticalAlignment = Alignment.Top
                    ) {
                        // Left timeline line & indicator
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(CyberIndigo.copy(alpha = 0.15f), RoundedCornerShape(18.dp))
                                    .border(1.dp, VividCyan.copy(alpha = 0.4f), RoundedCornerShape(18.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = type.iconLabel, fontSize = 16.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .height(40.dp)
                                    .background(LightGlassStroke.copy(alpha = 0.2f))
                            )
                        }

                        // Text memory details
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = type.displayName,
                                    fontWeight = FontWeight.Bold,
                                    color = SoftWhite,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = formatTimestamp(memory.timestamp),
                                    fontSize = 10.sp,
                                    color = SoftWhite.copy(alpha = 0.5f)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Topic: ${memory.topic}",
                                fontSize = 12.sp,
                                color = VividCyan,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = memory.summary,
                                fontSize = 12.sp,
                                color = SoftWhite.copy(alpha = 0.85f),
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatTimestamp(timeMs: Long): String {
    val duration = System.currentTimeMillis() - timeMs
    return if (duration < 60_000) {
        "Just now"
    } else {
        val minutes = duration / 60_000
        if (minutes < 60) {
            "$minutes min ago"
        } else {
            val hours = minutes / 60
            "$hours hrs ago"
        }
    }
}
