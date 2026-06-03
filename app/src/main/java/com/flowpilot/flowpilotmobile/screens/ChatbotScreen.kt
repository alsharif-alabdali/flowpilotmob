package com.flowpilot.flowpilotmobile.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.flowpilot.flowpilotmobile.AppState
import com.flowpilot.flowpilotmobile.HistoryItem
import com.flowpilot.flowpilotmobile.HistoryType
import com.flowpilot.flowpilotmobile.api.OpenAiClient
import com.flowpilot.flowpilotmobile.models.ChatMessage
import com.flowpilot.flowpilotmobile.ui.theme.AccentBlue
import com.flowpilot.flowpilotmobile.ui.theme.BackgroundDark
import com.flowpilot.flowpilotmobile.ui.theme.CardDark
import com.flowpilot.flowpilotmobile.ui.theme.DividerDark
import com.flowpilot.flowpilotmobile.ui.theme.PositiveGreen
import com.flowpilot.flowpilotmobile.ui.theme.SurfaceDark
import com.flowpilot.flowpilotmobile.ui.theme.SurfaceVariantDark
import com.flowpilot.flowpilotmobile.ui.theme.TextMuted
import com.flowpilot.flowpilotmobile.ui.theme.TextPrimary
import com.flowpilot.flowpilotmobile.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun ChatbotScreen() {
    var messages  by remember { mutableStateOf(listOf<ChatMessage>()) }
    var inputText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val scope     = rememberCoroutineScope()
    val listState = rememberLazyListState()

    fun sendMessage() {
        val text = inputText.trim()
        if (text.isBlank() || isLoading) return
        messages  = messages + ChatMessage(content = text, isUser = true)
        inputText = ""
        isLoading = true
        scope.launch {
            val reply = OpenAiClient.chat(messages)
            messages  = messages + ChatMessage(content = reply, isUser = false)
            isLoading = false
            AppState.addHistory(HistoryItem(type = HistoryType.CHAT, title = text.take(60), summary = reply.take(120)))
            if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(BackgroundDark)) {
        // Header
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .background(SurfaceDark)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier         = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AccentBlue.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.AutoAwesome, null, tint = AccentBlue, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("FlowPilot AI", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(PositiveGreen))
                    Spacer(Modifier.width(6.dp))
                    Text("Online", style = MaterialTheme.typography.bodySmall, color = PositiveGreen)
                }
            }
        }
        HorizontalDivider(color = DividerDark)

        // Messages area
        if (messages.isEmpty() && !isLoading) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier            = Modifier.padding(40.dp)
                ) {
                    Icon(
                        Icons.Default.AutoAwesome,
                        null,
                        tint     = AccentBlue.copy(alpha = 0.35f),
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text("Ask me anything", style = MaterialTheme.typography.titleLarge, color = TextSecondary, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "I can help you analyze data,\nexplain trends, and suggest workflows.",
                        style     = MaterialTheme.typography.bodyMedium,
                        color     = TextMuted,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(32.dp))
                    listOf("Analyze my CSV data", "Explain market trends", "Workflow optimization tips")
                        .forEach { suggestion ->
                            SuggestionChip(suggestion) { inputText = suggestion }
                            Spacer(Modifier.height(8.dp))
                        }
                }
            }
        } else {
            LazyColumn(
                state          = listState,
                modifier       = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(messages, key = { it.timestamp }) { msg ->
                    ChatBubble(msg)
                }
                if (isLoading) {
                    item { TypingIndicator() }
                }
            }

            LaunchedEffect(messages.size, isLoading) {
                val target = if (isLoading) messages.size else (messages.size - 1).coerceAtLeast(0)
                if (messages.isNotEmpty() || isLoading) listState.animateScrollToItem(target)
            }
        }

        HorizontalDivider(color = DividerDark)

        // Input row
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .background(SurfaceDark)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            OutlinedTextField(
                value         = inputText,
                onValueChange = { inputText = it },
                modifier      = Modifier.weight(1f),
                placeholder   = { Text("Ask FlowPilot AI...", color = TextMuted) },
                minLines      = 1,
                maxLines      = 4,
                colors        = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = AccentBlue.copy(alpha = 0.6f),
                    unfocusedBorderColor = DividerDark,
                    focusedTextColor     = TextPrimary,
                    unfocusedTextColor   = TextPrimary,
                    cursorColor          = AccentBlue
                ),
                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { sendMessage() })
            )
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (inputText.isNotBlank() && !isLoading) AccentBlue else SurfaceVariantDark)
                    .clickable(enabled = inputText.isNotBlank() && !isLoading) { sendMessage() },
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = TextMuted, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                } else {
                    Icon(
                        Icons.Default.Send,
                        "Send",
                        tint     = if (inputText.isNotBlank()) Color.White else TextMuted,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    val isUser = message.isUser
    Row(
        modifier              = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            Box(
                modifier         = Modifier.size(32.dp).clip(CircleShape).background(AccentBlue.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.AutoAwesome, null, tint = AccentBlue, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.width(8.dp))
        }
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(
                    RoundedCornerShape(
                        topStart    = 16.dp,
                        topEnd      = 16.dp,
                        bottomStart = if (isUser) 16.dp else 4.dp,
                        bottomEnd   = if (isUser) 4.dp else 16.dp
                    )
                )
                .background(if (isUser) AccentBlue else CardDark)
                .border(
                    1.dp,
                    if (isUser) Color.Transparent else DividerDark,
                    RoundedCornerShape(
                        topStart    = 16.dp,
                        topEnd      = 16.dp,
                        bottomStart = if (isUser) 16.dp else 4.dp,
                        bottomEnd   = if (isUser) 4.dp else 16.dp
                    )
                )
                .padding(12.dp)
        ) {
            Text(
                text  = message.content,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isUser) Color.White else TextPrimary
            )
        }
    }
}

@Composable
private fun TypingIndicator() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier         = Modifier.size(32.dp).clip(CircleShape).background(AccentBlue.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.AutoAwesome, null, tint = AccentBlue, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(CardDark)
                .border(1.dp, DividerDark, RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            CircularProgressIndicator(color = AccentBlue, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun SuggestionChip(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceVariantDark)
            .border(1.dp, DividerDark, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(text, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}
