package com.example.presentation.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.presentation.SigmoidViewModel
import com.example.ui.theme.DesignTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    viewModel: SigmoidViewModel,
    onBackToGuest: () -> Unit
) {
    val authLoading by viewModel.authLoading.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val userSession by viewModel.userSession.collectAsStateWithLifecycle()

    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    var isSignUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var handle by remember { mutableStateOf("") }

    var passwordVisible by remember { mutableStateOf(false) }

    // Navigation trigger on login success
    LaunchedEffect(userSession.isLoggedIn) {
        if (userSession.isLoggedIn) {
            onBackToGuest()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isSignUp) "Create Account" else "Sign In",
                        fontWeight = FontWeight.Black,
                        fontSize = DesignTokens.FontSizeTitle
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackToGuest,
                        modifier = Modifier.testTag("back_to_guest_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back as Guest"
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = onBackToGuest,
                        modifier = Modifier.testTag("guest_action_btn")
                    ) {
                        Text("Guest Mode", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(scrollState)
                .padding(horizontal = DesignTokens.SpacingMedium, vertical = DesignTokens.SpacingLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingMedium)
        ) {
            // Sigmoid Logo and Branding Header
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(DesignTokens.CardRadiusSmall))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF2563EB), Color(0xFF1D4ED8))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Σ",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Serif
                )
            }

            Text(
                text = "Sigmoid",
                fontWeight = FontWeight.Black,
                fontSize = 28.sp,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Dynamic public registry of collective foresight. Sync with SQLite & Firestore.",
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = DesignTokens.FontSizeBody,
                lineHeight = DesignTokens.LineHeightBody,
                modifier = Modifier.padding(horizontal = DesignTokens.SpacingMedium)
            )

            Spacer(modifier = Modifier.height(DesignTokens.SpacingNormal))

            // Auth Error Display Card
            AnimatedVisibility(
                visible = authError != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                authError?.let { err ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = DesignTokens.SpacingNormal)
                            .testTag("auth_error_card"),
                        shape = RoundedCornerShape(DesignTokens.CardRadiusExtraSmall)
                    ) {
                        Row(
                            modifier = Modifier.padding(DesignTokens.SpacingMedium),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNormal)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Error,
                                contentDescription = "Error Icon",
                                tint = MaterialTheme.colorScheme.error
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Authentication Error",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = DesignTokens.FontSizeBodyLarge,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = err,
                                    fontSize = DesignTokens.FontSizeBodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                                )
                            }
                            IconButton(onClick = { viewModel.clearAuthError() }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear Error",
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }
            }

            // Auth Selection Segmented Tabs
            Card(
                shape = RoundedCornerShape(DesignTokens.CardRadiusSmall),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .padding(DesignTokens.SpacingPico)
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(DesignTokens.CardRadiusSmall))
                            .background(if (!isSignUp) MaterialTheme.colorScheme.surface else Color.Transparent)
                            .clickable {
                                isSignUp = false
                                viewModel.clearAuthError()
                            }
                            .testTag("tab_signin"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Sign In",
                            fontWeight = FontWeight.Bold,
                            color = if (!isSignUp) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(DesignTokens.CardRadiusSmall))
                            .background(if (isSignUp) MaterialTheme.colorScheme.surface else Color.Transparent)
                            .clickable {
                                isSignUp = true
                                viewModel.clearAuthError()
                            }
                            .testTag("tab_signup"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Sign Up",
                            fontWeight = FontWeight.Bold,
                            color = if (isSignUp) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(DesignTokens.SpacingMicro))

            // Quick Fake Credentials Assistant
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(DesignTokens.CardRadiusSmall),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(DesignTokens.SpacingMedium),
                    verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingExtraSmall)
                ) {
                    Text(
                        text = "💡 Try with Fake Accounts",
                        fontWeight = FontWeight.Black,
                        fontSize = DesignTokens.FontSizeBodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Sigmoid supports fully offline mock syncing. Tap an option below to instantly pre-fill a fake identity!",
                        fontSize = DesignTokens.FontSizeCaption,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = DesignTokens.LineHeightCaption
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = DesignTokens.SpacingMicro),
                        horizontalArrangement = Arrangement.spacedBy(DesignTokens.SpacingExtraSmall)
                    ) {
                        val fakeNames = listOf("Satoshi Forecast", "Alpha Trader", "Consensus Queen", "Quantum Mind")
                        val fakeHandles = listOf("@satoshi_predicts", "@alpha_trader", "@consensus_queen", "@quantum_mind")
                        val fakeEmails = listOf("satoshi@sigmoid.ng", "alpha@sigmoid.ng", "queen@sigmoid.ng", "quantum@sigmoid.ng")
                        
                        FilledTonalButton(
                            onClick = {
                                val idx = (0..3).random()
                                if (isSignUp) {
                                    name = fakeNames[idx]
                                    handle = fakeHandles[idx]
                                }
                                email = fakeEmails[idx]
                                password = "password123"
                            },
                            shape = RoundedCornerShape(DesignTokens.ButtonRadius),
                            modifier = Modifier.weight(1f).testTag("quick_fill_fake_btn")
                        ) {
                            Text("Random Fake ID", fontSize = DesignTokens.FontSizeSubLabel, fontWeight = FontWeight.Bold)
                        }
                        
                        FilledTonalButton(
                            onClick = {
                                if (isSignUp) {
                                    name = "John Doe"
                                    handle = "@johndoe"
                                }
                                email = "johndoe@sigmoid.ng"
                                password = "password123"
                            },
                            shape = RoundedCornerShape(DesignTokens.ButtonRadius),
                            modifier = Modifier.weight(1f).testTag("quick_fill_demo_btn")
                        ) {
                            Text("Demo ID", fontSize = DesignTokens.FontSizeSubLabel, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(DesignTokens.SpacingMicro))

            // Text Fields Area
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNormal)
            ) {
                if (isSignUp) {
                    // Name Field
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name") },
                        placeholder = { Text("e.g. Emeka Okafor") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = "Person") },
                        singleLine = true,
                        shape = RoundedCornerShape(DesignTokens.CardRadiusExtraSmall),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_name_field"),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next
                        )
                    )

                    // Handle Field
                    OutlinedTextField(
                        value = handle,
                        onValueChange = { handle = it },
                        label = { Text("Predictor Handle") },
                        placeholder = { Text("e.g. @emeka") },
                        leadingIcon = { Icon(imageVector = Icons.Default.AlternateEmail, contentDescription = "At symbol") },
                        singleLine = true,
                        shape = RoundedCornerShape(DesignTokens.CardRadiusExtraSmall),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_handle_field"),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next
                        )
                    )
                }

                // Email Field
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    placeholder = { Text("e.g. user@sigmoid.ng") },
                    leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = "Email") },
                    singleLine = true,
                    shape = RoundedCornerShape(DesignTokens.CardRadiusExtraSmall),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_email_field"),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )
                )

                // Password Field
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = "Lock") },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (passwordVisible) "Hide Password" else "Show Password"
                            )
                        }
                    },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    shape = RoundedCornerShape(DesignTokens.CardRadiusExtraSmall),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_password_field"),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            if (!authLoading) {
                                if (isSignUp) {
                                    viewModel.signup(email, password, name, handle)
                                } else {
                                    viewModel.login(email, password)
                                }
                            }
                        }
                    )
                )

                // Password Strength Guide (SignUp Only)
                if (isSignUp && password.isNotEmpty()) {
                    val strength = when {
                        password.length < 6 -> "Weak (At least 6 chars)"
                        password.any { it.isDigit() } && password.any { it.isUpperCase() } -> "Strong"
                        else -> "Medium"
                    }
                    val strengthColor = when (strength) {
                        "Strong" -> Color(0xFF10B981)
                        "Medium" -> Color(0xFFF59E0B)
                        else -> Color(0xFFEF4444)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNano),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Password Strength: ",
                            fontSize = DesignTokens.FontSizeCaption,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = strength,
                            fontWeight = FontWeight.Bold,
                            fontSize = DesignTokens.FontSizeCaption,
                            color = strengthColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(DesignTokens.SpacingNano))

            // Action Trigger Button
            Button(
                onClick = {
                    focusManager.clearFocus()
                    if (isSignUp) {
                        viewModel.signup(email, password, name, handle)
                    } else {
                        viewModel.login(email, password)
                    }
                },
                enabled = !authLoading && email.isNotEmpty() && password.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(DesignTokens.ButtonHeight)
                    .testTag("auth_action_btn"),
                shape = RoundedCornerShape(DesignTokens.ButtonRadius),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                if (authLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = if (isSignUp) "Register Foresight Engine" else "Unlock Session Dashboard",
                        fontWeight = FontWeight.Black,
                        fontSize = DesignTokens.FontSizeHeader
                    )
                }
            }

            // Divider or label
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = DesignTokens.SpacingMicro),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNormal)
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    text = "OR CONTINUE WITH",
                    fontSize = DesignTokens.FontSizeLabel,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
            }

            // Sign In with Google Button
            Card(
                onClick = {
                    if (!authLoading) {
                        viewModel.loginWithGoogle()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(DesignTokens.ButtonHeight)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(DesignTokens.ButtonRadius)
                    )
                    .testTag("auth_google_btn"),
                shape = RoundedCornerShape(DesignTokens.ButtonRadius),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    // Google Letter 'G' Visual Mock Icon (Clean vector-drawn inside Row)
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(DesignTokens.CardRadiusMicro))
                            .background(Color(0xFFEA4335)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "G",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(DesignTokens.SpacingNormal))
                    Text(
                        text = "Sign In with Google Account",
                        fontWeight = FontWeight.Bold,
                        fontSize = DesignTokens.FontSizeBodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(DesignTokens.SpacingLarge))

            // SSOT Information Footnote Card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                ),
                shape = RoundedCornerShape(DesignTokens.CardRadiusSmall),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(DesignTokens.SpacingMedium),
                    verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingExtraSmall)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(DesignTokens.SpacingExtraSmall),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Info",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Single Source of Truth (SSOT)",
                            fontWeight = FontWeight.Bold,
                            fontSize = DesignTokens.FontSizeBodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "Authentication seamlessly synchronizes active user data with local Preferences DataStore, Room database (SQLite user caching), and Mock Firestore (remote backups) for reliable offline and real-time support.",
                        fontSize = DesignTokens.FontSizeCaption,
                        lineHeight = DesignTokens.LineHeightCaption,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
