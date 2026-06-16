package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppViewModel
import com.example.ui.theme.*
import com.example.ui.screens.*

class MainActivity : ComponentActivity() {
    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                var currentScreen by remember { mutableStateOf("splash") }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        // Show Bottom Navigation bar on core screens only
                        if (currentScreen != "splash" && currentScreen != "auth" && currentScreen != "onboarding" && currentScreen != "showcase") {
                            BottomNavigationBar(
                                currentRoute = currentScreen,
                                onNavigate = { route -> currentScreen = route }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                bottom = if (currentScreen != "splash" && currentScreen != "auth" && currentScreen != "onboarding" && currentScreen != "showcase") innerPadding.calculateBottomPadding() else 0.dp
                            )
                    ) {
                        AnimatedContent(
                            targetState = currentScreen,
                            transitionSpec = {
                                fadeIn() togetherWith fadeOut()
                            },
                            label = "ScreenTransition"
                        ) { screen ->
                            when (screen) {
                                "splash" -> SplashScreen(onTimeout = { currentScreen = "auth" })
                                "auth" -> AuthScreen(viewModel, onAuthSuccess = { currentScreen = "onboarding" })
                                "onboarding" -> OnboardingScreen(viewModel, onComplete = { currentScreen = "dashboard" })
                                "dashboard" -> DashboardScreen(viewModel, onNavigateTo = { route -> currentScreen = route })
                                "showcase" -> ShowcaseSuiteScreen(viewModel, onBack = { currentScreen = "dashboard" })
                                "notes" -> NotesGeneratorScreen(viewModel)
                                "pdf_chat" -> PdfChatScreen(viewModel)
                                "quiz" -> QuizScreen(viewModel)
                                "flashcards" -> FlashcardsScreen(viewModel)
                                "planner" -> StudyPlannerScreen(viewModel)
                                "viva" -> VivaVoceScreen(viewModel)
                                "doubt" -> DoubtSolverScreen(viewModel)
                                "agent_hub" -> AgentHubScreen(viewModel)
                                "profile" -> ProfileScreen(viewModel)
                                "settings" -> SettingsScreen(viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BottomNavigationBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = DeepSpaceBlue,
        tonalElevation = 8.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        NavigationBarItem(
            selected = currentRoute == "dashboard",
            onClick = { onNavigate("dashboard") },
            icon = { Icon(imageVector = Icons.Default.Dashboard, contentDescription = "Dashboard") },
            label = { Text("Hub", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = VividCyan,
                selectedTextColor = VividCyan,
                indicatorColor = CyberIndigo.copy(alpha = 0.2f),
                unselectedIconColor = MediumGray,
                unselectedTextColor = MediumGray
            )
        )
        NavigationBarItem(
            selected = currentRoute == "notes",
            onClick = { onNavigate("notes") },
            icon = { Icon(imageVector = Icons.Default.StickyNote2, contentDescription = "Notes") },
            label = { Text("Notes", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = VividCyan,
                selectedTextColor = VividCyan,
                indicatorColor = CyberIndigo.copy(alpha = 0.2f),
                unselectedIconColor = MediumGray,
                unselectedTextColor = MediumGray
            )
        )
        NavigationBarItem(
            selected = currentRoute == "pdf_chat",
            onClick = { onNavigate("pdf_chat") },
            icon = { Icon(imageVector = Icons.Default.QuestionAnswer, contentDescription = "Chat") },
            label = { Text("Chat", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = VividCyan,
                selectedTextColor = VividCyan,
                indicatorColor = CyberIndigo.copy(alpha = 0.2f),
                unselectedIconColor = MediumGray,
                unselectedTextColor = MediumGray
            )
        )
        NavigationBarItem(
            selected = currentRoute == "profile",
            onClick = { onNavigate("profile") },
            icon = { Icon(imageVector = Icons.Default.AccountBalanceWallet, contentDescription = "Billing") },
            label = { Text("Premium", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = VividCyan,
                selectedTextColor = VividCyan,
                indicatorColor = CyberIndigo.copy(alpha = 0.2f),
                unselectedIconColor = MediumGray,
                unselectedTextColor = MediumGray
            )
        )
        NavigationBarItem(
            selected = currentRoute == "settings",
            onClick = { onNavigate("settings") },
            icon = { Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings") },
            label = { Text("Configs", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = VividCyan,
                selectedTextColor = VividCyan,
                indicatorColor = CyberIndigo.copy(alpha = 0.2f),
                unselectedIconColor = MediumGray,
                unselectedTextColor = MediumGray
            )
        )
    }
}
