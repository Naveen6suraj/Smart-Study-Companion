package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppViewModel
import com.example.ui.ChatUiState
import com.example.ui.VivaUiState
import com.example.ui.DoubtUiState
import com.example.ui.AssignmentUiState
import com.example.ui.MindMapUiState
import com.example.ui.theme.*
import com.example.data.ChatMessage

// --- Chat Messages Bubble List Helper ---

@Composable
fun MessageBubble(msg: ChatMessage) {
    val isUser = msg.sender == "USER"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .background(
                    if (isUser) CyberIndigo else GlassSlateCard,
                    RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isUser) 16.dp else 4.dp,
                        bottomEnd = if (isUser) 4.dp else 16.dp
                    )
                )
                .border(
                    width = 1.dp,
                    color = if (isUser) Color.Transparent else LightGlassStroke,
                    shape = RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isUser) 16.dp else 4.dp,
                        bottomEnd = if (isUser) 4.dp else 16.dp
                    )
                )
                .padding(12.dp)
                .widthIn(max = 280.dp)
        ) {
            Column {
                Text(
                    text = if (isUser) "Student Scholar" else "AI Active Companion",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isUser) VividCyan else CyberIndigo,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                MarkdownViewer(text = msg.text)
            }
        }
    }
}

// --- B. AI PDF / Textbook Chat ---

