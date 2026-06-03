package com.flowpilot.flowpilotmobile

import androidx.compose.runtime.mutableStateListOf

enum class HistoryType { UPLOAD, CHAT }

data class HistoryItem(
    val id: Long = System.currentTimeMillis(),
    val type: HistoryType,
    val title: String,
    val summary: String,
    val timestamp: Long = System.currentTimeMillis()
)

object AppState {
    val historyItems = mutableStateListOf<HistoryItem>()

    fun addHistory(item: HistoryItem) {
        historyItems.add(0, item)
    }

    fun clearHistory() {
        historyItems.clear()
    }
}
