package com.example.ui.screens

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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppViewModel
import com.example.ui.screens.CosmicBackground
import com.example.ui.screens.GlassCard
import com.example.ui.theme.*

data class CrashReport(val id: String, val timestamp: Long, val deviceName: String, val errorSnippet: String)

@Composable
fun AdminPanel(viewModel: AppViewModel, onBack: () -> Unit) {
    // Simulated administrative stats
    val totalUsers = 4851
    val activeUsers = 129
    val generatedNotesCount = 8961
    val completedQuizzes = 3201
    val flashcardsPracticed = 19412
    
    val mockCrashLogs = remember {
        listOf(
            CrashReport("ERR-A109", System.currentTimeMillis() - 1200000, "Samsung Galaxy S24", "java.lang.NullPointerException: ScreenState cannot be null inside NoteRenderer"),
            CrashReport("ERR-C911", System.currentTimeMillis() - 8600000, "Google Pixel 8 Pro", "android.database.sqlite.SQLiteException: Room columns migration mapping mismatch regarding notes_entities"),
            CrashReport("ERR-V441", System.currentTimeMillis() - 17200000, "OnePlus 12", "com.gemini.api.UnknownException: API quota exceeded for text2speech models"),
            CrashReport("ERR-U551", System.currentTimeMillis() - 259200000, "Tablet Nexus 9", "java.lang.IllegalArgumentException: Insets paddings can not have negative values")
        )
    }

    var selectedSection by remember { mutableStateOf("METRICS") } // METRICS, CRASH_LOGS, CONFIGS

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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_btn")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Go back", tint = SoftWhite)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Admin Dashboard",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = SoftWhite
                        )
                        Text(
                            text = "Real-time Platform Orchestrator Console",
                            fontSize = 11.sp,
                            color = VividCyan
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .background(Color.Red.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        .border(1.dp, Color.Red, RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("LIVE PLATFORM: OK", fontSize = 10.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Admin Toggle Section Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdminTabButton("Platform Metrics", selectedSection == "METRICS", modifier = Modifier.weight(1f)) {
                    selectedSection = "METRICS"
                }
                AdminTabButton("Diagnostics (${mockCrashLogs.size})", selectedSection == "CRASH_LOGS", modifier = Modifier.weight(1f)) {
                    selectedSection = "CRASH_LOGS"
                }
                AdminTabButton("Sys Configs", selectedSection == "CONFIGS", modifier = Modifier.weight(1f)) {
                    selectedSection = "CONFIGS"
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Screen segments
            when (selectedSection) {
                "METRICS" -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 60.dp)
                    ) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Active Cloud Instances",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberIndigo
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    AdminStatCell("Total Users", totalUsers.toString(), "Registered accounts", VividCyan)
                                    AdminStatCell("Active Nodes", activeUsers.toString(), "Online right now", Color(0xFF00C853))
                                }
                            }
                        }

                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Generated Workloads Statistics",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberIndigo
                                )
                                Spacer(modifier = Modifier.height(12.dp))

                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    MetricRow(label = "AI Summaries Generated", count = generatedNotesCount, color = CyberIndigo, max = 15000)
                                    MetricRow(label = "Completed MCQ Assessments", count = completedQuizzes, color = ElectricMagenta, max = 5000)
                                    MetricRow(label = "Flashcard SM-2 Replications", count = flashcardsPracticed, color = VividCyan, max = 30000)
                                }
                            }
                        }

                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Global Subject Influx Trends",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SoftWhite
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("1. Computer Science Algorithms (42%)", fontSize = 12.sp, color = VividCyan)
                                Text("2. Anatomy & Clinical Diagnostics (28%)", fontSize = 12.sp, color = SoftWhite.copy(alpha = 0.8f))
                                Text("3. Organic Chemistry Reactions (18%)", fontSize = 12.sp, color = SoftWhite.copy(alpha = 0.8f))
                                Text("4. Micro-economics Theories (12%)", fontSize = 12.sp, color = SoftWhite.copy(alpha = 0.8f))
                            }
                        }
                    }
                }

                "CRASH_LOGS" -> {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Uncaught Exception Platform Traces",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = SoftWhite
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 60.dp)
                        ) {
                            items(mockCrashLogs) { log ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(DeepSpaceBlue.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                                        .border(1.dp, Color.Red.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                                        .padding(14.dp)
                                ) {
                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Log ID: ${log.id}",
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = Color.Red
                                            )
                                            Text(
                                                text = formatTimestamp(log.timestamp),
                                                fontSize = 10.sp,
                                                color = SoftWhite.copy(alpha = 0.5f)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Encountered on: ${log.deviceName}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SoftWhite
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = log.errorSnippet,
                                            fontSize = 10.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = SoftWhite.copy(alpha = 0.8f),
                                            lineHeight = 14.sp,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                                .padding(8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                "CONFIGS" -> {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Platform Configurations Overrides",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = SoftWhite
                        )

                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Database Sync Toggles", fontWeight = FontWeight.Bold, color = CyberIndigo, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            AdminConfigToggle("Permit Background Sync", "Allows background SQLite replication with Firestore databases", true)
                            AdminConfigToggle("Force LWW Resolver", "Resolves local/remote conflicts automatically with Last-Write-Wins timestamps", true)
                            AdminConfigToggle("Enable Mock Connectivity Latency", "Adds a mock artificial 2-second delay to test off-grid retry buffers", false)
                        }

                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("API and Cost Safety Overrides", fontWeight = FontWeight.Bold, color = CyberIndigo, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            AdminConfigToggle("Restrict Gemini Prompt Lengths", "Caps context tokens to avoid heavy platform charges during peak times", true)
                            AdminConfigToggle("Compress Document OCR Outputs", "Pre-tokenizes text files before calling Gemini modules", true)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminTabButton(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .background(
                color = if (selected) CyberIndigo else DeepSpaceBlue.copy(alpha = 0.4f),
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                1.dp,
                if (selected) VividCyan else LightGlassStroke.copy(alpha = 0.1f),
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else SoftWhite.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun AdminStatCell(title: String, score: String, desc: String, color: Color) {
    Column {
        Text(text = title, fontSize = 12.sp, color = SoftWhite.copy(alpha = 0.6f))
        Text(text = score, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = color)
        Text(text = desc, fontSize = 10.sp, color = SoftWhite.copy(alpha = 0.4f))
    }
}

@Composable
fun MetricRow(label: String, count: Int, color: Color, max: Int) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = label, fontSize = 12.sp, color = SoftWhite.copy(alpha = 0.8f))
            Text(text = "$count / $max", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = (count.toFloat() / max).coerceAtMost(1.0f),
            color = color,
            trackColor = DeepSpaceBlue,
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
        )
    }
}

@Composable
fun AdminConfigToggle(title: String, subtitle: String, activeDefault: Boolean) {
    var active by remember { mutableStateOf(activeDefault) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
            Text(text = subtitle, fontSize = 10.sp, color = SoftWhite.copy(alpha = 0.6f), lineHeight = 13.sp)
        }
        Switch(
            checked = active,
            onCheckedChange = { active = it },
            colors = SwitchDefaults.colors(
                checkedThumbColor = VividCyan,
                checkedTrackColor = CyberIndigo
            )
        )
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