@Composable
fun PdfChatScreen(viewModel: AppViewModel) {
    val chatUiState by viewModel.chatUiState.collectAsState()
    val messages by viewModel.chatMessages.collectAsState(emptyList())
    val docContext by viewModel.docContextText.collectAsState()
    val docSources by viewModel.documentSources.collectAsState()
    val activeDocId by viewModel.activeDocumentId.collectAsState()
    
    var tempMessageText by remember { mutableStateOf("") }
    var pasteContextText by remember { mutableStateOf("") }
    var showBrowseMenu by remember { mutableStateOf(false) }
    
    val sampleDocs = listOf(
        Pair("Computer Networks protocol", "This syllabus module outlines: IP fragmentation models, TCP sliding window, congestion control, BGP routing, UDP checksums, and DNS name resolution mechanics."),
        Pair("USMLE Human Pathology", "Specialized medicine diagnostics study: Atherosclerosis plaques formation, coronary ischemia events, ventricular remodeling after myocardial infarction, and serum enzyme progressions."),
        Pair("GRE Logic analytical", "Advanced quantitative GRE reasoning: Venn diagram logical sets, combinatorics distributions, permutations, hypothesis testing, and analytical syllogisms.")
    )

    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            Text(
                text = "AI Textbook & Syllabus Chat",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = SoftWhite
            )
            Text(
                text = "RAG retrieval chat engine with Gemini",
                fontSize = 12.sp,
                color = VividCyan
            )
            
            Spacer(modifier = Modifier.height(10.dp))

            // Multi-document selector chip row
            Text(
                text = "SELECT RETRIEVAL SOURCE CONTEXT:",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = CyberIndigo
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Global index chip selector
                FilterChip(
                    selected = activeDocId == null,
                    onClick = { viewModel.selectActiveDocument(null, "") },
                    label = { Text("Search All Docs", fontSize = 11.sp, color = if (activeDocId == null) Color.Black else SoftWhite) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = VividCyan,
                        containerColor = Color(0x13FFFFFF)
                    )
                )

                // RAG corpus documents chips
                docSources.forEach { doc ->
                    val isSelected = activeDocId == doc.id
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.selectActiveDocument(doc.id, doc.title) },
                        label = { Text(doc.title.take(20) + (if(doc.title.length > 20) "..." else ""), fontSize = 11.sp, color = if (isSelected) Color.White else SoftWhite) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyberIndigo,
                            containerColor = Color(0x13FFFFFF)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            
            // Document context source panel
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "CURRENT STUDY SOURCE STATUS", fontSize = 11.sp, color = CyberIndigo, fontWeight = FontWeight.Bold)
                        Text(
                            text = docContext.take(100) + if (docContext.length > 100) "..." else "",
                            fontSize = 11.sp,
                            color = SoftWhite.copy(alpha = 0.82f)
                        )
                    }
                    Button(
                        onClick = { showBrowseMenu = !showBrowseMenu },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberIndigo)
                    ) {
                        Text("UPLOAD / NEW", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                
                if (showBrowseMenu) {
                    Divider(color = LightGlassStroke, modifier = Modifier.padding(vertical = 8.dp))
                    Text(text = "SELECT FEED CLIPS FROM SAMPLE ARCHIVES:", fontSize = 11.sp, color = SoftWhite, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        sampleDocs.forEach { doc ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0x13FFFFFF), RoundedCornerShape(8.dp))
                                    .clickable {
                                        viewModel.uploadDocumentSimulation(doc.first, doc.second)
                                        showBrowseMenu = false
                                    }
                                    .padding(8.dp)
                            ) {
                                Column {
                                    Text(text = doc.first, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VividCyan)
                                    Text(text = doc.second, fontSize = 10.sp, color = MediumGray, maxLines = 1)
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "OR PASTE YOUR CUSTOM TEXT SYLLABUS DIRECTLY:", fontSize = 11.sp, color = SoftWhite, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = pasteContextText,
                        onValueChange = { pasteContextText = it },
                        placeholder = { Text("Paste chapter text here...", fontSize = 11.sp, color = MediumGray) },
                        modifier = Modifier.fillMaxWidth().height(80.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberIndigo,
                            unfocusedBorderColor = LightGlassStroke,
                            focusedTextColor = SoftWhite,
                            unfocusedTextColor = SoftWhite
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = {
                            if (pasteContextText.isNotBlank()) {
                                viewModel.uploadDocumentSimulation("Custom Material.txt", pasteContextText)
                                pasteContextText = ""
                                showBrowseMenu = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = VividCyan)
                    ) {
                        Text("APPLY CUSTOM SOURCE", fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Conversation History Console
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color(0x0CFFFFFF), RoundedCornerShape(20.dp))
                    .border(1.dp, LightGlassStroke, RoundedCornerShape(20.dp))
                    .padding(12.dp)
            ) {
                if (messages.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(imageVector = Icons.Default.Chat, contentDescription = "Chat", tint = MediumGray.copy(alpha = 0.5f), modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Conversation history clean.", fontSize = 13.sp, color = MediumGray)
                        Text(text = "Select a course syllabus above and submit your doubt query below.", fontSize = 11.sp, color = MediumGray, textAlign = TextAlign.Center)
                    }
                } else {
                    val scrollState = rememberScrollState()
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(messages) { msg ->
                            MessageBubble(msg = msg)
                        }
                    }
                }
                
                if (chatUiState == ChatUiState.Loading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0x9914192B)),
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = VividCyan, strokeWidth = 2.dp)
                                Text(text = "Gemini computing RAG vectors...", fontSize = 11.sp, color = SoftWhite)
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Text Message entry bar handles submission
            Row(
                modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = tempMessageText,
                    onValueChange = { tempMessageText = it },
                    placeholder = { Text("Ask anything about this document context...", fontSize = 12.sp, color = MediumGray) },
                    modifier = Modifier.weight(1f).testTag("chat_input_field"),
                    maxLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberIndigo,
                        unfocusedBorderColor = LightGlassStroke,
                        focusedTextColor = SoftWhite,
                        unfocusedTextColor = SoftWhite
                    )
                )
                
                IconButton(
                    onClick = {
                        if (tempMessageText.isNotBlank()) {
                            viewModel.sendChatMessage(tempMessageText)
                            tempMessageText = ""
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .background(CyberIndigo, RoundedCornerShape(24.dp)),
                    enabled = tempMessageText.isNotBlank() && chatUiState != ChatUiState.Loading
                ) {
                    Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                }
            }
        }
    }
}

// --- G. AI Oral Exam Viva Voce Practice ---

// --- G. AI Oral Exam Viva Voce Practice ---

@Composable
fun SoundWaveVisualizer(listening: Boolean) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(12.dp)
    ) {
        val count = 8
        for (i in 0 until count) {
            val infiniteTransition = rememberInfiniteTransition(label = "wave")
            val heightScale by infiniteTransition.animateFloat(
                initialValue = 0.2f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 250 + (i * 90),
                        easing = FastOutSlowInEasing
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "waveScale"
            )
            val currentScale = if (listening) heightScale else 0.12f
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height((36.dp * currentScale) + 6.dp)
                    .background(
                        if (listening) VividCyan else CyberIndigo.copy(alpha = 0.4f),
                        RoundedCornerShape(3.dp)
                    )
            )
        }
    }
}

