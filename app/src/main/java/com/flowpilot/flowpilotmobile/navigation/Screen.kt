package com.flowpilot.flowpilotmobile.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Upload
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val label: String,
    val icon:  ImageVector
) {
    object Home     : Screen("home",     "Home",     Icons.Default.Home)
    object Upload   : Screen("upload",   "Upload",   Icons.Default.Upload)
    object Chatbot  : Screen("chatbot",  "Chat",     Icons.Default.Chat)
    object History  : Screen("history",  "History",  Icons.Default.History)
    object Market   : Screen("market",   "Market",   Icons.Default.TrendingUp)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)

    companion object {
        val bottomNavItems = listOf(Home, Upload, Chatbot, History, Market, Settings)
    }
}