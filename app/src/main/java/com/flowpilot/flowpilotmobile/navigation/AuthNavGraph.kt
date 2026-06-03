package com.flowpilot.flowpilotmobile.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.flowpilot.flowpilotmobile.screens.LoginScreen
import com.flowpilot.flowpilotmobile.screens.SignUpScreen
import com.flowpilot.flowpilotmobile.viewmodel.AuthViewModel

fun NavGraphBuilder.authNavGraph(
    navController: NavController,
    authViewModel: AuthViewModel,
    onAuthSuccess: () -> Unit
) {
    composable("login") {
        LoginScreen(
            authViewModel      = authViewModel,
            onLoginSuccess     = onAuthSuccess,
            onNavigateToSignUp = { navController.navigate("signup") }
        )
    }
    composable("signup") {
        SignUpScreen(
            authViewModel     = authViewModel,
            onSignUpSuccess   = onAuthSuccess,
            onNavigateToLogin = { navController.popBackStack() }
        )
    }
}