@Composable
fun VivaVoceScreen(viewModel: AppViewModel) {
    val vivaUiState by viewModel.vivaUiState.collectAsState()
    val messages by viewModel.vivaMessages.collectAsState(emptyList())
    val allSessions by viewModel.allVivaSessions.collectAsState()
    val activeSession by viewModel.activeVivaSession.collectAsState()
    val selectedSession by viewModel.selectedVivaSessionDetails.collectAsState()
    val selectedQuestions by viewModel.selectedVivaQuestionsList.collectAsState()

    // Voice / STT feeds
    val liveSpeech by viewModel.liveSpeechText.collectAsState()
    val isListening by viewModel.isMicListening.collectAsState()
    val listenError by viewModel.recErrorMsg.collectAsState()

    // Config states
    val activeMode by viewModel.currentVivaMode.collectAsState()
    val activeSubject by viewModel.currentVivaSubject.collectAsState()
    val activeTopic by viewModel.currentVivaTopic.collectAsState()
    val activeQuestionText by viewModel.activeVivaQuestionText.collectAsState()
    val turnIndex by viewModel.currentTurnIndex.collectAsState()

    // Evaluation scores
    val liveConfidence by viewModel.realTimeConfidence.collectAsState()
    val liveClarity by viewModel.realTimeClarity.collectAsState()
    val liveDepth by viewModel.realTimeDepth.collectAsState()
    val liveEvaluationValue by viewModel.vivaTurnEvaluation.collectAsState()
    val isContradiction by viewModel.isContradictionDetected.collectAsState()
    val contradictionNote by viewModel.contradictionNote.collectAsState()
    val weakAreasList by viewModel.feedbackWeakAreas.collectAsState()
    val revisionTopicsValue by viewModel.feedbackRevisionTopics.collectAsState()

    var customSubjectInput by remember { mutableStateOf("") }
    var customTopicInput by remember { mutableStateOf("") }
    var interactiveUserText by remember { mutableStateOf("") }
    var expandedModeSelector by remember { mutableStateOf(false) }

    val vivaModes = listOf(
        "Subject Viva",
        "Technical Interview",
        "HR Interview",
        "Placement Preparation",
        "Rapid Fire Round",
        "Project Defense Mode"
    )

    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // Header Arena
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "AI Viva Coach",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoftWhite
                    )
                    Text(
                        text = "Real-time Voice Assessors Engine",
                        fontSize = 11.sp,
                        color = VividCyan,
                        fontWeight = FontWeight.Medium
                    )
                }
                if (vivaUiState != VivaUiState.Idle) {
                    IconButton(
                        onClick = { viewModel.clearVivaSession() },
                        modifier = Modifier
                            .background(LightGlassStroke.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                    ) {
                        Icon(imageVector = Icons.Default.Home, contentDescription = "HomeHub", tint = SoftWhite)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (vivaUiState) {
                // 1. HOME SCREEN / SETUP CONFIGURE CONFIG
                VivaUiState.Idle -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            GlassCard {
                                Text(
                                    text = "START AN INTENSE MULTIMODAL ORAL EXAM",
                                    fontSize = 11.sp,
                                    color = VividCyan,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(12.dp))

                                // Mode selection
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = { expandedModeSelector = true },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftWhite),
                                        border = BorderStroke(1.dp, LightGlassStroke)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Icon(imageVector = Icons.Default.WorkspacePremium, contentDescription = "Mode", tint = VividCyan)
                                                Text(activeMode, fontWeight = FontWeight.SemiBold)
                                            }
                                            Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Select")
                                        }
                                    }
                                    DropdownMenu(
                                        expanded = expandedModeSelector,
                                        onDismissRequest = { expandedModeSelector = false },
                                        modifier = Modifier.background(DeepSpaceBlue)
                                    ) {
                                        vivaModes.forEach { mode ->
                                            DropdownMenuItem(
                                                text = { Text(mode, color = SoftWhite) },
                                                onClick = {
                                                    viewModel.currentVivaMode.value = mode
                                                    expandedModeSelector = false
                                                }
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Subject input
                                OutlinedTextField(
                                    value = customSubjectInput,
                                    onValueChange = { customSubjectInput = it },
                                    label = { Text("Engineering/Technical Subject", color = MediumGray, fontSize = 12.sp) },
                                    placeholder = { Text("e.g. Distributed Databases, Immunology", fontSize = 11.sp) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = VividCyan,
                                        unfocusedBorderColor = LightGlassStroke,
                                        focusedTextColor = SoftWhite,
                                        unfocusedTextColor = SoftWhite
                                    )
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                // Topic input
                                OutlinedTextField(
                                    value = customTopicInput,
                                    onValueChange = { customTopicInput = it },
                                    label = { Text("Topic Area Focus (Project Defense drills available)", color = MediumGray, fontSize = 12.sp) },
                                    placeholder = { Text("e.g. BM25 Search Engine, SM-2 Learning System Complexity", fontSize = 11.sp) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = VividCyan,
                                        unfocusedBorderColor = LightGlassStroke,
                                        focusedTextColor = SoftWhite,
                                        unfocusedTextColor = SoftWhite
                                    )
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                // Launch assessment
                                Button(
                                    onClick = {
                                        viewModel.beginVivaSession(
                                            mode = activeMode,
                                            subject = customSubjectInput,
                                            topic = customTopicInput
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberIndigo),
                                    enabled = customSubjectInput.isNotBlank() && customTopicInput.isNotBlank()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.SettingsVoice, contentDescription = "Start", modifier = Modifier.size(18.dp))
                                        Text("BEGIN ORAL ASSESSMENT", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Carrier discovery button
                                OutlinedButton(
                                    onClick = { viewModel.setVivaUiState(VivaUiState.CareerPrep) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = VividCyan),
                                    border = BorderStroke(1.dp, VividCyan.copy(alpha = 0.5f))
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(imageVector = Icons.Default.TrendingUp, contentDescription = "Career", modifier = Modifier.size(16.dp))
                                        Text("AI PLACEMENT ROADMAPS & CAREER PREPA", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // Project Defense Mode highlight
                        item {
                            GlassCard {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Shield, contentDescription = "Defense", tint = VividCyan)
                                    Text("Special: Project Defense Mode", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Ready to defend your Smart Study Architecture? The examiner challenges you on: RAG retrieval layer pipelines, BM25 retrieval, SM-2 repetition parameters, quiz database indexing, notes formulation, and analytical telemetry. Ideal for engineers preparing for academic panel validations.",
                                    fontSize = 11.sp,
                                    color = MediumGray
                                )
                            }
                        }

                        // Recent assessment history
                        item {
                            Text("Recent Oral Examinations History", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SoftWhite, modifier = Modifier.padding(top = 8.dp))
                        }

                        if (allSessions.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("No previous oral examination history recorded.", color = MediumGray, fontSize = 12.sp)
                                }
                            }
                        } else {
                            items(allSessions) { session ->
                                GlassCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.loadHistoricalSession(session.id) }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(session.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Text("Mode: ${session.vivaMode}", fontSize = 10.sp, color = VividCyan)
                                                Text("Duration: ${session.duration}s", fontSize = 10.sp, color = MediumGray)
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .background(CyberIndigo.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                                                .border(1.dp, CyberIndigo, RoundedCornerShape(10.dp))
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text("${session.overallScore}%", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VividCyan)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. VOICE SESSION SCREEN (ACTIVE VIVA PROCESSOR)
                VivaUiState.Active, VivaUiState.Thinking -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Progress bar / Turn count
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Question $turnIndex of 5",
                                color = VividCyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            LinearProgressIndicator(
                                progress = { turnIndex / 5.0f },
                                modifier = Modifier
                                        .width(120.dp)
                                        .height(6.dp),
                                color = VividCyan,
                                trackColor = LightGlassStroke
                            )
                        }

                        // Professor question card
                        GlassCard(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(imageVector = Icons.Default.School, contentDescription = "Prof", tint = VividCyan)
                                Text("AI EXAMINER PROFESSOR", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = activeQuestionText.ifEmpty { "Let us begin. Tell me about your specialized subject matter." },
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = SoftWhite,
                                lineHeight = 22.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { viewModel.triggerVoiceTtsSpeak(activeQuestionText) },
                                    modifier = Modifier.background(CyberIndigo.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                ) {
                                    Icon(imageVector = Icons.Default.VolumeUp, contentDescription = "Repeat", tint = SoftWhite)
                                }
                                Text("Tap to play audio query", fontSize = 11.sp, color = MediumGray)
                            }
                        }

                        // Sound wave and MIC activator
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                SoundWaveVisualizer(listening = isListening)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (isListening) "Mic capturing voice triggers... speak now" else "Mic idle. Press Tap to Speak",
                                    fontSize = 11.sp,
                                    color = if (isListening) VividCyan else MediumGray
                                )
                            }
                        }

                        // Live STT transcription display
                        OutlinedTextField(
                            value = interactiveUserText.ifEmpty { liveSpeech },
                            onValueChange = {
                                interactiveUserText = it
                                viewModel.liveSpeechText.value = it
                            },
                            placeholder = { Text("Captured verbal transcript shows here. You can also edit/type directly...", fontSize = 12.sp, color = MediumGray) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberIndigo,
                                unfocusedBorderColor = LightGlassStroke,
                                focusedTextColor = SoftWhite,
                                unfocusedTextColor = SoftWhite
                            )
                        )

                        if (listenError != null) {
                            Text(
                                text = "STT Alert: $listenError",
                                color = Color.Red,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        // Control Buttons panel
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Mic Toggle button
                            Button(
                                onClick = {
                                    if (isListening) {
                                        viewModel.stopListeningToVoice()
                                    } else {
                                        viewModel.startListeningToVoice()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isListening) Color.Red else CyberIndigo
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isListening) Icons.Default.MicNone else Icons.Default.Mic,
                                        contentDescription = "Mic"
                                    )
                                    Text(if (isListening) "STOP MIC" else "TAP TO SPEAK")
                                }
                            }

                            // Submit answer button
                            Button(
                                onClick = {
                                    val finalAns = interactiveUserText.ifEmpty { liveSpeech }
                                    if (finalAns.isNotBlank()) {
                                        viewModel.submitVivaSpeechAnswer(finalAns)
                                        interactiveUserText = ""
                                        viewModel.liveSpeechText.value = ""
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = VividCyan),
                                enabled = (interactiveUserText.isNotBlank() || liveSpeech.isNotBlank()) && vivaUiState != VivaUiState.Thinking
                            ) {
                                if (vivaUiState == VivaUiState.Thinking) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = DeepSpaceBlue, strokeWidth = 2.dp)
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Check, contentDescription = "Submit", tint = DeepSpaceBlue)
                                        Text("SUBMIT REPLY", color = DeepSpaceBlue, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. RESULTS SCREEN / DETAILED SCORECARD
                VivaUiState.ResultsScreen -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            GlassCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Assessment Final Scorecard", fontSize = 11.sp, color = VividCyan, fontWeight = FontWeight.Bold)
                                        Text(selectedSession?.title ?: "Oral assessment", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .background(VividCyan.copy(alpha = 0.1f), RoundedCornerShape(32.dp))
                                            .border(2.dp, VividCyan, RoundedCornerShape(32.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "${selectedSession?.overallScore ?: 0}%",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = VividCyan
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Real-time trend score calculations
                                Text("Aggregate Confidence Trends", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                                Spacer(modifier = Modifier.height(8.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Column {
                                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                            Text("Speaking Confidence Status", fontSize = 11.sp, color = MediumGray)
                                            Text("${selectedSession?.confidenceScore ?: 0}%", fontSize = 11.sp, color = SoftWhite)
                                        }
                                        LinearProgressIndicator(
                                            progress = { (selectedSession?.confidenceScore ?: 0) / 100f },
                                            modifier = Modifier.fillMaxWidth().height(4.dp),
                                            color = VividCyan,
                                            trackColor = LightGlassStroke
                                        )
                                    }
                                    Column {
                                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                            Text("Communication Depth / Clarity", fontSize = 11.sp, color = MediumGray)
                                            Text("${selectedSession?.communicationScore ?: 0}%", fontSize = 11.sp, color = SoftWhite)
                                        }
                                        LinearProgressIndicator(
                                            progress = { (selectedSession?.communicationScore ?: 0) / 100f },
                                            modifier = Modifier.fillMaxWidth().height(4.dp),
                                            color = CyberIndigo,
                                            trackColor = LightGlassStroke
                                        )
                                    }
                                    Column {
                                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                            Text("Interview Technical depth", fontSize = 11.sp, color = MediumGray)
                                            Text("${selectedSession?.technicalScore ?: 0}%", fontSize = 11.sp, color = SoftWhite)
                                        }
                                        LinearProgressIndicator(
                                            progress = { (selectedSession?.technicalScore ?: 0) / 100f },
                                            modifier = Modifier.fillMaxWidth().height(4.dp),
                                            color = VividCyan,
                                            trackColor = LightGlassStroke
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Status badges calculations
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val ready = (selectedSession?.overallScore ?: 0) >= 80
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                if (ready) Color.Green.copy(alpha = 0.1f) else Color.Yellow.copy(alpha = 0.1f),
                                                RoundedCornerShape(8.dp)
                                            )
                                            .border(1.dp, if (ready) Color.Green else Color.Yellow, RoundedCornerShape(8.dp))
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = if (ready) "Placement Ready ✅" else "Needs Core Revision ⚠️",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (ready) Color.Green else Color.Yellow
                                        )
                                    }
                                    Text("Subject Mastery: ${(selectedSession?.overallScore ?: 0) + 5}%", fontSize = 11.sp, color = SoftWhite)
                                }
                            }
                        }

                        // Gamification badges award section
                        item {
                            GlassCard {
                                Text("Gamification Milestones & Earned Badges", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val overall = selectedSession?.overallScore ?: 0
                                    if (overall >= 90) {
                                        BadgeWidget(title = "Placement Ready", icon = Icons.Default.WorkspacePremium, color = VividCyan)
                                        BadgeWidget(title = "Viva Master", icon = Icons.Default.EmojiEvents, color = Color.Yellow)
                                    } else if (overall >= 80) {
                                        BadgeWidget(title = "Interview Expert", icon = Icons.Default.Timeline, color = CyberIndigo)
                                        BadgeWidget(title = "Communication Champion", icon = Icons.Default.Campaign, color = Color.Green)
                                    } else {
                                        BadgeWidget(title = "Session Completer", icon = Icons.Default.CheckCircle, color = MediumGray)
                                    }
                                }
                            }
                        }

                        item {
                            Text("Full Question-by-Question Diagnostic Details", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                        }

                        if (selectedQuestions.isEmpty()) {
                            item {
                                Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                    Text("No individual questions logs cached.", color = MediumGray, fontSize = 12.sp)
                                }
                            }
                        } else {
                            items(selectedQuestions) { q ->
                                GlassCard {
                                    Text("Q: ${q.question}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("Your Answer: ${q.answer}", fontSize = 12.sp, color = MediumGray)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Text("Score: ${q.score}%", fontSize = 11.sp, color = VividCyan, fontWeight = FontWeight.Bold)
                                        Text(q.citation, fontSize = 10.sp, color = MediumGray)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Examiner critique: ${q.feedback}", fontSize = 11.sp, color = SoftWhite)
                                }
                            }
                        }

                        // Screen shifting actions
                        item {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { viewModel.setVivaUiState(VivaUiState.FeedbackScreen) },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberIndigo)
                                ) {
                                    Text("AI EXAMINER FEEDBACK", fontSize = 12.sp)
                                }
                                Button(
                                    onClick = { viewModel.clearVivaSession() },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = VividCyan)
                                ) {
                                    Text("NEW VIVA SESSION", color = DeepSpaceBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // 4. DETAILED AI FEEDBACK SCREEN
                VivaUiState.FeedbackScreen -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Text("Detailed Constructive Examiner Feedback", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                        }

                        item {
                            GlassCard {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.DoneOutline, contentDescription = "Strong", tint = Color.Green)
                                    Text("Demonstrated Strong Concepts Areas", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Your response successfully established key fundamentals regarding '${selectedSession?.topic ?: "the topics"}'. You utilized appropriate academic subject jargon, displayed robust system logic, and maintained reliable communication flow.",
                                    fontSize = 12.sp,
                                    color = SoftWhite
                                )
                            }
                        }

                        item {
                            GlassCard {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Warning, contentDescription = "Weakness", tint = Color.Yellow)
                                    Text("Identified Weak Areas & Omissions", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                if (weakAreasList.isEmpty()) {
                                    Text(
                                        text = "- Exact core parameters depth missed during adaptive testing turns.\n- System structure definition was somewhat incomplete in early follow-ups.",
                                        fontSize = 12.sp,
                                        color = SoftWhite
                                    )
                                } else {
                                    weakAreasList.forEach { pt ->
                                        Text("- $pt", fontSize = 12.sp, color = SoftWhite, modifier = Modifier.padding(vertical = 2.dp))
                                    }
                                }
                            }
                        }

                        item {
                            GlassCard {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Bookmark, contentDescription = "Revision", tint = VividCyan)
                                    Text("Recommended Revision & Recovery Topics", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = revisionTopicsValue,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VividCyan
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "To recover from these omissions, we recommend accessing the 'Notes Generator' using category 'Revision' to instantly produce a specialized cheat sheet focusing entirely on these weak segments.",
                                    fontSize = 11.sp,
                                    color = MediumGray
                                )
                            }
                        }

                        // Digital Examiner contradiction logs if any
                        if (isContradiction || contradictionNote.isNotEmpty()) {
                            item {
                                GlassCard {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Default.Gavel, contentDescription = "Logic", tint = Color.Red)
                                        Text("Logical Consistency Challenges", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "The Digital Examiner monitored contradiction patterns and raised logical consistency challenges during testing. Contradiction Flag: true\nDetails: ${contradictionNote.ifEmpty { "Inconsistent technical specifications mentioned across follow-up steps." }}",
                                        fontSize = 12.sp,
                                        color = SoftWhite
                                    )
                                }
                            }
                        }

                        item {
                            Button(
                                onClick = { viewModel.setVivaUiState(VivaUiState.ResultsScreen) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = CyberIndigo)
                            ) {
                                Text("BACK TO SCORECARD")
                            }
                        }
                    }
                }

                // 5. CAREER READINESS DISCOVERY SCREEN
                VivaUiState.CareerPrep -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Text("AI Career Placement Readiness Guide", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                        }

                        item {
                            GlassCard {
                                Text("Interactive Placement Roadmap", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                                Spacer(modifier = Modifier.height(10.dp))
                                CareerRoadmapStep(stepNo = 1, title = "System Foundations & Data Structure Drills", duration = "Week 1-2", completed = true)
                                CareerRoadmapStep(stepNo = 2, title = "RAG Architectural Modeling & BM25 Code Integrations", duration = "Week 3", completed = false)
                                CareerRoadmapStep(stepNo = 3, title = "Spaced Repetition SM-2 Complexity Optimization", duration = "Week 4", completed = false)
                                CareerRoadmapStep(stepNo = 4, title = "Live Virtual Board Mock Panel Placements", duration = "Week 5", completed = false)
                            }
                        }

                        item {
                            GlassCard {
                                Text("Skill Gap Analysis Diagnostics", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text("Algorithms / Core Structures", fontSize = 11.sp, color = MediumGray)
                                    Text("High Skill", fontSize = 11.sp, color = Color.Green, fontWeight = FontWeight.Bold)
                                }
                                LinearProgressIndicator(progress = { 0.85f }, modifier = Modifier.fillMaxWidth().height(4.dp), color = Color.Green, trackColor = LightGlassStroke)

                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text("System Integration / REST API", fontSize = 11.sp, color = MediumGray)
                                    Text("Moderate Skill", fontSize = 11.sp, color = Color.Yellow, fontWeight = FontWeight.Bold)
                                }
                                LinearProgressIndicator(progress = { 0.60f }, modifier = Modifier.fillMaxWidth().height(4.dp), color = Color.Yellow, trackColor = LightGlassStroke)

                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text("Oral Placement Readiness", fontSize = 11.sp, color = MediumGray)
                                    Text("Excellent (Avg Score ${if (allSessions.isNotEmpty()) allSessions[0].overallScore else 80}%)", fontSize = 11.sp, color = VividCyan, fontWeight = FontWeight.Bold)
                                }
                                LinearProgressIndicator(progress = { if (allSessions.isNotEmpty()) allSessions[0].overallScore/100f else 0.80f }, modifier = Modifier.fillMaxWidth().height(4.dp), color = VividCyan, trackColor = LightGlassStroke)
                            }
                        }

                        item {
                            GlassCard {
                                Text("Portfolio Resume Optimizations Hints", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "- Boldly list RAG Architecture integration achievements.\n- Highlight the SM-2 learning system database schemas in your personal engineering repository projects.\n- Express detailed oral communication effectiveness benchmarks generated by the Smart Study Assessor.",
                                    fontSize = 12.sp,
                                    color = SoftWhite
                                )
                            }
                        }

                        item {
                            Button(
                                onClick = { viewModel.setVivaUiState(VivaUiState.Idle) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = CyberIndigo)
                            ) {
                                Text("RETURN TO ASSESSMENT CONFI")
                            }
                        }
                    }
                }
                is VivaUiState.Error -> {
                    val errorState = vivaUiState as VivaUiState.Error
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Assessment Error", color = Color.Red, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(errorState.error, color = SoftWhite, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { viewModel.clearVivaSession() }) {
                                Text("Reset")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BadgeWidget(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color) {
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
            .border(1.dp, color, RoundedCornerShape(8.dp))
            .padding(6.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = icon, contentDescription = title, tint = color, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.height(2.dp))
            Text(title, fontSize = 8.sp, color = SoftWhite, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun CareerRoadmapStep(stepNo: Int, title: String, duration: String, completed: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(if (completed) Color.Green.copy(alpha = 0.2f) else CyberIndigo.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                .border(1.dp, if (completed) Color.Green else CyberIndigo, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(stepNo.toString(), fontSize = 10.sp, color = SoftWhite, fontWeight = FontWeight.Bold)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 12.sp, color = SoftWhite, fontWeight = FontWeight.SemiBold)
            Text(duration, fontSize = 10.sp, color = MediumGray)
        }
        if (completed) {
            Icon(imageVector = Icons.Default.Check, contentDescription = "Done", tint = Color.Green, modifier = Modifier.size(14.dp))
        }
    }
}

// --- J. AI Doubt Solver visual section ---

@Composable
fun DoubtSolverScreen(viewModel: AppViewModel) {
    val state by viewModel.doubtUiState.collectAsState()
    var queryText by remember { mutableStateOf("") }
    var selectedGraphicFile by remember { mutableStateOf<String?>(null) }
    
    val attachmentOptions = listOf(
        "circuits_board_logical.png",
        "human_renal_nephron.jpg",
        "organic_carbon_chain.png"
    )

    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "AI Visual Doubt Solver",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = SoftWhite
                )
                if (state !is DoubtUiState.Idle) {
                    IconButton(onClick = { viewModel.resetDoubtSolver() }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Back", tint = SoftWhite)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            when (val s = state) {
                is DoubtUiState.Solved -> {
                    GlassCard(modifier = Modifier.weight(1f)) {
                        Text(text = "DOUBT RESOLUTION DETAILS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VividCyan)
                        Divider(color = LightGlassStroke, modifier = Modifier.padding(vertical = 10.dp))
                        
                        Box(modifier = Modifier.verticalScroll(rememberScrollState())) {
                            MarkdownViewer(text = s.solutionMarkdown)
                        }
                    }
                }
                
                is DoubtUiState.Thinking -> {
                    Column(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = CyberIndigo)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(text = "Gemini Vision processing schematic attachments...", color = SoftWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(text = "Calculating mathematical steps & terminology mappings...", color = MediumGray, fontSize = 11.sp)
                    }
                }
                
                else -> {
                    // Doubt formulation panel
                    GlassCard {
                        Text(text = "SUBMIT TEXT OR SCREENSHOT SCHEMATIC", fontSize = 11.sp, color = VividCyan, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        OutlinedTextField(
                            value = queryText,
                            onValueChange = { queryText = it },
                            placeholder = { Text("What is your specific question? Formulate step parameters carefully.", fontSize = 12.sp, color = MediumGray) },
                            modifier = Modifier.fillMaxWidth().height(100.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberIndigo,
                                unfocusedBorderColor = LightGlassStroke,
                                focusedTextColor = SoftWhite,
                                unfocusedTextColor = SoftWhite
                            )
                        )
                        
                        Spacer(modifier = Modifier.height(14.dp))
                        
                        Text(text = "ATTACH SIMULATED SCREENSHOT (GEMINI VISION ROUTE)", fontSize = 11.sp, color = SoftWhite, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            attachmentOptions.forEach { opt ->
                                val isSel = selectedGraphicFile == opt
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(if (isSel) CyberIndigo else Color(0x1F223150), RoundedCornerShape(10.dp))
                                        .clickable { selectedGraphicFile = if (isSel) null else opt }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(imageVector = Icons.Default.Image, contentDescription = "Img", tint = if (isSel) Color.White else MediumGray, modifier = Modifier.size(16.dp))
                                        Text(text = opt.take(12), fontSize = 9.sp, color = if (isSel) Color.White else SoftWhite)
                                    }
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Button(
                            onClick = { viewModel.solveDoubt(queryText, selectedGraphicFile) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberIndigo),
                            enabled = queryText.isNotBlank()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "Query", modifier = Modifier.size(16.dp))
                                Text("SOLVE DOUBT WITH GEMINI", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    GlassCard {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "Model", tint = VividCyan)
                            Column {
                                Text(text = "Gemini Flash Visual Core", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                                Text(text = "Capable of resolving physics diagrams, biochemistry cellular schematics, carbon structures, and complex logic venn gates instantly.", fontSize = 11.sp, color = MediumGray)
                            }
                        }
                    }
                }
            }
        }
    }
}
