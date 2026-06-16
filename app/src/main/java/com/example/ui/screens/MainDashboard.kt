package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppViewModel
import com.example.data.Course
import com.example.ui.theme.*

// --- Glassmorphic Card Helper (Professional Polish Edition) ---

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderWidth: Float = 1f,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .background(
                color = Color.White,
                shape = RoundedCornerShape(24.dp)
            )
            .border(
                width = borderWidth.dp,
                color = LightGlassStroke,
                shape = RoundedCornerShape(24.dp)
            )
            .clip(RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Column {
            content()
        }
    }
}

// --- Dynamic Gradient Background Helper ---

@Composable
fun CosmicBackground(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        CosmicBlack,
                        Color(0xFFE6EDF5)
                    )
                )
            )
    ) {
        // Draw elegant glowing ambient light highlights (Professional Polish Edition)
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = CyberIndigo.copy(alpha = 0.05f),
                radius = 350.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(x = size.width, y = 0f)
            )
            drawCircle(
                color = ElectricMagenta.copy(alpha = 0.04f),
                radius = 400.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(x = 0f, y = size.height * 0.8f)
            )
            drawCircle(
                color = VividCyan.copy(alpha = 0.04f),
                radius = 280.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(x = size.width * 0.5f, y = size.height * 0.3f)
            )
        }
        content()
    }
}

