package com.flowpilot.flowpilotmobile.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowpilot.flowpilotmobile.AppState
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
fun SettingsScreen(onSignOut: () -> Unit = {}) {
    val context = LocalContext.current
    val prefs   = remember { context.getSharedPreferences("flowpilot_prefs", Context.MODE_PRIVATE) }

    var notifications    by remember { mutableStateOf(prefs.getBoolean("notifications", true)) }
    var autoAnalysis     by remember { mutableStateOf(prefs.getBoolean("auto_analysis", false)) }
    var showClearDialog  by remember { mutableStateOf(false) }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest  = { showClearDialog = false },
            title             = { Text("Clear History", color = TextPrimary) },
            text              = { Text("This will permanently delete all history items.", color = TextSecondary) },
            confirmButton     = {
                TextButton(onClick = { AppState.clearHistory(); showClearDialog = false }) {
                    Text("Clear", color = NegativeRed)
                }
            },
            dismissButton     = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor    = CardDark
        )
    }

    LazyColumn(
        modifier            = Modifier.fillMaxSize().background(BackgroundDark),
        contentPadding      = PaddingValues(bottom = 40.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(AccentCyan.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Settings, null, tint = AccentCyan, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("Settings", style = MaterialTheme.typography.headlineMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                    Text("Configure FlowPilot preferences", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }

        item { SectionHeader("Preferences") }

        item {
            SettingsCard(Modifier.padding(horizontal = 20.dp)) {
                Column {
                    ToggleRow(
                        title    = "Notifications",
                        subtitle = "Get alerts for completed analyses",
                        checked  = notifications,
                        onCheckedChange = {
                            notifications = it
                            prefs.edit().putBoolean("notifications", it).apply()
                        }
                    )
                    HorizontalDivider(color = DividerDark, modifier = Modifier.padding(vertical = 12.dp))
                    ToggleRow(
                        title    = "Auto-Analysis",
                        subtitle = "Automatically analyze files on upload",
                        checked  = autoAnalysis,
                        onCheckedChange = {
                            autoAnalysis = it
                            prefs.edit().putBoolean("auto_analysis", it).apply()
                        }
                    )
                }
            }
        }

        item { SectionHeader("Data Management") }

        item {
            SettingsCard(Modifier.padding(horizontal = 20.dp)) {
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Clear History", style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        Text("Remove all past analyses and chats", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Spacer(Modifier.width(12.dp))
                    OutlinedButton(
                        onClick = { showClearDialog = true },
                        border  = BorderStroke(1.dp, NegativeRed.copy(alpha = 0.5f)),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text("Clear", color = NegativeRed, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        item { SectionHeader("Account") }

        item {
            SettingsCard(Modifier.padding(horizontal = 20.dp)) {
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(NegativeRed.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Logout, null, tint = NegativeRed, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Sign Out", style = MaterialTheme.typography.titleSmall, color = NegativeRed, fontWeight = FontWeight.SemiBold)
                            Text("Return to login screen", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        border  = BorderStroke(1.dp, NegativeRed.copy(alpha = 0.5f)),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text("Sign Out", color = NegativeRed, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        item { SectionHeader("About") }

        item {
            SettingsCard(Modifier.padding(horizontal = 20.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AboutRow("App",          "FlowPilot Mobile")
                    AboutRow("Version",      "1.0.0")
                    AboutRow("AI Model",     "GPT-4o Mini")
                    AboutRow("Market Data",  "CoinGecko API")
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text          = title.uppercase(),
        style         = MaterialTheme.typography.labelSmall,
        color         = TextMuted,
        letterSpacing = 1.5.sp,
        modifier      = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
    )
}

@Composable
private fun SettingsCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardDark)
            .border(1.dp, DividerDark, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) { content() }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier              = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title,    style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall,  color = TextSecondary)
        }
        Switch(
            checked         = checked,
            onCheckedChange = onCheckedChange,
            colors          = SwitchDefaults.colors(
                checkedThumbColor   = BackgroundDark,
                checkedTrackColor   = AccentCyan,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = SurfaceVariantDark
            )
        )
    }
}

@Composable
private fun AboutRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.SemiBold)
    }
}
