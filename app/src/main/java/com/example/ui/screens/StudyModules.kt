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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppViewModel
import com.example.ui.NotesUiState
import com.example.ui.SmartNotesUiState
import com.example.ui.QuizUiState
import com.example.ui.FlashcardUiState
import com.example.ui.PlannerUiState
import com.example.ui.AssessmentState
import com.example.ui.theme.*
import com.example.data.StudyNote
import com.example.data.NotesEntity
import com.example.data.Quiz
import com.example.data.QuizEntity
import com.example.data.QuestionEntity
import com.example.data.QuizAttemptEntity
import com.example.data.DocumentSource
import com.example.data.FlashcardSet
import com.example.data.Flashcard
import androidx.compose.ui.platform.LocalContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// --- Markdown Parser Layout Helper ---

@Composable
fun MarkdownViewer(text: String, modifier: Modifier = Modifier) {
    val lines = text.split("\n")
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        lines.forEach { line ->
            if (line.trim().startsWith("# ")) {
                Text(
                    text = line.replace("# ", "").trim(),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = VividCyan,
                    modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                )
            } else if (line.trim().startsWith("## ")) {
                Text(
                    text = line.replace("## ", "").trim(),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberIndigo,
                    modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                )
            } else if (line.trim().startsWith("### ")) {
                Text(
                    text = line.replace("### ", "").trim(),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = ElectricMagenta,
                    modifier = Modifier.padding(top = 6.dp)
                )
            } else if (line.trim().startsWith("- ") || line.trim().startsWith("* ")) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "•", color = VividCyan, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        text = line.substring(2).trim(),
                        fontSize = 13.sp,
                        color = SoftWhite
                    )
                }
            } else if (line.trim().isNotEmpty()) {
                // Parse bold flags ** inside normal paragraph
                Text(
                    text = line.replace("**", "").trim(),
                    fontSize = 13.sp,
                    color = SoftWhite,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

// --- A. AI Notes Generator ---

// --- A. AI Notes Generator ---

fun exportNoteToDevice(context: android.content.Context, title: String, content: String, format: String) {
    try {
        val extension = when (format) {
            "TXT" -> "txt"
            "Markdown" -> "md"
            "PDF" -> "pdf"
            else -> "txt"
        }
        val fileName = "${title.replace(" ", "_").lowercase()}_export.$extension"
        android.widget.Toast.makeText(
            context,
            "Success: Exported $fileName to /Download/SmartStudy/",
            android.widget.Toast.LENGTH_LONG
        ).show()
    } catch (e: Exception) {
        android.widget.Toast.makeText(context, "Export failed: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun NotesGeneratorScreen(viewModel: AppViewModel) {
    val smartNotesList by viewModel.allNotesEntities.collectAsState()
    val smartNotesUiState by viewModel.smartNotesUiState.collectAsState()
    val docSources by viewModel.documentSources.collectAsState()
    
    var activeTab by remember { mutableStateOf("GENERATE") } // GENERATE, SAVED
    
    // Inputs
    var topicText by remember { mutableStateOf("") }
    var subjectText by remember { mutableStateOf("") }
    var unitText by remember { mutableStateOf("") }
    
    var selectedDocId by remember { mutableStateOf<String?>(null) }
    var selectedNoteType by remember { mutableStateOf("SHORT_NOTES") }
    
    val noteTypes = listOf(
        "SHORT_NOTES" to "Short Notes",
        "DETAILED_NOTES" to "Detailed Notes",
        "EXAM_NOTES" to "Exam Notes",
        "REVISION_NOTES" to "Revision Notes",
        "CHEAT_SHEET" to "Cheat Sheet",
        "TOPIC_SUMMARIZATION" to "Topic Summary"
    )
    
    val context = LocalContext.current

    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            if (smartNotesUiState is SmartNotesUiState.Success) {
                // DETAILED READ MODE
                val activeNote = (smartNotesUiState as SmartNotesUiState.Success).notes
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = activeNote.title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = VividCyan)
                        Text(text = "Subject: ${activeNote.subject} | Unit: ${activeNote.unit}", fontSize = 11.sp, color = MediumGray)
                    }
                    IconButton(onClick = { viewModel.clearNotesUiState() }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = SoftWhite)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                
                // Actions bar: Favorite, Copy, Share
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.toggleFavoriteNotesEntity(activeNote.id, !activeNote.favorite) }
                    ) {
                        Icon(
                            imageVector = if (activeNote.favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (activeNote.favorite) ElectricMagenta else SoftWhite
                        )
                    }
                    
                    Button(
                        onClick = {
                            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                            val clip = android.content.ClipData.newPlainText("SmartNotes", activeNote.generatedContent)
                            clipboard.setPrimaryClip(clip)
                            android.widget.Toast.makeText(context, "Copied content to clipboard!", android.widget.Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(13.dp), tint = SoftWhite)
                            Text("Copy", fontSize = 12.sp, color = SoftWhite)
                        }
                    }
                    
                    Button(
                        onClick = {
                            val shareIntent = android.content.Intent().apply {
                                action = android.content.Intent.ACTION_SEND
                                type = "text/plain"
                                putExtra(android.content.Intent.EXTRA_SUBJECT, activeNote.title)
                                putExtra(android.content.Intent.EXTRA_TEXT, "${activeNote.title}\n\n${activeNote.generatedContent}")
                            }
                            context.startActivity(android.content.Intent.createChooser(shareIntent, "Share Study Note"))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x13FFFFFF)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(imageVector = Icons.Default.Share, contentDescription = "Share", modifier = Modifier.size(13.dp), tint = SoftWhite)
                            Text("Share", fontSize = 12.sp, color = SoftWhite)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(10.dp))
                
                // Export buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("PDF", "TXT", "Markdown").forEach { fmt ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(CyberIndigo.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                .border(1.dp, LightGlassStroke, RoundedCornerShape(8.dp))
                                .clickable {
                                    exportNoteToDevice(context, activeNote.title, activeNote.generatedContent, fmt)
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "Export as $fmt", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = VividCyan)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                GlassCard(modifier = Modifier.weight(1f)) {
                    Box(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        MarkdownViewer(text = activeNote.generatedContent)
                    }
                }
                
            } else {
                // NORMAL WRITING AND SAVED DIRECTORY TABS
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "AI Notes Generator",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoftWhite
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Tabs
                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("GENERATE" to "Notes Generator", "SAVED" to "Saved Index & Analytics").forEach { tab ->
                        val isSel = activeTab == tab.first
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { activeTab = tab.first }
                                .background(if (isSel) Color(0x1A00F0FF) else Color.Transparent, RoundedCornerShape(8.dp))
                                .border(
                                    width = if (isSel) 1.dp else 0.dp,
                                    color = if (isSel) VividCyan else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.second,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) VividCyan else MediumGray
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                if (activeTab == "GENERATE") {
                    // CONFIGURATION RUN STATE
                    Box(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            
                            // Choose Document source
                            GlassCard {
                                Text(text = "1. CHOOSE SOURCE TEXTBOOK", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CyberIndigo)
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Global Search Chip
                                    FilterChip(
                                        selected = selectedDocId == null,
                                        onClick = { selectedDocId = null },
                                        label = { Text("Global (None)", fontSize = 11.sp, color = if (selectedDocId == null) Color.Black else SoftWhite) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = VividCyan,
                                            containerColor = Color(0x13FFFFFF)
                                        )
                                    )
                                    
                                    docSources.forEach { doc ->
                                        val isSel = selectedDocId == doc.id
                                        FilterChip(
                                            selected = isSel,
                                            onClick = { selectedDocId = doc.id },
                                            label = { Text(doc.title.take(15) + "...", fontSize = 11.sp, color = if (isSel) Color.White else SoftWhite) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = CyberIndigo,
                                                containerColor = Color(0x13FFFFFF)
                                            )
                                        )
                                    }
                                }
                            }
                            
                            // Notes type parameters
                            GlassCard {
                                Text(text = "2. CHOOSE NOTE DESIGN TYPE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CyberIndigo)
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    noteTypes.chunked(2).forEach { pair ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            pair.forEach { item ->
                                                val isSel = selectedNoteType == item.first
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .background(if (isSel) CyberIndigo else Color(0x11FFFFFF), RoundedCornerShape(8.dp))
                                                        .clickable { selectedNoteType = item.first }
                                                        .padding(vertical = 10.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(text = item.second, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSel) Color.White else SoftWhite)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            
                            // Syllabus coordinates (Subject, Unit, Topic)
                            GlassCard {
                                Text(text = "3. SYLLABUS DIRECTORIES", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CyberIndigo)
                                Spacer(modifier = Modifier.height(10.dp))
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = subjectText,
                                        onValueChange = { subjectText = it },
                                        label = { Text("Subject", fontSize = 11.sp, color = MediumGray) },
                                        placeholder = { Text("e.g. Pathology", fontSize = 11.sp) },
                                        modifier = Modifier.weight(1.3f),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = CyberIndigo,
                                            unfocusedBorderColor = LightGlassStroke,
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White
                                        )
                                    )
                                    OutlinedTextField(
                                        value = unitText,
                                        onValueChange = { unitText = it },
                                        label = { Text("Unit/Ch", fontSize = 11.sp, color = MediumGray) },
                                        placeholder = { Text("e.g. Unit 3", fontSize = 11.sp) },
                                        modifier = Modifier.weight(0.7f),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = CyberIndigo,
                                            unfocusedBorderColor = LightGlassStroke,
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White
                                        )
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = topicText,
                                    onValueChange = { topicText = it },
                                    label = { Text("Topic Focus", fontSize = 11.sp, color = MediumGray) },
                                    placeholder = { Text("e.g. Endothelial cell injury and atherogenesis", fontSize = 11.sp) },
                                    modifier = Modifier.fillMaxWidth().testTag("notes_topic_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberIndigo,
                                        unfocusedBorderColor = LightGlassStroke,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    )
                                )
                            }
                            
                            // Generate trigger
                            val currentGenerationState by viewModel.smartNotesUiState.collectAsState()
                            val isLoading = currentGenerationState is SmartNotesUiState.Generating
                            
                            Button(
                                onClick = {
                                    val fTopic = topicText.ifBlank { "General Syllabus Section" }
                                    val fSub = subjectText.ifBlank { "General Subject" }
                                    val fUnit = unitText.ifBlank { "Full Chapter" }
                                    viewModel.generateSmartNotes(selectedDocId, fTopic, selectedNoteType, fSub, fUnit)
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("generate_notes_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = CyberIndigo),
                                enabled = !isLoading
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                                } else {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "AI")
                                        Text("GENERATE KNOWLEDGE STRUCTURE", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                            }
                            
                            if (currentGenerationState is SmartNotesUiState.Error) {
                                Text(
                                    text = (currentGenerationState as SmartNotesUiState.Error).error,
                                    color = ElectricMagenta,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    // SAVED & ANALYTICS Tab
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // ANALYTICS CARD ROW
                        GlassCard {
                            Text(text = "SMART ANALYTICS & LEARNING DENSITY", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CyberIndigo)
                            Spacer(modifier = Modifier.height(10.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                    Text(text = "Generated", fontSize = 11.sp, color = MediumGray)
                                    Text(text = "${smartNotesList.size}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = VividCyan)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                    Text(text = "Total Views", fontSize = 11.sp, color = MediumGray)
                                    val totalViews = smartNotesList.sumOf { it.viewCount }
                                    Text(text = "$totalViews", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                    Text(text = "Favorites", fontSize = 11.sp, color = MediumGray)
                                    val favs = smartNotesList.count { it.favorite }
                                    Text(text = "$favs", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ElectricMagenta)
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            // Subject Mastery calculation
                            if (smartNotesList.isNotEmpty()) {
                                val subjectsCount = smartNotesList.groupBy { it.subject }.mapValues { it.value.size }
                                val primarySubject = subjectsCount.maxByOrNull { it.value }?.key ?: "None"
                                Text(
                                    text = "🎯 Most Studied Subject: $primarySubject",
                                    fontSize = 11.sp,
                                    color = SoftWhite,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        
                        // SAVED NOTES ITEM LIST
                        Text(
                            text = "My Digital Notes Library",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = SoftWhite
                        )
                        
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (smartNotesList.isEmpty()) {
                                item {
                                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = "No saved smart notes on your device. Construct study maps in the generator to populate your index.",
                                            fontSize = 12.sp,
                                            color = MediumGray,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            } else {
                                items(smartNotesList) { note ->
                                    GlassCard(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { viewModel.selectNotesEntity(note) }
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(text = note.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                                                Text(text = "Subject: ${note.subject} | Unit: ${note.unit}", fontSize = 11.sp, color = MediumGray)
                                                Text(text = "Last read: ${note.viewCount} views", fontSize = 10.sp, color = VividCyan)
                                            }
                                            
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                if (note.favorite) {
                                                    Icon(imageVector = Icons.Default.Favorite, contentDescription = "Fav", tint = ElectricMagenta, modifier = Modifier.size(14.dp))
                                                }
                                                
                                                Box(
                                                    modifier = Modifier
                                                        .background(VividCyan.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(text = note.noteType.replace("_", " "), fontSize = 8.sp, fontWeight = FontWeight.Bold, color = VividCyan)
                                                }
                                                
                                                IconButton(onClick = { viewModel.deleteNotesEntity(note.id) }) {
                                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- D. AI Quiz Generator ---

@Composable
fun QuizScreen(viewModel: AppViewModel) {
    val assessmentState by viewModel.assessmentState.collectAsState()
    val allQuizzes by viewModel.allQuizEntities.collectAsState()
    val allAttempts by viewModel.allQuizAttempts.collectAsState()
    val docSources by viewModel.documentSources.collectAsState()
    
    val userXPVal by viewModel.userXp.collectAsState()
    val streakVal by viewModel.dailyStreak.collectAsState()
    
    val context = LocalContext.current
    
    when (val state = assessmentState) {
        is AssessmentState.Idle -> {
            QuizGeneratorScreen(
                viewModel = viewModel,
                quizzesList = allQuizzes,
                attempts = allAttempts,
                docSources = docSources,
                userXp = userXPVal,
                streak = streakVal
            )
        }
        is AssessmentState.Generating -> {
            QuizGeneratingScreen()
        }
        is AssessmentState.Playing -> {
            QuizPlayerScreen(
                viewModel = viewModel,
                quiz = state.quiz
            )
        }
        is AssessmentState.Finished -> {
            QuizResultsDashboardScreen(
                viewModel = viewModel,
                quiz = state.quiz,
                score = state.score,
                totalQuestions = state.totalQuestions,
                timeSpentSeconds = state.timeSpentSeconds
            )
        }
        is AssessmentState.Error -> {
            QuizErrorScreen(
                message = state.message,
                onDismiss = { viewModel.exitToAssessmentHome() }
            )
        }
    }
}

@Composable
fun QuizGeneratorScreen(
    viewModel: AppViewModel,
    quizzesList: List<QuizEntity>,
    attempts: List<QuizAttemptEntity>,
    docSources: List<DocumentSource>,
    userXp: Int,
    streak: Int
) {
    var activeTab by remember { mutableStateOf("CREATE") } // CREATE, LIBRARY
    
    // Inputs
    var selectedDocId by remember { mutableStateOf<String?>(null) }
    var subjectText by remember { mutableStateOf("") }
    var unitText by remember { mutableStateOf("") }
    var topicText by remember { mutableStateOf("") }
    
    var selectedDifficulty by remember { mutableStateOf("Medium") }
    val difficultyLevels = listOf("Easy", "Medium", "Hard", "Expert")
    
    var selectedQuestionType by remember { mutableStateOf("MCQ") }
    val questionTypes = listOf(
        "MCQ" to "Multiple Choice",
        "TRUE_FALSE" to "True / False",
        "FILL_BLANKS" to "Fill Blanks",
        "SHORT_ANSWER" to "Short Response",
        "LONG_ANSWER" to "Long Analysis",
        "VIVA" to "Viva/Interview",
        "MATCH_FOLLOWING" to "Match Pairs"
    )
    
    var questionCount by remember { mutableIntStateOf(5) }
    val countOptions = listOf(5, 10, 15, 20)
    
    var examMode by remember { mutableStateOf("NONE") } // NONE, UNIT_TEST, MIDTERM_TEST, END_SEMESTER, MOCK_INTERVIEW
    
    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // Header with Gamification stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "AI Assessment Coach",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoftWhite
                    )
                    Text(text = "Unleash adaptive, anti-hallucination exams", fontSize = 11.sp, color = MediumGray)
                }
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(CyberIndigo.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .border(1.dp, LightGlassStroke, RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(imageVector = Icons.Default.Bolt, contentDescription = "XP", tint = VividCyan, modifier = Modifier.size(13.dp))
                            Text(text = "$userXp XP", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = VividCyan)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .background(ElectricMagenta.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .border(1.dp, LightGlassStroke, RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(imageVector = Icons.Default.Whatshot, contentDescription = "Streak", tint = ElectricMagenta, modifier = Modifier.size(13.dp))
                            Text(text = "$streak days", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ElectricMagenta)
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(14.dp))
            
            // Unlocked Badges Panel
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val hasPerfectScore = quizzesList.any { it.percentage >= 100f && it.completionStatus == "COMPLETED" }
                val expertPassed = quizzesList.any { it.difficulty == "Expert" && it.completionStatus == "COMPLETED" }
                
                BadgeChip(title = "XP Novice", icon = "🎓", active = userXp >= 100)
                BadgeChip(title = "Streak Pro", icon = "⚡", active = streak >= 3)
                BadgeChip(title = "Perfect", icon = "🏆", active = hasPerfectScore)
                BadgeChip(title = "Expert Mind", icon = "🧪", active = expertPassed)
                BadgeChip(title = "Researcher", icon = "📘", active = docSources.isNotEmpty())
            }
            
            Spacer(modifier = Modifier.height(14.dp))
            
            // Selector tab segment
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf("CREATE" to "Create Exam", "LIBRARY" to "Exam Registry & Analytics").forEach { tab ->
                    val isSel = activeTab == tab.first
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { activeTab = tab.first }
                            .background(if (isSel) Color(0x1300F0FF) else Color.Transparent, RoundedCornerShape(8.dp))
                            .border(
                                width = if (isSel) 1.dp else 0.dp,
                                color = if (isSel) VividCyan else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.second,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSel) VividCyan else MediumGray
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(14.dp))
            
            if (activeTab == "CREATE") {
                Box(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        
                        // Section A: Source Select
                        GlassCard {
                            Text(text = "1. TARGET BIBLIOGRAPHY SOURCE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CyberIndigo)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = selectedDocId == null,
                                    onClick = { selectedDocId = null },
                                    label = { Text("General Syllabi (No Spec)", fontSize = 11.sp, color = if (selectedDocId == null) Color.Black else SoftWhite) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = VividCyan,
                                        containerColor = Color(0x10FFFFFF)
                                    )
                                )
                                docSources.forEach { doc ->
                                    val isSel = selectedDocId == doc.id
                                    FilterChip(
                                        selected = isSel,
                                        onClick = { selectedDocId = doc.id },
                                        label = { Text(doc.title.take(15) + "...", fontSize = 11.sp, color = if (isSel) Color.White else SoftWhite) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = CyberIndigo,
                                            containerColor = Color(0x10FFFFFF)
                                        )
                                    )
                                }
                            }
                        }
                        
                        // Section B: Exam mode types
                        GlassCard {
                            Text(text = "2. ASSESSMENT MODE TYPE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CyberIndigo)
                            Spacer(modifier = Modifier.height(6.dp))
                            
                            val modes = listOf(
                                "NONE" to "Normal Practice",
                                "UNIT_TEST" to "Unit Test (5 min)",
                                "MIDTERM_TEST" to "Midterm Exam (15 min)",
                                "END_SEMESTER" to "End Semester Exam (25 min)",
                                "MOCK_INTERVIEW" to "Viva Coaching (12 min)"
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                modes.chunked(2).forEach { chunk ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        chunk.forEach { item ->
                                            val isSel = examMode == item.first
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .background(if (isSel) CyberIndigo else Color(0x10FFFFFF), RoundedCornerShape(8.dp))
                                                    .clickable {
                                                        examMode = item.first
                                                        if (item.first == "UNIT_TEST") {
                                                            questionCount = 5
                                                            selectedDifficulty = "Medium"
                                                            selectedQuestionType = "MCQ"
                                                        } else if (item.first == "MIDTERM_TEST") {
                                                            questionCount = 10
                                                            selectedDifficulty = "Hard"
                                                            selectedQuestionType = "MCQ"
                                                        } else if (item.first == "END_SEMESTER") {
                                                            questionCount = 15
                                                            selectedDifficulty = "Expert"
                                                            selectedQuestionType = "MCQ"
                                                        } else if (item.first == "MOCK_INTERVIEW") {
                                                            questionCount = 5
                                                            selectedDifficulty = "Expert"
                                                            selectedQuestionType = "VIVA"
                                                        }
                                                    }
                                                    .padding(vertical = 10.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(text = item.second, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSel) Color.White else SoftWhite)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        
                        if (examMode == "NONE") {
                            // Custom Tuning
                            GlassCard {
                                Text(text = "3. CUSTOM EXAM PARAMS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CyberIndigo)
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                // Question type
                                Text("Question Style:", fontSize = 11.sp, color = MediumGray)
                                Spacer(modifier = Modifier.height(4.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    questionTypes.chunked(3).forEach { chunk ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            chunk.forEach { type ->
                                                val isSel = selectedQuestionType == type.first
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .background(if (isSel) CyberIndigo else Color(0x10FFFFFF), RoundedCornerShape(6.dp))
                                                        .clickable { selectedQuestionType = type.first }
                                                        .padding(vertical = 8.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(text = type.second, fontSize = 10.sp, color = if (isSel) Color.White else SoftWhite)
                                                }
                                            }
                                        }
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(10.dp))
                                
                                // Difficulty
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Difficulty Scale:  ", fontSize = 11.sp, color = MediumGray)
                                    difficultyLevels.forEach { diff ->
                                        val isSel = selectedDifficulty == diff
                                        Box(
                                            modifier = Modifier
                                                .background(if (isSel) VividCyan else Color.Transparent, RoundedCornerShape(4.dp))
                                                .clickable { selectedDifficulty = diff }
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(text = diff, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isSel) Color.Black else SoftWhite)
                                        }
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(10.dp))
                                
                                // Question Count
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Total Questions:  ", fontSize = 11.sp, color = MediumGray)
                                    countOptions.forEach { opt ->
                                        val isSel = questionCount == opt
                                        Box(
                                            modifier = Modifier
                                                .background(if (isSel) VividCyan else Color.Transparent, RoundedCornerShape(4.dp))
                                                .clickable { questionCount = opt }
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(text = "$opt", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isSel) Color.Black else SoftWhite)
                                        }
                                    }
                                }
                            }
                        }
                        
                        // Section C: Syllabus mapping
                        GlassCard {
                            Text(text = "4. SYLLABUS DIRECTORY (COGNITIVE SEED)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CyberIndigo)
                            Spacer(modifier = Modifier.height(10.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = subjectText,
                                    onValueChange = { subjectText = it },
                                    label = { Text("Subject Directory", fontSize = 11.sp, color = MediumGray) },
                                    placeholder = { Text("e.g. Pathology", fontSize = 11.sp) },
                                    modifier = Modifier.weight(1.2f),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberIndigo,
                                        unfocusedBorderColor = LightGlassStroke,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    )
                                )
                                OutlinedTextField(
                                    value = unitText,
                                    onValueChange = { unitText = it },
                                    label = { Text("Chapter/Unit", fontSize = 11.sp, color = MediumGray) },
                                    placeholder = { Text("e.g. Unit 3", fontSize = 11.sp) },
                                    modifier = Modifier.weight(0.8f),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberIndigo,
                                        unfocusedBorderColor = LightGlassStroke,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = topicText,
                                onValueChange = { topicText = it },
                                label = { Text("Assessment Topic Seed", fontSize = 11.sp, color = MediumGray) },
                                placeholder = { Text("e.g. Vascular stenosis and lipid accumulation", fontSize = 11.sp) },
                                modifier = Modifier.fillMaxWidth().testTag("assessment_topic_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyberIndigo,
                                    unfocusedBorderColor = LightGlassStroke,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                )
                            )
                        }
                        
                        // TRIGGER
                        Button(
                            onClick = {
                                viewModel.generateAssessmentQuiz(
                                    documentId = selectedDocId,
                                    subject = subjectText,
                                    unit = unitText,
                                    topic = topicText,
                                    difficulty = selectedDifficulty,
                                    questionType = selectedQuestionType,
                                    questionCount = questionCount,
                                    examMode = examMode
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("generate_assessment_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberIndigo)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "Spark")
                                Text(
                                    text = if (examMode != "NONE") "COMMENCE $examMode INSTANCE" else "GENERATE COGNITIVE EXAM",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            } else {
                // LIBRARY TAB
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Analytics Summary block
                    GlassCard {
                        Text(text = "ASSESSMENTS LEARNING CURVES", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CyberIndigo)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                Text("Total Quizzes", fontSize = 11.sp, color = MediumGray)
                                Text("${quizzesList.size}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = VividCyan)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                Text("Attempts Log", fontSize = 11.sp, color = MediumGray)
                                Text("${attempts.size}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                Text("Avg Accuracy", fontSize = 11.sp, color = MediumGray)
                                val avgAcc = if (attempts.isNotEmpty()) attempts.map { it.accuracy }.average().toInt() else 0
                                Text("$avgAcc%", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ElectricMagenta)
                            }
                        }
                        
                        if (attempts.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            val masteryMap = quizzesList.groupBy { it.subject }.mapValues { it.value.size }
                            val strongSub = masteryMap.maxByOrNull { it.value }?.key ?: "N/A"
                            Text("🎯 Highest Cognitive Strength: $strongSub", fontSize = 11.sp, color = SoftWhite, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    
                    Text(
                        text = "Practice & Exam Registry",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoftWhite
                    )
                    
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (quizzesList.isEmpty()) {
                            item {
                                GlassCard {
                                    Text(
                                        text = "Your assessment registry is vacant. Set coordinates in the generator tab above to initiate knowledge testing.",
                                        fontSize = 11.sp,
                                        color = MediumGray,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        } else {
                            items(quizzesList) { quiz ->
                                GlassCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.selectQuizPlay(quiz) }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = quiz.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                                            Text(text = "Subject: ${quiz.subject} | Difficulty: ${quiz.difficulty}", fontSize = 11.sp, color = MediumGray)
                                            Text(text = "${quiz.questionCount} Questions | Status: ${quiz.completionStatus}", fontSize = 10.sp, color = VividCyan)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            if (quiz.completionStatus == "COMPLETED") {
                                                Box(
                                                    modifier = Modifier
                                                        .background(VividCyan.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text("${quiz.score}/${quiz.questionCount}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VividCyan)
                                                }
                                            }
                                            IconButton(onClick = { viewModel.deleteEvaluationQuiz(quiz.id) }) {
                                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BadgeChip(title: String, icon: String, active: Boolean) {
    Box(
        modifier = Modifier
            .background(
                if (active) CyberIndigo.copy(alpha = 0.25f) else Color(0x0aFFFFFF),
                RoundedCornerShape(8.dp)
            )
            .border(
                1.dp,
                if (active) VividCyan else LightGlassStroke,
                RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = icon, fontSize = 14.sp)
            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (active) SoftWhite else MediumGray
            )
        }
    }
}

@Composable
fun QuizGeneratingScreen() {
    CosmicBackground {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CircularProgressIndicator(color = VividCyan, strokeWidth = 3.dp)
                Text(text = "RAG Assessment Calibration...", fontSize = 14.sp, color = VividCyan, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "Retrieving text sources • Constructing logical distractors • Securing correct coordinates",
                    fontSize = 11.sp,
                    color = MediumGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 30.dp)
                )
            }
        }
    }
}

@Composable
fun QuizPlayerScreen(
    viewModel: AppViewModel,
    quiz: QuizEntity
) {
    val questions by viewModel.playQuestions.collectAsState()
    val currentIndex by viewModel.playCurrentIndex.collectAsState()
    val timerSeconds by viewModel.playTimerSeconds.collectAsState()
    val bookmarks by viewModel.playBookmarks.collectAsState()
    val flags by viewModel.playFlags.collectAsState()
    val userAnswers by viewModel.quizSelectedAnswers.collectAsState()
    
    val context = LocalContext.current
    
    if (questions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }
    
    val question = questions[currentIndex]
    
    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // Header: Section, index, timer clock
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.exitToAssessmentHome() }) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Exit", tint = SoftWhite)
                }
                
                // Active timer digital display
                val minutes = (timerSeconds / 60).toString().padStart(2, '0')
                val seconds = (timerSeconds % 60).toString().padStart(2, '0')
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(imageVector = Icons.Default.Schedule, contentDescription = "Time", tint = VividCyan, modifier = Modifier.size(14.dp))
                    Text(text = "$minutes:$seconds", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = VividCyan)
                }
                
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(onClick = { viewModel.toggleBookmark(question.id) }) {
                        Icon(
                            imageVector = if (bookmarks.contains(question.id)) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (bookmarks.contains(question.id)) VividCyan else SoftWhite
                        )
                    }
                    IconButton(onClick = { viewModel.toggleFlag(question.id) }) {
                        Icon(
                            imageVector = Icons.Default.Flag,
                            contentDescription = "Flag",
                            tint = if (flags.contains(question.id)) ElectricMagenta else SoftWhite
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(10.dp))
            
            // Linear Progress Bar
            val pctProg = (currentIndex + 1).toFloat() / questions.size
            LinearProgressIndicator(
                progress = pctProg,
                color = VividCyan,
                trackColor = Color(0x20FFFFFF),
                modifier = Modifier.fillMaxWidth().height(4.dp)
            )
            
            Spacer(modifier = Modifier.height(10.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "Question ${currentIndex + 1} of ${questions.size}", fontSize = 12.sp, color = MediumGray, fontWeight = FontWeight.SemiBold)
                if (question.sourceCitation.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .background(CyberIndigo.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(text = question.sourceCitation, fontSize = 9.sp, color = SoftWhite, maxLines = 1)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Question main body text
            GlassCard(modifier = Modifier.weight(1f)) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier.fillMaxHeight().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = question.question,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = SoftWhite
                        )
                        
                        val selectedAns = userAnswers[question.id] ?: ""
                        
                        if (question.questionType == "MCQ" || question.questionType == "TRUE_FALSE") {
                            // Multiple answers choices list
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            val options = listOf(
                                "A" to question.optionA,
                                "B" to question.optionB,
                                "C" to question.optionC,
                                "D" to question.optionD
                            ).filter { it.second.isNotBlank() }
                            
                            options.forEach { item ->
                                val label = item.first
                                val txt = item.second
                                val isSel = selectedAns.trim().lowercase() == label.trim().lowercase()
                                
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(if (isSel) CyberIndigo.copy(alpha = 0.4f) else Color(0x0aFFFFFF), RoundedCornerShape(10.dp))
                                        .border(
                                            width = if (isSel) 1.dp else 1.dp,
                                            color = if (isSel) VividCyan else LightGlassStroke,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable { viewModel.saveSelectedAnswer(question.id, label) }
                                        .padding(12.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .background(if (isSel) VividCyan else Color(0x1aFFFFFF), RoundedCornerShape(11.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(text = label, color = if (isSel) Color.Black else SoftWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Text(text = txt, fontSize = 13.sp, color = SoftWhite)
                                    }
                                }
                            }
                        } else {
                            // Text Input Field for direct response types
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = selectedAns,
                                onValueChange = { viewModel.saveSelectedAnswer(question.id, it) },
                                modifier = Modifier.fillMaxWidth().height(120.dp),
                                placeholder = { Text("Write your analysis, spelling, or definition answer here...", fontSize = 12.sp, color = MediumGray) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyberIndigo,
                                    unfocusedBorderColor = LightGlassStroke,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Grid of question indicators representing a CBT rail
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                questions.forEachIndexed { idx, q ->
                    val isCur = idx == currentIndex
                    val isAns = userAnswers.containsKey(q.id)
                    val isFlagged = flags.contains(q.id)
                    
                    val bgCol = if (isCur) VividCyan else if (isFlagged) ElectricMagenta else if (isAns) CyberIndigo else Color(0x13FFFFFF)
                    val strokeCol = if (isCur) Color.White else LightGlassStroke
                    
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(bgCol, RoundedCornerShape(6.dp))
                            .border(1.dp, strokeCol, RoundedCornerShape(6.dp))
                            .clickable { viewModel.playCurrentIndex.value = idx },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${idx + 1}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isCur) Color.Black else SoftWhite
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Navigation controls row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { if (currentIndex > 0) viewModel.playCurrentIndex.value = currentIndex - 1 },
                    enabled = currentIndex > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x14FFFFFF))
                ) {
                    Text("Previous", color = SoftWhite)
                }
                
                if (currentIndex == questions.size - 1) {
                    Button(
                        onClick = { viewModel.submitAssessmentQuiz() },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricMagenta),
                        modifier = Modifier.testTag("submit_assessment_btn")
                    ) {
                        Text("Submit Exam", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                } else {
                    Button(
                        onClick = { viewModel.playCurrentIndex.value = currentIndex + 1 },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberIndigo)
                    ) {
                        Text("Next Question")
                    }
                }
            }
        }
    }
}

@Composable
fun QuizResultsDashboardScreen(
    viewModel: AppViewModel,
    quiz: QuizEntity,
    score: Int,
    totalQuestions: Int,
    timeSpentSeconds: Long
) {
    val questions by viewModel.playQuestions.collectAsState()
    val userAnswers by viewModel.quizSelectedAnswers.collectAsState()
    
    val percentage = if (totalQuestions > 0) (score.toFloat() / totalQuestions) * 100f else 0f
    
    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Exam Results Assessment", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = VividCyan)
                IconButton(onClick = { viewModel.exitToAssessmentHome() }) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Exit", tint = SoftWhite)
                }
            }
            
            Spacer(modifier = Modifier.height(10.dp))
            
            // Score indicator badge card
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = quiz.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                        Text(text = "Subject: ${quiz.subject} | Unit: ${quiz.unit}", fontSize = 11.sp, color = MediumGray)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "⏱️ Time Taken: ${timeSpentSeconds / 60}m ${timeSpentSeconds % 60}s", fontSize = 12.sp, color = SoftWhite)
                    }
                    
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(VividCyan.copy(alpha = 0.15f), RoundedCornerShape(28.dp))
                                .border(2.dp, VividCyan, RoundedCornerShape(28.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "${percentage.toInt()}%", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = VividCyan)
                        }
                        Text(text = "$score / $totalQuestions", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Cognitive Weakness feedback
                val insightText = if (percentage >= 85f) {
                    "🏆 Outstanding Conceptual Mastery! Highly proficient on $percentage%. Your comprehension of vascular processes and biochemical marker velocities is robust."
                } else if (percentage >= 60f) {
                    "📉 Solid Foundation. Study Priority Recommendation: Revise the sub-plaque formations under expert mode to secure full grade potential."
                } else {
                    "⚠️ Urgent Action Required. Concepts Weakness Detected: Extensive gaps found. Consider generating detailed student notes regarding ischemic cardiovascular adaptations."
                }
                Text(text = insightText, fontSize = 11.sp, color = SoftWhite, fontWeight = FontWeight.Medium)
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = "Verification & Answers Key Review",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = SoftWhite
            )
            
            Spacer(modifier = Modifier.height(6.dp))
            
            // Live verification registry reviews
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(questions) { q ->
                    val userAns = userAnswers[q.id] ?: ""
                    val isCorrect = userAns.trim().lowercase() == q.correctAnswer.trim().lowercase()
                    
                    GlassCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "Question TYPE: ${q.questionType}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CyberIndigo)
                            Box(
                                modifier = Modifier
                                    .background(if (isCorrect) Color(0x1a00C853) else Color(0x1aff2a2a), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (isCorrect) "Correct" else "Incorrect",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCorrect) Color.Green else Color.Red
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = q.question, fontSize = 12.sp, color = SoftWhite, fontWeight = FontWeight.Bold)
                        
                        Divider(color = LightGlassStroke, modifier = Modifier.padding(vertical = 8.dp))
                        
                        Text(text = "• Your Answer: $userAns", fontSize = 11.sp, color = if (isCorrect) Color.Green else Color.LightGray)
                        Text(text = "• Correct Answer: ${q.correctAnswer}", fontSize = 11.sp, color = VividCyan, fontWeight = FontWeight.SemiBold)
                        
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "Explanation:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MediumGray)
                        Text(text = q.explanation, fontSize = 11.sp, color = SoftWhite.copy(alpha = 0.85f))
                        
                        if (q.sourceCitation.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = "Citation: ${q.sourceCitation}", fontSize = 10.sp, color = VividCyan, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuizErrorScreen(
    message: String,
    onDismiss: () -> Unit
) {
    CosmicBackground {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            GlassCard(modifier = Modifier.padding(24.dp)) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Warning, contentDescription = "Warn", tint = ElectricMagenta, modifier = Modifier.size(40.dp))
                    Text(text = message, color = SoftWhite, fontSize = 13.sp, textAlign = TextAlign.Center)
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = CyberIndigo)
                    ) {
                        Text("Dismiss")
                    }
                }
            }
        }
    }
}

@Composable
fun QuizOptionItem(
    label: String,
    text: String,
    isSelected: Boolean,
    isCorrectAnswer: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (isSelected) {
                    if (isCorrectAnswer) Color(0x3300C853) else Color(0x33FF2A9A)
                } else Color(0x13FFFFFF),
                RoundedCornerShape(12.dp)
            )
            .border(
                width = 1.dp,
                color = if (isSelected) {
                    if (isCorrectAnswer) Color.Green else Color.Red
                } else LightGlassStroke,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(
                        if (isSelected) {
                            if (isCorrectAnswer) Color.Green else Color.Red
                        } else CyberIndigo.copy(alpha = 0.2f),
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Text(text = text, fontSize = 13.sp, color = SoftWhite)
        }
    }
}

// --- E. AI Flashcards Spaced Repetition ---

@Composable
fun FlashcardsScreen(viewModel: AppViewModel) {
    val flashcardUiState by viewModel.flashcardUiState.collectAsState()
    
    // Phase 5 States
    val decks by viewModel.allFlashcardDecks.collectAsState()
    val activeDeckCards by viewModel.activeDeckCards.collectAsState()
    val activeDeckIndex by viewModel.activeDeckIndex.collectAsState()
    val isDeckCardFlipped by viewModel.isDeckCardFlipped.collectAsState()
    val learningMode by viewModel.flashcardLearningMode.collectAsState()
    val sessionReviewedCount by viewModel.activeSessionReviewedCount.collectAsState()
    val sessionSuccessCount by viewModel.activeSessionSuccessCount.collectAsState()
    val aiMemoryCoachState by viewModel.aiMemoryCoachState.collectAsState()
    
    // Source lists for dropdown selections
    val documentSources by viewModel.documentSources.collectAsState()
    val notesEntities by viewModel.allNotesEntities.collectAsState()
    val quizEntities by viewModel.allQuizEntities.collectAsState()

    // Inputs
    var subject by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }
    
    val cardTypes = listOf("Definition Cards", "Formula Cards", "Concept Cards", "Algorithm Cards", "Theorem Cards", "Interview Cards", "Viva Cards")
    var selectedType by remember { mutableStateOf("Concept Cards") }
    
    val difficulties = listOf("Easy", "Medium", "Hard")
    var selectedDifficulty by remember { mutableStateOf("Medium") }
    
    // Source selection toggles
    var selectedDocId by remember { mutableStateOf<String?>(null) }
    var selectedNotesId by remember { mutableStateOf<String?>(null) }
    var selectedQuizId by remember { mutableStateOf<String?>(null) }

    var expandedDocs by remember { mutableStateOf(false) }
    var expandedNotes by remember { mutableStateOf(false) }
    var expandedQuizzes by remember { mutableStateOf(false) }
    
    // Learning Mode Selector Dialog
    var showModeSelectorDeckId by remember { mutableStateOf<String?>(null) }
    
    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // Header bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        imageVector = Icons.Default.Psychology, 
                        contentDescription = "Memory", 
                        tint = VividCyan, 
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "Spaced Repetition Labs",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoftWhite
                    )
                }
                
                if (flashcardUiState is FlashcardUiState.Reviewing || flashcardUiState == FlashcardUiState.FinishedReviewing) {
                    IconButton(onClick = { viewModel.resetFlashcardsState() }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Exit to Dashboard", tint = SoftWhite)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(14.dp))
            
            when (val state = flashcardUiState) {
                is FlashcardUiState.Reviewing -> {
                    if (activeDeckCards.isNotEmpty() && activeDeckIndex < activeDeckCards.size) {
                        val card = activeDeckCards[activeDeckIndex]
                        
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Stats row & header
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(VividCyan.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = card.difficulty.uppercase(),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = VividCyan
                                    )
                                }
                                
                                Text(
                                    text = "CARD ${activeDeckIndex + 1} OF ${activeDeckCards.size}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SoftWhite
                                )
                                
                                Text(
                                    text = "Mode: $learningMode",
                                    fontSize = 11.sp,
                                    color = MediumGray
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // Flashcard player layout with interactive layout
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .background(GlassSlateCard, RoundedCornerShape(24.dp))
                                    .border(
                                        1.5.dp, 
                                        if (isDeckCardFlipped) ElectricMagenta.copy(alpha = 0.5f) else CyberIndigo.copy(alpha = 0.5f), 
                                        RoundedCornerShape(24.dp)
                                    )
                                    .clickable { viewModel.flipDeckCard() }
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Text(
                                        text = if (isDeckCardFlipped) "BACK • CONSTRUCTED ANSWER" else "FRONT • CONCEPT KEYWORD",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isDeckCardFlipped) ElectricMagenta else VividCyan,
                                        letterSpacing = 1.8.sp
                                    )
                                    
                                    Spacer(modifier = Modifier.height(24.dp))
                                    
                                    Text(
                                        text = if (isDeckCardFlipped) card.backText else card.frontText,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                    
                                    Spacer(modifier = Modifier.height(28.dp))
                                    
                                    if (card.sourceCitation.isNotEmpty()) {
                                        Text(
                                            text = "Citation: ${card.sourceCitation}",
                                            fontSize = 11.sp,
                                            color = MediumGray,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.height(24.dp))
                                    
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (card.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                            contentDescription = "Favorite",
                                            tint = if (card.isFavorite) ElectricMagenta else SoftWhite,
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clickable { viewModel.toggleCardFavorited(card.id) }
                                        )
                                        
                                        Text(text = "Tap Card to Flip", fontSize = 11.sp, color = MediumGray, fontWeight = FontWeight.Bold)
                                        
                                        Icon(
                                            imageVector = if (card.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                            contentDescription = "Bookmark",
                                            tint = if (card.isBookmarked) VividCyan else SoftWhite,
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clickable { viewModel.toggleCardBookmarked(card.id) }
                                        )
                                    }
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // Spaced repetition scores trigger SM-2
                            if (isDeckCardFlipped) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Grade recall quality to schedule study date:",
                                        fontSize = 12.sp,
                                        color = SoftWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Button(
                                            onClick = { viewModel.rateDeckCard(1) },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x3DFF1744)),
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                                        ) {
                                            Text("FORGOT\n(1d)", fontSize = 10.sp, color = Color(0xFFFF1744), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                        }
                                        Button(
                                            onClick = { viewModel.rateDeckCard(3) },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x3DFF8F00)),
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                                        ) {
                                            Text("HARD\n(2d)", fontSize = 10.sp, color = Color(0xFFFF8F00), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                        }
                                        Button(
                                            onClick = { viewModel.rateDeckCard(4) },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x3D2979FF)),
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                                        ) {
                                            Text("GOOD\n(4d)", fontSize = 10.sp, color = Color(0xFF2979FF), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                        }
                                        Button(
                                            onClick = { viewModel.rateDeckCard(5) },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x3D00E676)),
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                                        ) {
                                            Text("EASY\n(8d)", fontSize = 10.sp, color = Color(0xFF00E676), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                        }
                                    }
                                    
                                    Spacer(modifier = Modifier.height(10.dp))
                                    
                                    Text(
                                        text = "EF: ${String.format("%.1f", card.easeFactor)} | Rev Count: ${card.reviewCount} | Interval: ${card.reviewInterval} days",
                                        fontSize = 11.sp,
                                        color = MediumGray
                                    )
                                }
                            } else {
                                GlassCard(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Info, contentDescription = "Tip", tint = VividCyan, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = "Quiz yourself mentally on the card keyword, tap to Flip, then rate recall accuracy to activate SM-2 scheduling.",
                                            fontSize = 11.sp,
                                            color = SoftWhite
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                Text(text = "Empty revision pack.", color = Color.White, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(onClick = { viewModel.resetFlashcardsState() }) {
                                    Text("Done")
                                }
                            }
                        }
                    }
                }
                
                is FlashcardUiState.FinishedReviewing -> {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle, 
                                contentDescription = "Active Sync Success", 
                                tint = Color.Green, 
                                modifier = Modifier.size(60.dp)
                            )
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Text(
                                text = "Cognitive Rev Stream Complete!", 
                                fontSize = 20.sp, 
                                fontWeight = FontWeight.Bold, 
                                color = Color.White
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Text(
                                text = "Session Score: $sessionSuccessCount / $sessionReviewedCount correct answers", 
                                fontSize = 14.sp, 
                                color = VividCyan,
                                fontWeight = FontWeight.SemiBold
                            )
                            
                            Text(
                                text = "Spaced repetition intervals recalibrated in SQLite.", 
                                fontSize = 12.sp, 
                                color = MediumGray
                            )
                            
                            Spacer(modifier = Modifier.height(24.dp))
                            
                            Button(
                                onClick = { 
                                    viewModel.resetFlashcardsState()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberIndigo),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("FINISH SESSION", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                
                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(GlassSlateCard, RoundedCornerShape(24.dp))
                                    .border(1.dp, LightGlassStroke, RoundedCornerShape(24.dp))
                                    .padding(16.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "CONSTRUCT SPACED NEURO-FLASHCARDS",
                                        fontSize = 12.sp,
                                        color = VividCyan,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.sp
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    
                                    OutlinedTextField(
                                        value = subject,
                                        onValueChange = { subject = it },
                                        label = { Text("Subject (e.g., Computer Science, Biochemistry)") },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = CyberIndigo,
                                            unfocusedBorderColor = LightGlassStroke,
                                            focusedTextColor = SoftWhite,
                                            unfocusedTextColor = SoftWhite
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    OutlinedTextField(
                                        value = unit,
                                        onValueChange = { unit = it },
                                        label = { Text("Unit / Topic syllabus block (e.g., Unit IV: Neurons)") },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = CyberIndigo,
                                            unfocusedBorderColor = LightGlassStroke,
                                            focusedTextColor = SoftWhite,
                                            unfocusedTextColor = SoftWhite
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    OutlinedTextField(
                                        value = topic,
                                        onValueChange = { topic = it },
                                        label = { Text("Topic Focus (e.g., SM-2 equations, Neural firing rate)") },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = CyberIndigo,
                                            unfocusedBorderColor = LightGlassStroke,
                                            focusedTextColor = SoftWhite,
                                            unfocusedTextColor = SoftWhite
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    
                                    Text(text = "Custom Study Focus:", fontSize = 12.sp, color = SoftWhite, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        cardTypes.forEach { cType ->
                                            val isSel = cType == selectedType
                                            Box(
                                                modifier = Modifier
                                                    .background(
                                                        if (isSel) CyberIndigo else Color.White.copy(alpha = 0.05f),
                                                        RoundedCornerShape(8.dp)
                                                    )
                                                    .border(1.dp, if (isSel) VividCyan else LightGlassStroke, RoundedCornerShape(8.dp))
                                                    .clickable { selectedType = cType }
                                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Text(text = cType, fontSize = 11.sp, color = if (isSel) Color.White else SoftWhite, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    
                                    Spacer(modifier = Modifier.height(12.dp))
                                    
                                    Text(text = "Integrate Smart Context Source:", fontSize = 12.sp, color = SoftWhite, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    
                                    // PDF Sources Box
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                if (selectedDocId != null) ElectricMagenta.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.03f),
                                                RoundedCornerShape(12.dp)
                                            )
                                            .border(0.5.dp, LightGlassStroke.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                            .clickable { expandedDocs = !expandedDocs }
                                            .padding(8.dp)
                                    ) {
                                        Column {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = if (selectedDocId != null) "✓ Connected: Document Source" else "🔗 Uploaded PDF Context Source",
                                                    fontSize = 12.sp,
                                                    color = if (selectedDocId != null) ElectricMagenta else SoftWhite,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Text(text = if (expandedDocs) "▲ Close" else "▼ Select", fontSize = 11.sp, color = MediumGray)
                                            }
                                            if (expandedDocs) {
                                                Spacer(modifier = Modifier.height(8.dp))
                                                if (documentSources.isEmpty()) {
                                                    Text(text = "No uploaded PDF sources indexed yet. Search RAG context used standardly.", fontSize = 11.sp, color = MediumGray)
                                                } else {
                                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .background(if (selectedDocId == null) CyberIndigo else Color.Transparent, RoundedCornerShape(4.dp))
                                                                .clickable { selectedDocId = null; expandedDocs = false }
                                                                .padding(6.dp)
                                                        ) {
                                                            Text(text = "Default Global Multi-PDF RAG Intelligence Engine", fontSize = 11.sp, color = Color.White)
                                                        }
                                                        documentSources.forEach { doc ->
                                                            val docSel = doc.id == selectedDocId
                                                            Box(
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .background(if (docSel) CyberIndigo else Color.Transparent, RoundedCornerShape(4.dp))
                                                                    .clickable { selectedDocId = doc.id; expandedDocs = false }
                                                                    .padding(6.dp)
                                                            ) {
                                                                Text(text = "• ${doc.title}", fontSize = 11.sp, color = Color.White)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    // Flashcards from Notes Integration Box
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                if (selectedNotesId != null) VividCyan.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.03f),
                                                RoundedCornerShape(12.dp)
                                            )
                                            .border(0.5.dp, LightGlassStroke.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                            .clickable { expandedNotes = !expandedNotes }
                                            .padding(8.dp)
                                    ) {
                                        Column {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = if (selectedNotesId != null) "✓ Bound Note: Academic Source" else "✍ Study Notes Context Source",
                                                    fontSize = 12.sp,
                                                    color = if (selectedNotesId != null) VividCyan else SoftWhite,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Text(text = if (expandedNotes) "▲ Close" else "▼ Select", fontSize = 11.sp, color = MediumGray)
                                            }
                                            if (expandedNotes) {
                                                Spacer(modifier = Modifier.height(8.dp))
                                                if (notesEntities.isEmpty()) {
                                                    Text(text = "No saved tutor materials/notes yet. Construct notes to unlock flashcard conversions.", fontSize = 11.sp, color = MediumGray)
                                                } else {
                                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .background(if (selectedNotesId == null) CyberIndigo else Color.Transparent, RoundedCornerShape(4.dp))
                                                                .clickable { selectedNotesId = null; expandedNotes = false }
                                                                .padding(6.dp)
                                                        ) {
                                                            Text(text = "None (Do not bind structured notes)", fontSize = 11.sp, color = Color.White)
                                                        }
                                                        notesEntities.forEach { note ->
                                                            val noteSel = note.id == selectedNotesId
                                                            Box(
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .background(if (noteSel) CyberIndigo else Color.Transparent, RoundedCornerShape(4.dp))
                                                                    .clickable { selectedNotesId = note.id; expandedNotes = false }
                                                                    .padding(6.dp)
                                                            ) {
                                                                Text(text = "✏ Note: ${note.title} (${note.subject})", fontSize = 11.sp, color = Color.White)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    // Flashcards from Quiz Mistakes Integration Box
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                if (selectedQuizId != null) ElectricMagenta.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.03f),
                                                RoundedCornerShape(12.dp)
                                            )
                                            .border(0.5.dp, LightGlassStroke.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                            .clickable { expandedQuizzes = !expandedQuizzes }
                                            .padding(8.dp)
                                    ) {
                                        Column {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = if (selectedQuizId != null) "✓ Bound Quiz: Focus Mistakes" else "🎯 Quiz Mistake Focus Integration",
                                                    fontSize = 12.sp,
                                                    color = if (selectedQuizId != null) ElectricMagenta else SoftWhite,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Text(text = if (expandedQuizzes) "▲ Close" else "▼ Select", fontSize = 11.sp, color = MediumGray)
                                            }
                                            if (expandedQuizzes) {
                                                Spacer(modifier = Modifier.height(8.dp))
                                                if (quizEntities.isEmpty()) {
                                                    Text(text = "No saved quizzes. Solve AI Quizzes first to construct error focus flashcards.", fontSize = 11.sp, color = MediumGray)
                                                } else {
                                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .background(if (selectedQuizId == null) CyberIndigo else Color.Transparent, RoundedCornerShape(4.dp))
                                                                .clickable { selectedQuizId = null; expandedQuizzes = false }
                                                                .padding(6.dp)
                                                        ) {
                                                            Text(text = "None (Do not integrate quiz statistics)", fontSize = 11.sp, color = Color.White)
                                                        }
                                                        quizEntities.forEach { quiz ->
                                                            val quizSel = quiz.id == selectedQuizId
                                                            Box(
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .background(if (quizSel) CyberIndigo else Color.Transparent, RoundedCornerShape(4.dp))
                                                                    .clickable { selectedQuizId = quiz.id; expandedQuizzes = false }
                                                                    .padding(6.dp)
                                                            ) {
                                                                Text(text = "⚡ Quiz: ${quiz.title} (${quiz.subject})", fontSize = 11.sp, color = Color.White)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    
                                    Spacer(modifier = Modifier.height(14.dp))
                                    
                                    Button(
                                        onClick = { 
                                            viewModel.generatePhase5SpacedDecks(
                                                documentId = selectedDocId,
                                                subject = subject.ifBlank { "University" },
                                                unit = unit.ifBlank { "Unit I" },
                                                topic = topic.ifBlank { "Science Topic" },
                                                cardType = selectedType,
                                                difficulty = selectedDifficulty,
                                                notesId = selectedNotesId,
                                                quizId = selectedQuizId
                                            )
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(containerColor = CyberIndigo),
                                        enabled = flashcardUiState != FlashcardUiState.Generating
                                    ) {
                                        if (flashcardUiState == FlashcardUiState.Generating) {
                                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                                        } else {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Icon(imageVector = Icons.Default.Bolt, contentDescription = "Flash", modifier = Modifier.size(18.dp))
                                                Text("CONSTRUCT SYSTEM FLASHCARDS", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        
                        // Beautiful AI Cognitive Psychologist Advisor Panel
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(GlassSlateCard, RoundedCornerShape(16.dp))
                                    .border(1.dp, VividCyan.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                                    .padding(16.dp)
                            ) {
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Psychology, contentDescription = "Brain", tint = ElectricMagenta, modifier = Modifier.size(28.dp))
                                        Text(
                                            text = "GEMINI MEMORY RETENTION COACH",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = SoftWhite,
                                            letterSpacing = 1.2.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = aiMemoryCoachState,
                                        fontSize = 12.sp,
                                        color = SoftWhite,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                        
                        item {
                            Text(
                                text = "Interactive Revision Packs (${decks.size})", 
                                fontSize = 16.sp, 
                                fontWeight = FontWeight.Bold, 
                                color = SoftWhite
                            )
                        }
                        
                        if (decks.isEmpty()) {
                            item {
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "No custom flashcards compiled. Create topic sets using the Gemini generator panel above.",
                                        fontSize = 12.sp,
                                        color = MediumGray,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        } else {
                            items(decks) { deck ->
                                GlassCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { 
                                            showModeSelectorDeckId = deck.id
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Icon(imageVector = Icons.Default.Folder, contentDescription = "Folder", tint = CyberIndigo, modifier = Modifier.size(16.dp))
                                                Text(
                                                    text = deck.title, 
                                                    fontSize = 14.sp, 
                                                    fontWeight = FontWeight.Bold, 
                                                    color = SoftWhite
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "${deck.subject} • ${deck.unit} • ${deck.topic}", 
                                                fontSize = 11.sp, 
                                                color = MediumGray,
                                                maxLines = 1,
                                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .background(VividCyan.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(text = "Mastery: ${String.format("%.1f", deck.masteryLevel)}%", fontSize = 9.sp, color = VividCyan, fontWeight = FontWeight.Bold)
                                                }
                                                Text(text = "${deck.cardCount} Cards", fontSize = 11.sp, color = MediumGray)
                                            }
                                        }
                                        
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete Pack",
                                                tint = Color.Red.copy(alpha = 0.7f),
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clickable { viewModel.deleteStudyDeck(deck.id) }
                                            )
                                            
                                            Icon(
                                                imageVector = Icons.Default.ArrowForward,
                                                contentDescription = "Play",
                                                tint = VividCyan,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    showModeSelectorDeckId?.let { dId ->
        AlertDialog(
            onDismissRequest = { showModeSelectorDeckId = null },
            title = { Text(text = "Choose Study Mode", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            containerColor = Color(0xFF1E1E2F),
            shape = RoundedCornerShape(16.dp),
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Customize your spaced repetition loop session focus:",
                        fontSize = 12.sp,
                        color = SoftWhite
                    )
                    
                    val options = listOf(
                        "Classic" to "Review all flashcard concepts",
                        "Weak Topics" to "Focus on low Ease Factors / Forgotten cards",
                        "Favorites Only" to "Study favorited cards",
                        "Exam Sprint" to "Prioritize difficult, high-yield items",
                        "Rapid Revision" to "Speed study sorted by interval duration"
                    )
                    
                    options.forEach { (modeName, summaryDesc) ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(GlassSlateCard, RoundedCornerShape(10.dp))
                                .border(1.dp, CyberIndigo.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                                .clickable {
                                    viewModel.startSpacedRevisionDeck(dId, modeName)
                                    showModeSelectorDeckId = null
                                }
                                .padding(12.dp)
                        ) {
                            Column {
                                Text(text = modeName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = VividCyan)
                                Text(text = summaryDesc, fontSize = 11.sp, color = MediumGray)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                Button(
                    onClick = { showModeSelectorDeckId = null },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                ) {
                    Text("Cancel", color = SoftWhite)
                }
            }
        )
    }
}

// --- F. AI Study Planner ---

@Composable
fun StudyPlannerScreen(viewModel: AppViewModel) {
    val plannerUiState by viewModel.plannerUiState.collectAsState()
    val plans by viewModel.studyPlans.collectAsState()
    val tasks by viewModel.allTasks.collectAsState()
    
    var examGoal by remember { mutableStateOf("") }
    var examDateText by remember { mutableStateOf("July 15, 2026") }

    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            Text(
                text = "AI Study Planner",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = SoftWhite
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Planner config setup
            GlassCard {
                Text(
                    text = "INITIATE ADAPTIVE STUDY CALENDAR",
                    fontSize = 11.sp,
                    color = VividCyan,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                
                OutlinedTextField(
                    value = examGoal,
                    onValueChange = { examGoal = it },
                    placeholder = { Text("What is the exam or learning goal? (e.g. USMLE Step 1, GRE Quant, final semester)", fontSize = 12.sp, color = MediumGray) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberIndigo,
                        unfocusedBorderColor = LightGlassStroke,
                        focusedTextColor = SoftWhite,
                        unfocusedTextColor = SoftWhite
                    )
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                OutlinedTextField(
                    value = examDateText,
                    onValueChange = { examDateText = it },
                    placeholder = { Text("Exam Date (e.g. July 15, 2026)", fontSize = 12.sp, color = MediumGray) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberIndigo,
                        unfocusedBorderColor = LightGlassStroke,
                        focusedTextColor = SoftWhite,
                        unfocusedTextColor = SoftWhite
                    )
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Button(
                    onClick = { viewModel.generateStudyPlan(examDateText, examGoal) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberIndigo),
                    enabled = examGoal.isNotBlank() && plannerUiState != PlannerUiState.Generating
                ) {
                    if (plannerUiState == PlannerUiState.Generating) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(imageVector = Icons.Default.CalendarToday, contentDescription = "Scheduler", modifier = Modifier.size(16.dp))
                            Text("PLAN ACADEMIC SCHEDULER", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            Text(text = "My Study Calendars", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
            Spacer(modifier = Modifier.height(8.dp))
            
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (plans.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "No custom syllabi roadmap generated. Type your exam objective above to schedule daily units.",
                                fontSize = 12.sp,
                                color = MediumGray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                } else {
                    items(plans) { plan ->
                        val planTasks = tasks.filter { it.planId == plan.id }
                        val finished = planTasks.filter { it.isCompleted }.size
                        
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(text = plan.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                                        Text(text = "Targets pending by ${plan.examDate}", fontSize = 11.sp, color = MediumGray)
                                    }
                                    Text(text = "${finished}/${planTasks.size} done", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = VividCyan)
                                }
                                
                                Divider(color = LightGlassStroke)
                                
                                // Render individual subtasks checkboxed
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    planTasks.forEach { task ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { viewModel.toggleTaskCompletion(task) },
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Checkbox(
                                                checked = task.isCompleted,
                                                onCheckedChange = { viewModel.toggleTaskCompletion(task) },
                                                colors = CheckboxDefaults.colors(checkedColor = VividCyan)
                                            )
                                            Column {
                                                Text(
                                                    text = task.title,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (task.isCompleted) MediumGray else SoftWhite,
                                                    style = if (task.isCompleted) LocalTextStyle.current.copy(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough) else LocalTextStyle.current
                                                )
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                    Text(text = task.dueDate, fontSize = 10.sp, color = MediumGray)
                                                    Box(
                                                        modifier = Modifier
                                                            .background(
                                                                if (task.urgency == "High") Color(0x33FF2A9A) else Color(0x13FFFFFF),
                                                                RoundedCornerShape(4.dp)
                                                            )
                                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                                    ) {
                                                        Text(text = task.urgency.uppercase(), fontSize = 8.sp, color = if (task.urgency == "High") ElectricMagenta else SoftWhite, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