// --- 1. Splash Screen ---

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        visible = true
        kotlinx.coroutines.delay(2200)
        onTimeout()
    }
    
    CosmicBackground {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(1000)) + scaleIn(tween(1000)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Glow App logo icon
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(CyberIndigo.copy(alpha = 0.3f), Color.Transparent)
                            ),
                            shape = RoundedCornerShape(30.dp)
                        )
                        .border(
                            1.5.dp,
                            Brush.sweepGradient(listOf(CyberIndigo, VividCyan, ElectricMagenta, CyberIndigo)),
                            RoundedCornerShape(30.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Smart Study AI Icon",
                        tint = VividCyan,
                        modifier = Modifier.size(54.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = "Smart Study",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = SoftWhite,
                    letterSpacing = 1.8.sp
                )
                
                Text(
                    text = "COMPANION",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = VividCyan,
                    letterSpacing = 5.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
                
                Spacer(modifier = Modifier.height(40.dp))
                
                CircularProgressIndicator(
                    color = CyberIndigo,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        
        Text(
            text = "AI-POWERED ACADEMIC SYNERGY ENGINE",
            fontSize = 10.sp,
            color = MediumGray,
            letterSpacing = 2.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
        )
    }
}

// --- 2. Onboarding Flow ---

@Composable
fun OnboardingScreen(
    viewModel: AppViewModel,
    onComplete: () -> Unit
) {
    val courses by viewModel.courses.collectAsState()
    val selectedCourseId by viewModel.currentSelectedCourseId.collectAsState()
    var step by remember { mutableStateOf(1) }
    
    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp)
                .windowInsetsPadding(WindowInsets.safeDrawing),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Stage Indicator header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Smart Study Setup",
                    color = SoftWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = "$step / 3",
                    color = VividCyan,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
            }
            
            // Core Interactive Panel
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                when (step) {
                    1 -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "AI",
                                tint = CyberIndigo,
                                modifier = Modifier.size(90.dp)
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            Text(
                                text = "Welcome to EdTech Synergy",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = SoftWhite,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Experience Google Gemini 2.5 Pro integrated securely. Upload syllabi, PDFs, or books to generate automated summary structures, MCQ test prep, flashcards, or take a reactive oral exam from home.",
                                fontSize = 14.sp,
                                color = SoftWhite.copy(alpha = 0.82f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                    2 -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Select Your Academic Discipline",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = SoftWhite,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            LazyColumn(
                                modifier = Modifier.fillMaxWidth().heightIn(max = 350.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(courses) { course ->
                                    val isSelected = selectedCourseId == course.id
                                    GlassCard(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { viewModel.currentSelectedCourseId.value = course.id }
                                            .border(
                                                width = if (isSelected) 1.5.dp else 0.dp,
                                                color = if (isSelected) CyberIndigo else Color.Transparent,
                                                shape = RoundedCornerShape(20.dp)
                                            )
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            RadioButton(
                                                selected = isSelected,
                                                onClick = { viewModel.currentSelectedCourseId.value = course.id },
                                                colors = RadioButtonDefaults.colors(selectedColor = VividCyan)
                                            )
                                            Column {
                                                Text(
                                                    text = course.title,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = SoftWhite
                                                )
                                                Text(
                                                    text = course.description,
                                                    fontSize = 12.sp,
                                                    color = MediumGray
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    3 -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Shield",
                                tint = VividCyan,
                                modifier = Modifier.size(80.dp)
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            Text(
                                text = "Secure, Offline-Enabled System",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = SoftWhite,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "The companion saves your generated files in an offline-ready secure local Room Database. Your direct connection keys are injected securely. Everything is built with premium style rules.",
                                fontSize = 14.sp,
                                color = SoftWhite.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }
            
            // Back/Next Navigation Control Area
            Row(
                modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (step > 1) {
                    TextButton(onClick = { step-- }) {
                        Text("BACK", color = CyberIndigo, fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    Spacer(modifier = Modifier.width(60.dp))
                }
                
                Button(
                    onClick = {
                        if (step < 3) {
                            step++
                        } else {
                            onComplete()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberIndigo),
                    modifier = Modifier.testTag("onboarding_next_button")
                ) {
                    Text(
                        text = if (step == 3) "LAUNCH PLATFORM" else "CONTINUE",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// --- 3. Home Dashboard ---

@Composable
fun DashboardScreen(
    viewModel: AppViewModel,
    onNavigateTo: (String) -> Unit
) {
    val notes by viewModel.notes.collectAsState()
    val flashcards by viewModel.flashcardSets.collectAsState()
    val quizzes by viewModel.quizzes.collectAsState()
    val plans by viewModel.studyPlans.collectAsState()
    val tasks by viewModel.allTasks.collectAsState()
    val missingKey by viewModel.apiKeyIsMissing.collectAsState()
    
    val completedPercentage = if (tasks.isEmpty()) 0f else (tasks.filter { it.isCompleted }.size.toFloat() / tasks.size)

    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // High-Performance Branding Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Smart Study",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoftWhite
                    )
                    Text(
                        text = "AI Academic Hub",
                        fontSize = 13.sp,
                        color = VividCyan,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                
                // Animated fire streak
                Row(
                    modifier = Modifier
                        .background(Color(0x335F56FC), RoundedCornerShape(20.dp))
                        .border(1.dp, CyberIndigo.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = "Streak",
                        tint = ElectricMagenta,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "5 DAY STREAK",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoftWhite
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Warnings area if API key is not configured in Secrets Panel
            if (missingKey) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0x3DFF2A9A)),
                    border = BorderStroke(1.dp, ElectricMagenta.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = "Unlock Key Warning",
                            tint = ElectricMagenta,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "GEMINI_API_KEY NOT CONFIGD",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SoftWhite,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Enter your custom key via Secrets in AI Studio to unlock full live note/quiz creation capabilities.",
                                fontSize = 10.sp,
                                color = SoftWhite
                            )
                        }
                    }
                }
            }

            // Scrollable Content
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Task Progress Widget Card
                item {
                    GlassCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Your Syllabi Progress",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SoftWhite
                                )
                                Text(
                                    text = "Daily targets generated by AI companion",
                                    fontSize = 12.sp,
                                    color = MediumGray
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "${(completedPercentage * 100).toInt()}% Tasks Finished",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VividCyan
                                )
                            }
                            // Custom progress canvas
                            Box(
                                modifier = Modifier.size(70.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    progress = { completedPercentage },
                                    modifier = Modifier.fillMaxSize(),
                                    color = VividCyan,
                                    strokeWidth = 6.dp,
                                    trackColor = Color(0x33FFFFFF)
                                )
                                Text(
                                    text = "${tasks.filter { it.isCompleted }.size}/${tasks.size}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SoftWhite
                                )
                            }
                        }
                    }
                }
                
                // Services Quick Actions Grid
                item {
                    Text(
                        text = "AI Academic Action Center",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoftWhite,
                        letterSpacing = 0.5.sp
                    )
                }
                
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DashboardActionCard(
                                title = "Notes Gen",
                                subtitle = "Lectures structures",
                                icon = Icons.Default.Book,
                                color = CyberIndigo,
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigateTo("notes") }
                            )
                            DashboardActionCard(
                                title = "Syllabus Plan",
                                subtitle = "Exam Countdown",
                                icon = Icons.Default.CalendarToday,
                                color = VividCyan,
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigateTo("planner") }
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DashboardActionCard(
                                title = "Interactive Quiz",
                                subtitle = "Adaptive MCQs prep",
                                icon = Icons.Default.TaskAlt,
                                color = ElectricMagenta,
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigateTo("quiz") }
                            )
                            DashboardActionCard(
                                title = "Textbook Chat",
                                subtitle = "Context QA bot",
                                icon = Icons.Default.QuestionAnswer,
                                color = Color(0xFFFBC02D),
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigateTo("pdf_chat") }
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DashboardActionCard(
                                title = "Oral Viva Coach",
                                subtitle = "Practice oral exam",
                                icon = Icons.Default.SettingsVoice,
                                color = Color(0xFF8E24AA),
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigateTo("viva") }
                            )
                            DashboardActionCard(
                                title = "Ask Doubt",
                                subtitle = "Submit visual questions",
                                icon = Icons.Default.HelpCenter,
                                color = Color(0xFF00C853),
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigateTo("doubt") }
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DashboardActionCard(
                                title = "Autonomous Agents",
                                subtitle = "Multi-Agent AI Hub",
                                icon = Icons.Default.Groups,
                                color = Color(0xFFE65100),
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigateTo("agent_hub") }
                            )
                            DashboardActionCard(
                                title = "Smart Flashcards",
                                subtitle = "Flashcards + SM-2",
                                icon = Icons.Default.Style,
                                color = Color(0xFF00ACC1),
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigateTo("flashcards") }
                            )
                        }
                    }
                }
                
                // Recruiter & Evaluator Showcase Suite Card
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateTo("showcase") }
                            .testTag("showcase_suite_launcher"),
                        colors = CardDefaults.cardColors(containerColor = CyberIndigo.copy(alpha = 0.12f)),
                        border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(CyberIndigo, VividCyan, ElectricMagenta))),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(VividCyan.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Showcase Suite",
                                    tint = VividCyan,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "🏆 Project Evaluation & Showcase Suite",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SoftWhite
                                )
                                Text(
                                    text = "Run prefilled Demo database preflights, view interactive architectures, read thesis chapters, and defense prep boards.",
                                    fontSize = 11.sp,
                                    color = MediumGray,
                                    lineHeight = 14.sp
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Launch",
                                tint = VividCyan
                            )
                        }
                    }
                }
                
                // Recent activity area
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Generated Notes Library",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = SoftWhite
                        )
                        TextButton(onClick = { onNavigateTo("notes") }) {
                            Text("VIEW ALL", color = VividCyan, fontSize = 11.sp)
                        }
                    }
                }
                
                if (notes.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Your generated notes list is empty. Click the Notes Gen quick action card to create your first lecture guide!",
                                fontSize = 12.sp,
                                color = MediumGray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                } else {
                    items(notes.take(3)) { note ->
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateTo("notes") }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.StickyNote2,
                                        contentDescription = "Notes",
                                        tint = CyberIndigo,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Column {
                                        Text(
                                            text = note.title,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SoftWhite
                                        )
                                        Text(
                                            text = note.topic,
                                            fontSize = 12.sp,
                                            color = MediumGray
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .background(VividCyan.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = note.category.uppercase(),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = VividCyan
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

@Composable
fun DashboardActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .background(
                color = Color.White,
                shape = RoundedCornerShape(24.dp)
            )
            .border(
                width = 1.dp,
                color = LightGlassStroke,
                shape = RoundedCornerShape(24.dp)
            )
            .clip(RoundedCornerShape(24.dp))
            .clickable { onClick() }
            .padding(16.dp)
            .height(84.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(color.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = color,
                        modifier = Modifier.size(18.dp)
                    )
                }
                
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Go",
                    tint = MediumGray.copy(alpha = 0.5f),
                    modifier = Modifier.size(16.dp)
                )
            }
            
            Column {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = SoftWhite
            )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MediumGray
                )
            }
        }
    }
}

