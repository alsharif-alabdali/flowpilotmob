package com.flowpilot.flowpilotmobile.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.flowpilot.flowpilotmobile.ui.theme.CardDark
import com.flowpilot.flowpilotmobile.ui.theme.DividerDark
import com.flowpilot.flowpilotmobile.ui.theme.NegativeRed
import com.flowpilot.flowpilotmobile.ui.theme.SurfaceVariantDark
import com.flowpilot.flowpilotmobile.ui.theme.TextMuted
import com.flowpilot.flowpilotmobile.ui.theme.TextPrimary
import com.flowpilot.flowpilotmobile.ui.theme.TextSecondary

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onLoginSuccess: () -> Unit,
    onNavigateToSignUp: () -> Unit
) {
    val uiState      by authViewModel.uiState.collectAsState()
    var email        by remember { mutableStateOf("") }
    var password     by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    LaunchedEffect(email, password) {
        if (uiState.error != null) authViewModel.clearError()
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
                        "Welcome Back",
                        style      = MaterialTheme.typography.headlineMedium,
                        color      = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Sign in to your FlowPilot account",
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
                    // Email
                    AuthField(
                        value          = email,
                        onValueChange  = { email = it },
                        label          = "Email Address",
                        placeholder    = "you@example.com",
                        leadingIcon    = { Icon(Icons.Default.Email, null, tint = TextMuted, modifier = Modifier.size(20.dp)) },
                        keyboardType   = KeyboardType.Email,
                        imeAction      = ImeAction.Next
                    )

                    // Password
                    AuthField(
                        value             = password,
                        onValueChange     = { password = it },
                        label             = "Password",
                        placeholder       = "••••••••",
                        leadingIcon       = { Icon(Icons.Default.Lock, null, tint = TextMuted, modifier = Modifier.size(20.dp)) },
                        trailingIcon      = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    null, tint = TextMuted
                                )
                            }
                        },
                        keyboardType      = KeyboardType.Password,
                        imeAction         = ImeAction.Done,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation()
                    )

                    // Error banner
                    AnimatedVisibility(
                        visible  = uiState.error != null,
                        enter    = fadeIn(),
                        exit     = fadeOut()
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
                                uiState.error ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = NegativeRed
                            )
                        }
                    }

                    // Sign in button
                    Button(
                        onClick  = { authViewModel.signIn(email, password, onLoginSuccess) },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        enabled  = email.isNotBlank() && password.isNotBlank() && !uiState.isLoading,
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
                            Text("Signing in…", color = BackgroundDark, fontWeight = FontWeight.Bold)
                        } else {
                            Text("Sign In", color = BackgroundDark, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // ── Google button ────────────────────────────────────────────
                OutlinedButton(
                    onClick        = { /* Google Sign-In — add Firebase Google Auth here */ },
                    modifier       = Modifier.fillMaxWidth().height(52.dp),
                    border         = BorderStroke(1.dp, DividerDark),
                    shape          = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(CardDark),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("G", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = AccentCyan)
                    }
                    Spacer(Modifier.width(12.dp))
                    Text("Continue with Google", color = TextSecondary, fontSize = 15.sp)
                }

                Spacer(Modifier.height(28.dp))

                // ── Sign up link ─────────────────────────────────────────────
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Text(
                        "Don't have an account? ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Text(
                        "Sign Up",
                        style     = MaterialTheme.typography.bodyMedium,
                        color     = AccentCyan,
                        fontWeight = FontWeight.Bold,
                        modifier  = Modifier.clickable(onClick = onNavigateToSignUp)
                    )
                }
            }
        }
    }
}

// ── Shared auth field ─────────────────────────────────────────────────────────

@Composable
internal fun AuthField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    OutlinedTextField(
        value                = value,
        onValueChange        = onValueChange,
        modifier             = Modifier.fillMaxWidth(),
        label                = { Text(label, style = MaterialTheme.typography.bodySmall) },
        placeholder          = { Text(placeholder, color = TextMuted, style = MaterialTheme.typography.bodyMedium) },
        leadingIcon          = leadingIcon,
        trailingIcon         = trailingIcon,
        singleLine           = true,
        visualTransformation = visualTransformation,
        keyboardOptions      = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        colors               = OutlinedTextFieldDefaults.colors(
            focusedBorderColor     = AccentCyan,
            unfocusedBorderColor   = DividerDark,
            focusedLabelColor      = AccentCyan,
            unfocusedLabelColor    = TextMuted,
            focusedTextColor       = TextPrimary,
            unfocusedTextColor     = TextPrimary,
            cursorColor            = AccentCyan,
            focusedLeadingIconColor   = AccentCyan,
            unfocusedLeadingIconColor = TextMuted
        )
    )
}
