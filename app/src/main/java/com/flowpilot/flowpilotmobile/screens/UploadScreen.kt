package com.flowpilot.flowpilotmobile.screens

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowpilot.flowpilotmobile.AppState
import com.flowpilot.flowpilotmobile.HistoryItem
import com.flowpilot.flowpilotmobile.HistoryType
import com.flowpilot.flowpilotmobile.api.OpenAiClient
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
import kotlinx.coroutines.launch

@Composable
fun UploadScreen() {
    val context  = LocalContext.current
    val scope    = rememberCoroutineScope()

    var selectedFileName by remember { mutableStateOf<String?>(null) }
    var fileContent      by remember { mutableStateOf<String?>(null) }
    var fileSizeStr      by remember { mutableStateOf("") }
    var analysisResult   by remember { mutableStateOf<String?>(null) }
    var isAnalyzing      by remember { mutableStateOf(false) }
    var errorMessage     by remember { mutableStateOf<String?>(null) }

    fun resetState() {
        selectedFileName = null; fileContent = null; fileSizeStr = ""
        analysisResult = null; errorMessage = null
    }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        selectedFileName = getFileName(context, uri)
        val mime = context.contentResolver.getType(uri) ?: ""
        if (mime == "application/pdf") {
            fileContent  = null
            errorMessage = "PDF files are not yet supported. Please use CSV or TXT."
            return@rememberLauncherForActivityResult
        }
        try {
            val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            if (text != null) {
                fileContent  = text
                fileSizeStr  = formatSize(text.length)
                errorMessage = null
                analysisResult = null
            } else {
                errorMessage = "Could not read file content."
            }
        } catch (e: Exception) {
            errorMessage = "Error reading file: ${e.localizedMessage}"
        }
    }

    LazyColumn(
        modifier       = Modifier.fillMaxSize().background(BackgroundDark),
        contentPadding = PaddingValues(bottom = 40.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp)) {
                Text("Upload & Analyze", style = MaterialTheme.typography.headlineMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                Text("AI-powered file insights", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }

        if (selectedFileName == null) {
            item {
                // Drop zone
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(220.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(AccentCyan.copy(alpha = 0.04f))
                        .border(2.dp, AccentCyan.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                        .clickable { filePicker.launch("*/*") },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Upload, null, tint = AccentCyan, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("Tap to pick a file", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        Text("Supports CSV and TXT files", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                }
            }
            item { Spacer(Modifier.height(20.dp)) }
            item {
                Row(
                    modifier              = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FormatChip("CSV", AccentCyan,  Modifier.weight(1f))
                    FormatChip("TXT", AccentBlue,  Modifier.weight(1f))
                    FormatChip("PDF*", TextMuted,  Modifier.weight(1f))
                }
            }
            item {
                Text(
                    "* PDF support coming soon",
                    style    = MaterialTheme.typography.bodySmall,
                    color    = TextMuted,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }
        } else {
            item {
                FileInfoCard(
                    fileName = selectedFileName!!,
                    fileSize = fileSizeStr,
                    onRemove = { resetState() }
                )
            }

            if (errorMessage != null) {
                item {
                    Spacer(Modifier.height(12.dp))
                    ErrorBanner(errorMessage!!)
                }
            }

            if (fileContent != null) {
                item {
                    Spacer(Modifier.height(20.dp))
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        Text("PREVIEW", style = MaterialTheme.typography.labelSmall, color = TextMuted, letterSpacing = 1.5.sp)
                        Spacer(Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceVariantDark)
                                .border(1.dp, DividerDark, RoundedCornerShape(12.dp))
                                .padding(14.dp)
                        ) {
                            val preview = fileContent!!.take(400) + if (fileContent!!.length > 400) "\n…" else ""
                            Text(
                                preview,
                                style    = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                color    = TextSecondary,
                                maxLines = 12
                            )
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick  = {
                            if (!isAnalyzing) {
                                isAnalyzing    = true
                                analysisResult = null
                                scope.launch {
                                    val result = OpenAiClient.analyze(selectedFileName!!, fileContent!!)
                                    analysisResult = result
                                    isAnalyzing    = false
                                    AppState.addHistory(HistoryItem(
                                        type    = HistoryType.UPLOAD,
                                        title   = "Analysis: ${selectedFileName}",
                                        summary = result.take(120)
                                    ))
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .height(56.dp),
                        colors   = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                        enabled  = !isAnalyzing
                    ) {
                        if (isAnalyzing) {
                            CircularProgressIndicator(color = BackgroundDark, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Text("Analyzing…", color = BackgroundDark, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.AutoAwesome, null, tint = BackgroundDark, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Text("Analyze with AI", color = BackgroundDark, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (analysisResult != null) {
                item {
                    Spacer(Modifier.height(24.dp))
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        Text("ANALYSIS RESULTS", style = MaterialTheme.typography.labelSmall, color = TextMuted, letterSpacing = 1.5.sp)
                        Spacer(Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(CardDark)
                                .border(1.dp, AccentCyan.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                                .padding(16.dp)
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AutoAwesome, null, tint = AccentCyan, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("AI Insights", style = MaterialTheme.typography.titleSmall, color = AccentCyan, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.height(12.dp))
                                Text(analysisResult!!, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun getFileName(context: Context, uri: Uri): String {
    var name = "Unknown file"
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val col = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (col >= 0) name = cursor.getString(col)
        }
    }
    return name
}

private fun formatSize(chars: Int): String = when {
    chars < 1_024        -> "$chars B"
    chars < 1_048_576    -> "${chars / 1_024} KB"
    else                 -> "${chars / 1_048_576} MB"
}

@Composable
private fun FormatChip(label: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier         = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.08f))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = color, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun FileInfoCard(fileName: String, fileSize: String, onRemove: () -> Unit) {
    Row(
        modifier          = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CardDark)
            .border(1.dp, DividerDark, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier         = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(AccentCyan.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Description, null, tint = AccentCyan, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(fileName, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (fileSize.isNotEmpty()) Text(fileSize, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        IconButton(onClick = onRemove) {
            Icon(Icons.Default.Close, "Remove", tint = TextMuted, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun ErrorBanner(message: String) {
    Row(
        modifier          = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(NegativeRed.copy(alpha = 0.08f))
            .border(1.dp, NegativeRed.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Warning, null, tint = NegativeRed, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(message, style = MaterialTheme.typography.bodySmall, color = NegativeRed)
    }
}