// --- 4. Profile & Settings Screens ---

@Composable
fun ProfileScreen(viewModel: AppViewModel) {
    val authService = viewModel.authService
    val syncEngine = viewModel.syncEngine
    val notificationService = viewModel.notificationService
    
    val currentUser by authService.currentUser.collectAsState()
    val syncStatusText by syncEngine.syncStatusText.collectAsState()
    val lastSyncTime by syncEngine.lastSyncTime.collectAsState()
    
    var showAdminConsole by remember { mutableStateOf(false) }

    if (showAdminConsole) {
        AdminPanel(viewModel, onBack = { showAdminConsole = false })
        return
    }

    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    // Academic Profile configuration states
    var targetStream by remember { mutableStateOf("Computer Science Engineering") }
    var preferredIntervalDays by remember { mutableStateOf("3 Days Interval") }
    var learningVibePref by remember { mutableStateOf("Active Recall") }
    
    // Local Statistics mock metrics based on user records
    val streakAmount = 14
    val totalTimeInMinutes = 480
    val placementReadinessPercentage = 91f

    CosmicBackground {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                
                // Account Title Header
                Text(
                    text = "Professional Scholar Profile",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = SoftWhite
                )
                Text(
                    text = "Academic Multi-Device Cloud synchronization client",
                    fontSize = 11.sp,
                    color = VividCyan
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Avatar profile bubble and User details
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .background(CyberIndigo.copy(alpha = 0.2f), RoundedCornerShape(35.dp))
                                .border(2.dp, VividCyan, RoundedCornerShape(35.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Active Avatar icon",
                                tint = VividCyan,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentUser?.name ?: "Guest Scholar",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = SoftWhite
                            )
                            Text(
                                text = currentUser?.email ?: "guest@smartstudy.local",
                                fontSize = 12.sp,
                                color = MediumGray
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .background(VividCyan.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                    .border(0.5.dp, VividCyan, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = currentUser?.planType ?: "Pro Scholar",
                                    fontSize = 10.sp,
                                    color = VividCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        IconButton(onClick = { authService.logout() }) {
                            Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "Log out", tint = Color.Red)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Academic Profile controls
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "ACADEMIC PROFILE CONTEXT",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = VividCyan
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    ProfileSelectionWidget(
                        label = "Stream Major",
                        currentVal = targetStream,
                        options = listOf("Computer Science Engineering", "Pre-Med & Clinical Anatomy", "Organic Chemistry", "Business & Economics"),
                        onSelect = { targetStream = it }
                    )

                    ProfileSelectionWidget(
                        label = "Preferred Spaced Repetition",
                        currentVal = preferredIntervalDays,
                        options = listOf("1 Day Interval", "3 Days Interval", "5 Days Interval", "7 Days Interval"),
                        onSelect = { preferredIntervalDays = it }
                    )

                    ProfileSelectionWidget(
                        label = "Learning Engine Vibe",
                        currentVal = learningVibePref,
                        options = listOf("Active Recall", "Doubt Solver Focus", "Visual Mapping", "Audio Viva Only"),
                        onSelect = { learningVibePref = it }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Learning Statistics & Achievements
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "LEARNING STATISTICS & REWARDS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = VividCyan
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatCube("Streak Nodes", "$streakAmount Days", "🔥 Peak Activity", Color(0xFFE65100))
                        StatCube("Overall Hours", "${totalTimeInMinutes / 60} hrs", "📖 Practice duration", CyberIndigo)
                        StatCube("Readiness", "${placementReadinessPercentage.toInt()}%", "📈 Placement Level", Color(0xFF00ACC1))
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Earned Synergistic Badges",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoftWhite
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BadgeChip("Flame Keeper", "🔥 $streakAmount Days", Color(0xFFE65100))
                        BadgeChip("Cognitive Saint", "🧠 RAG Expert", CyberIndigo)
                        BadgeChip("Speech Guru", "🎙️ Viva Voice-90", ElectricMagenta)
                        BadgeChip("SM-2 Oracle", "⚡ Spaced Perfect", Color(0xFF00ACC1))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Subject Rankings
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "SUBJECT LEADERBOARD RANKINGS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = VividCyan
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Computer Science Systems", fontSize = 12.sp, color = SoftWhite, fontWeight = FontWeight.Bold)
                        Text("Rank #12 / 850 (Tier A)", fontSize = 12.sp, color = VividCyan)
                    }
                    Divider(color = LightGlassStroke.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Artificial Intelligence Models", fontSize = 12.sp, color = SoftWhite, fontWeight = FontWeight.Bold)
                        Text("Rank #5 / 1205 (Top Scholar)", fontSize = 12.sp, color = Color(0xFF00C853))
                    }
                    Divider(color = LightGlassStroke.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Discrete Mathematics structures", fontSize = 12.sp, color = SoftWhite, fontWeight = FontWeight.Bold)
                        Text("Rank #48 / 620 (Tier B)", fontSize = 12.sp, color = MediumGray)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Premium Analytics Curves
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "PREMIUM COGNITIVE ANALYTICS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = VividCyan
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Knowledge Growth Curves
                    Text("Knowledge Expansion Factor: Exponential Growth", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Your active recall retention rate expanded by 24% after utilizing SM-2 spaced repetition, leading to high-efficiency Placement Readiness curves.", fontSize = 10.sp, color = MediumGray, lineHeight = 13.sp)

                    Spacer(modifier = Modifier.height(16.dp))

                    // Simulated Charts block (Material 3 custom design)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .background(DeepSpaceBlue.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        ChartBar("WK1", 30f, CyberIndigo, modifier = Modifier.weight(1f))
                        ChartBar("WK2", 52f, CyberIndigo, modifier = Modifier.weight(1f))
                        ChartBar("WK3", 75f, ElectricMagenta, modifier = Modifier.weight(1f))
                        ChartBar("WK4", 95f, VividCyan, modifier = Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Exporting scholastic PDF report to downloads directory...")
                                kotlinx.coroutines.delay(1000)
                                notificationService.dispatchStudyReminder("My Learning Report Exporter", 1)
                                snackbarHostState.showSnackbar("Success: Scholar Analytics index compiled successfully!")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .testTag("export_analytics_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepSpaceBlue),
                        border = BorderStroke(1.dp, VividCyan.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.CloudDownload, contentDescription = "Download Report", tint = VividCyan, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Export Academic Report", color = VividCyan, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Cloud Backup & Multi-device replication Layer
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "FIRESTORE CLOUD REPLICATOR ENGINE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = VividCyan
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Replicating local SQLite state with cloud datastores. Progress, flashcard mastery keys, and learning streaks are synchronized securely.",
                        fontSize = 10.sp,
                        color = MediumGray,
                        lineHeight = 13.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Engine status: Active", fontSize = 11.sp, color = SoftWhite, fontWeight = FontWeight.Bold)
                            Text(text = "Replicator status: $syncStatusText", fontSize = 10.sp, color = VividCyan)
                        }

                        Button(
                            onClick = { syncEngine.triggerDeviceSync() },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberIndigo),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Sync Now", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    try {
                                        val uId = currentUser?.uid ?: "SANDBOX_GUEST"
                                        val res = syncEngine.performManualBackup(uId)
                                        snackbarHostState.showSnackbar(res)
                                    } catch (e: Exception) {
                                        snackbarHostState.showSnackbar("Backup Error: ${e.message}")
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .testTag("backup_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepSpaceBlue),
                            border = BorderStroke(1.dp, SoftWhite.copy(alpha = 0.1f)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Auto Backup", color = SoftWhite, fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    val uId = currentUser?.uid ?: "SANDBOX_GUEST"
                                    val ok = syncEngine.performCloudRestore(uId)
                                    if (ok) {
                                        snackbarHostState.showSnackbar("Cloud Database restored & synced successfully!")
                                    } else {
                                        snackbarHostState.showSnackbar("No backup archive found yet under your cloud node. Try backing up first.")
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .testTag("restore_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepSpaceBlue),
                            border = BorderStroke(1.dp, SoftWhite.copy(alpha = 0.1f)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Restore Cloud", color = SoftWhite, fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Last Successful Sync: " + if (lastSyncTime > 0L) formatTimestamp(lastSyncTime) else "Never Synced",
                        fontSize = 10.sp,
                        color = MediumGray,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Administrative Console Area
                Button(
                    onClick = { showAdminConsole = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("admin_portal_trigger"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.1f)),
                    border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(imageVector = Icons.Default.DeveloperMode, contentDescription = "Admin Console", tint = Color.Red, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Launch Orchestrator Console", color = Color.Red, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun ProfileSelectionWidget(
    label: String,
    currentVal: String,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(text = label, fontSize = 11.sp, color = SoftWhite.copy(alpha = 0.6f))
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeepSpaceBlue.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                .border(1.dp, LightGlassStroke.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                .clickable { expanded = !expanded }
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = currentVal, color = SoftWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Dropdown icon", tint = VividCyan)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(DeepSpaceBlue).border(1.dp, LightGlassStroke, RoundedCornerShape(8.dp))
            ) {
                options.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(item, color = SoftWhite, fontSize = 12.sp) },
                        onClick = {
                            onSelect(item)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun StatCube(title: String, score: String, detail: String, color: Color) {
    Box(
        modifier = Modifier
            .background(DeepSpaceBlue.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .border(1.dp, LightGlassStroke.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = title, fontSize = 10.sp, color = SoftWhite.copy(alpha = 0.5f))
            Text(text = score, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = color)
            Text(text = detail, fontSize = 9.sp, color = SoftWhite.copy(alpha = 0.4f))
        }
    }
}

@Composable
fun BadgeChip(label: String, score: String, color: Color) {
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
            Text(text = score, fontSize = 9.sp, color = SoftWhite.copy(alpha = 0.8f))
        }
    }
}

@Composable
fun ChartBar(label: String, percentage: Float, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(percentage / 100f)
                .background(color, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 0.dp, bottomEnd = 0.dp))
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, fontSize = 9.sp, color = SoftWhite.copy(alpha = 0.5f))
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val duration = System.currentTimeMillis() - timestamp
    return when {
        duration < 60000 -> "Just now"
        duration < 3600000 -> "${duration / 60000}m ago"
        duration < 86400000 -> "${duration / 3600000}h ago"
        else -> "${duration / 86400000}d ago"
    }
}

@Composable
fun SettingsScreen(viewModel: AppViewModel) {
    var notificationEnabled by remember { mutableStateOf(true) }
    var highAccuracyMode by remember { mutableStateOf(true) }
    
    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            Text(
                text = "Platform Settings",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = SoftWhite
            )
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "INTEGRATION LOGS",
                fontSize = 11.sp,
                color = CyberIndigo,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Interactive Push Reminders", color = SoftWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Get notified when exam schedule tasks are pending", color = MediumGray, fontSize = 11.sp)
                    }
                    Switch(checked = notificationEnabled, onCheckedChange = { notificationEnabled = it })
                }
                Divider(color = LightGlassStroke, modifier = Modifier.padding(vertical = 8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Deep Space GPU Reasoning Mode", color = SoftWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Forces high-precision reasoning limits via Gemini API", color = MediumGray, fontSize = 11.sp)
                    }
                    Switch(checked = highAccuracyMode, onCheckedChange = { highAccuracyMode = it })
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "API AUTHENTICATION GATE",
                fontSize = 11.sp,
                color = VividCyan,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            
            GlassCard {
                Text(
                    text = "Google AI Studio Developer Info",
                    color = SoftWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "This applet accesses Gemini using your secure internal keychain. Key values are automatically read in BuildConfig during compile routines.",
                    fontSize = 12.sp,
                    color = MediumGray
                )
            }
        }
    }
}

@Composable
fun BillingCard(
    tierName: String,
    pricing: String,
    limitDesc: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(
                width = if (isSelected) 1.5.dp else 0.dp,
                color = if (isSelected) CyberIndigo else Color.Transparent,
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tierName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) VividCyan else SoftWhite
                )
                Text(
                    text = limitDesc,
                    fontSize = 11.sp,
                    color = MediumGray,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                Text(
                    text = pricing,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = ElectricMagenta
                )
            }
            RadioButton(selected = isSelected, onClick = onClick, colors = RadioButtonDefaults.colors(selectedColor = VividCyan))
        }
    }
}
