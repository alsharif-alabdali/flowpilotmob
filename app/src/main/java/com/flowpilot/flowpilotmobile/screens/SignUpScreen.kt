package com.flowpilot.flowpilotmobile.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowpilot.flowpilotmobile.viewmodel.AuthViewModel
import com.flowpilot.flowpilotmobile.ui.theme.AccentBlue
import com.flowpilot.flowpilotmobile.ui.theme.AccentCyan
import com.flowpilot.flowpilotmobile.ui.theme.BackgroundDark
import com.flowpilot.flowpilotmobile.ui.theme.DividerDark
import com.flowpilot.flowpilotmobile.ui.theme.NegativeRed
import com.flowpilot.flowpilotmobile.ui.theme.PositiveGreen
import com.flowpilot.flowpilotmobile.ui.theme.SurfaceVariantDark
import com.flowpilot.flowpilotmobile.ui.theme.TextMuted
import com.flowpilot.flowpilotmobile.ui.theme.TextPrimary
import com.flowpilot.flowpilotmobile.ui.theme.TextSecondary

@Composable
fun SignUpScreen(
    authViewModel: AuthViewModel,
    onSignUpSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    val uiState          by authViewModel.uiState.collectAsState()
    var username         by remember { mutableStateOf("") }
    var email            by remember { mutableStateOf("") }
    var password         by remember { mutableStateOf("") }
    var confirmPassword  by remember { mutableStateOf("") }
    var showPassword     by remember { mutableStateOf(false) }
    var showConfirmPw    by remember { mutableStateOf(false) }
    var localError       by remember { mutableStateOf<String?>(null) }

    // Clear server error when typing
    LaunchedEffect(username, email, password, confirmPassword) {
        if (uiState.error != null) authViewModel.clearError()
        localError = null
    }

    val displayError = localError ?: uiState.error

    fun submit() {
        if (password != confirmPassword) { localError = "Passwords do not match"; return }
        authViewModel.signUp(username, email, password, onSignUpSuccess)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF020609), BackgroundDark, Color(0xFF060A12))
                )
            )
    ) {
        LazyColumn(
            modifier            = Modifier.fillMaxSize(),
            contentPadding      = PaddingValues(horizontal = 24.dp, vertical = 48.dp),
            verticalArrangement = Arrangement.Center
        ) {
            item {
                // ── Header ───────────────────────────────────────────────────
                Column(
                    modifier            = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(AccentCyan.copy(alpha = 0.15f), AccentBlue.copy(alpha = 0.06f))
                                )
                            )
                            .border(1.5.dp, AccentCyan.copy(alpha = 0.4f), RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("FP", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = AccentCyan)
                    }
                    Spacer(Modifier.height(20.dp))
                    Text(
                        "Create Account",
                        style      = MaterialTheme.typography.headlineMedium,
                        color      = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Join FlowPilot and start your journey",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                Spacer(Modifier.height(36.dp))

                // ── Form card ────────────────────────────────────────────────
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(SurfaceVariantDark.copy(alpha = 0.6f))
                        .border(1.dp, DividerDark, RoundedCornerShape(24.dp))
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Username
                    AuthField(
                        value         = username,
                        onValueChange = { username = it },
                        label         = "Username",
                        placeholder   = "flowpilot_user",
                        leadingIcon   = { Icon(Icons.Default.Person, null, tint = TextMuted, modifier = Modifier.size(20.dp)) },
                        imeAction     = ImeAction.Next
                    )

                    // Email
                    AuthField(
                        value         = email,
                        onValueChange = { email = it },
                        label         = "Email Address",
                        placeholder   = "you@example.com",
                        leadingIcon   = { Icon(Icons.Default.Email, null, tint = TextMuted, modifier = Modifier.size(20.dp)) },
                        keyboardType  = KeyboardType.Email,
                        imeAction     = ImeAction.Next
                    )

                    // Password
                    AuthField(
                        value                = password,
                        onValueChange        = { password = it },
                        label                = "Password",
                        placeholder          = "Min 6 characters",
                        leadingIcon          = { Icon(Icons.Default.Lock, null, tint = TextMuted, modifier = Modifier.size(20.dp)) },
                        trailingIcon         = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    null, tint = TextMuted
                                )
                            }
                        },
                        keyboardType         = KeyboardType.Password,
                        imeAction            = ImeAction.Next,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation()
                    )

                    // Password strength bar
                    if (password.isNotEmpty()) {
                        PasswordStrengthBar(password)
                    }

                    // Confirm password
                    AuthField(
                        value                = confirmPassword,
                        onValueChange        = { confirmPassword = it },
                        label                = "Confirm Password",
                        placeholder          = "Re-enter password",
                        leadingIcon          = { Icon(Icons.Default.Lock, null, tint = TextMuted, modifier = Modifier.size(20.dp)) },
                        trailingIcon         = {
                            IconButton(onClick = { showConfirmPw = !showConfirmPw }) {
                                Icon(
                                    if (showConfirmPw) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    null, tint = TextMuted
                                )
                            }
                        },
                        keyboardType         = KeyboardType.Password,
                        imeAction            = ImeAction.Done,
                        visualTransformation = if (showConfirmPw) VisualTransformation.None else PasswordVisualTransformation()
                    )

                    // Error banner
                    AnimatedVisibility(
                        visible = displayError != null,
                        enter   = fadeIn(),
                        exit    = fadeOut()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(NegativeRed.copy(alpha = 0.08f))
                                .border(1.dp, NegativeRed.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Warning, null, tint = NegativeRed, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                displayError ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = NegativeRed
                            )
                        }
                    }

                    // Create account button
                    val canSubmit = username.isNotBlank() && email.isNotBlank() &&
                        password.isNotBlank() && confirmPassword.isNotBlank() && !uiState.isLoading

                    Button(
                        onClick  = { submit() },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        enabled  = canSubmit,
                        colors   = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                        shape    = RoundedCornerShape(14.dp)
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                color       = BackgroundDark,
                                strokeWidth = 2.dp,
                                modifier    = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Creating account…", color = BackgroundDark, fontWeight = FontWeight.Bold)
                        } else {
                            Text("Create Account", color = BackgroundDark, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }

                Spacer(Modifier.height(28.dp))

                // ── Log in link ──────────────────────────────────────────────
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Text(
                        "Already have an account? ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Text(
                        "Log In",
                        style      = MaterialTheme.typography.bodyMedium,
                        color      = AccentCyan,
                        fontWeight = FontWeight.Bold,
                        modifier   = Modifier.clickable(onClick = onNavigateToLogin)
                    )
                }
            }
        }
    }
}

@Composable
private fun PasswordStrengthBar(password: String) {
    val strength = when {
        password.length >= 12 && password.any { it.isDigit() } && password.any { !it.isLetterOrDigit() } -> 3
        password.length >= 8  && password.any { it.isDigit() }                                           -> 2
        password.length >= 6                                                                               -> 1
        else                                                                                               -> 0
    }
    val (label, color) = when (strength) {
        3    -> "Strong"    to PositiveGreen
        2    -> "Good"      to AccentCyan
        1    -> "Weak"      to NegativeRed
        else -> "Too short" to NegativeRed
    }

    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(3) { i ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (i < strength) color else DividerDark)
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = color)
    }
}
