package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppViewModel
import com.example.ui.theme.*

@Composable
fun AuthScreen(
    viewModel: AppViewModel,
    onAuthSuccess: () -> Unit
) {
    val authService = viewModel.authService
    val currentUser by authService.currentUser.collectAsState()
    val authMessage by authService.authStateMessage.collectAsState()

    var isSignUpMode by remember { mutableStateOf(false) }
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var nameInput by remember { mutableStateOf("") }
    var isForgotPasswordMode by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            onAuthSuccess()
        }
    }

    LaunchedEffect(authMessage) {
        authMessage?.let {
            snackbarHostState.showSnackbar(it)
            authService.clearMessage()
        }
    }

    CosmicBackground {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Logo Header
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(
                                CyberIndigo.copy(alpha = 0.2f),
                                if (isSignUpMode) RoundedCornerShape(18.dp) else RoundedCornerShape(36.dp)
                            )
                            .border(
                                1.5.dp,
                                Brush.sweepGradient(listOf(CyberIndigo, VividCyan, ElectricMagenta, CyberIndigo)),
                                if (isSignUpMode) RoundedCornerShape(18.dp) else RoundedCornerShape(36.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Cloud Identity Logo",
                            tint = VividCyan,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Smart Study Cloud",
                        fontSize = 28.sp,
                        color = SoftWhite,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    Text(
                        text = "SECURED ENTERPRISE STUDY VAULT",
                        fontSize = 11.sp,
                        color = VividCyan,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    if (isForgotPasswordMode) {
                        // Password Reset Card
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Recover Security Access",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = SoftWhite
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Enter your credential email. We will transmit an encrypted hash link to recover active credentials.",
                                fontSize = 12.sp,
                                color = MediumGray,
                                lineHeight = 16.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            OutlinedTextField(
                                value = emailInput,
                                onValueChange = { emailInput = it },
                                label = { Text("Registration Email", color = SoftWhite.copy(alpha = 0.7f)) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("reset_email_field"),
                                singleLine = true,
                                leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = VividCyan) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = VividCyan,
                                    unfocusedBorderColor = SoftWhite.copy(alpha = 0.3f),
                                    focusedLabelColor = VividCyan,
                                    unfocusedLabelColor = SoftWhite.copy(alpha = 0.5f)
                                )
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            Button(
                                onClick = { authService.resetPassword(emailInput) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("submit_reset_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = CyberIndigo),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Dispatch Reset Hash", fontWeight = FontWeight.Bold, color = Color.White)
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            TextButton(
                                onClick = { isForgotPasswordMode = false },
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text("Return to SignIn", color = VividCyan)
                            }
                        }
                    } else {
                        // Sign In / Sign Up Glass Card
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = if (isSignUpMode) "Generate Scholar Instance" else "Sign In with Credentials",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = SoftWhite
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            if (isSignUpMode) {
                                OutlinedTextField(
                                    value = nameInput,
                                    onValueChange = { nameInput = it },
                                    label = { Text("Full Name", color = SoftWhite.copy(alpha = 0.7f)) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("name_field"),
                                    singleLine = true,
                                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Name", tint = VividCyan) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = VividCyan,
                                        unfocusedBorderColor = SoftWhite.copy(alpha = 0.3f),
                                        focusedLabelColor = VividCyan,
                                        unfocusedLabelColor = SoftWhite.copy(alpha = 0.5f)
                                    )
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                            }

                            OutlinedTextField(
                                value = emailInput,
                                onValueChange = { emailInput = it },
                                label = { Text("Cloud Account Email", color = SoftWhite.copy(alpha = 0.7f)) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("email_field"),
                                singleLine = true,
                                leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = VividCyan) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = VividCyan,
                                    unfocusedBorderColor = SoftWhite.copy(alpha = 0.3f),
                                    focusedLabelColor = VividCyan,
                                    unfocusedLabelColor = SoftWhite.copy(alpha = 0.5f)
                                )
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = passwordInput,
                                onValueChange = { passwordInput = it },
                                label = { Text("Secure Password", color = SoftWhite.copy(alpha = 0.7f)) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("password_field"),
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password", tint = VividCyan) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = VividCyan,
                                    unfocusedBorderColor = SoftWhite.copy(alpha = 0.3f),
                                    focusedLabelColor = VividCyan,
                                    unfocusedLabelColor = SoftWhite.copy(alpha = 0.5f)
                                )
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            if (!isSignUpMode) {
                                TextButton(
                                    onClick = { isForgotPasswordMode = true },
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text("Forgot Access Key?", color = VividCyan, fontSize = 12.sp)
                                }
                            } else {
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Submit Main authentication Button
                            Button(
                                onClick = {
                                    if (isSignUpMode) {
                                        authService.registerWithEmail(nameInput, emailInput, passwordInput)
                                    } else {
                                        authService.loginWithEmail(emailInput, passwordInput)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("auth_submit_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = CyberIndigo),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = if (isSignUpMode) "Establish Cloud Account" else "Authenticate Securely",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Alternate entry Mode anchor
                            TextButton(
                                onClick = { isSignUpMode = !isSignUpMode },
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text(
                                    text = if (isSignUpMode) "Already have credentials? Log In" else "New Scholar here? Create Account",
                                    color = VividCyan,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "— OR SIGN IN WITH THIRD PARTY —",
                        fontSize = 10.sp,
                        color = MediumGray,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Google Authentication Button
                        Button(
                            onClick = { authService.loginWithGoogle() },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("google_auth_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepSpaceBlue),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SoftWhite.copy(alpha = 0.2f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Groups, // fallback google icon representation
                                contentDescription = "Google SSO",
                                tint = VividCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Google Link", color = SoftWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        // Sandbox Guest Trigger
                        Button(
                            onClick = { authService.loginGuestMode() },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("guest_auth_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepSpaceBlue),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SoftWhite.copy(alpha = 0.2f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Airplay,
                                contentDescription = "Local Guest sandbox",
                                tint = ElectricMagenta,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Guest Mode", color = SoftWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Safe Lock icon",
                            tint = MediumGray,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "AES-256 local database encryption. TLS 1.3 socket security mapping.",
                            fontSize = 10.sp,
                            color = MediumGray
                        )
                    }
                }
            }
        }
    }
}
