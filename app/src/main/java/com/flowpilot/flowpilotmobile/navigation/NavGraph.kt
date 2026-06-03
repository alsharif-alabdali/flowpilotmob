package com.flowpilot.flowpilotmobile.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.flowpilot.flowpilotmobile.screens.ChatbotScreen
import com.flowpilot.flowpilotmobile.screens.HistoryScreen
import com.flowpilot.flowpilotmobile.screens.HomeScreen
import com.flowpilot.flowpilotmobile.screens.MarketScreen
import com.flowpilot.flowpilotmobile.screens.SettingsScreen
import com.flowpilot.flowpilotmobile.screens.UploadScreen

@Composable
fun NavGraph(navController: NavHostController, onSignOut: () -> Unit = {}) {
    NavHost(
        navController    = navController,
        startDestination = Screen.Home.route
    ) {
        composable(route = Screen.Home.route)     { HomeScreen() }
        composable(route = Screen.Upload.route)   { UploadScreen() }
        composable(route = Screen.Chatbot.route)  { ChatbotScreen() }
        composable(route = Screen.History.route)  { HistoryScreen() }
        composable(route = Screen.Market.route)   { MarketScreen() }
        composable(route = Screen.Settings.route) { SettingsScreen(onSignOut = onSignOut) }
    }
}
