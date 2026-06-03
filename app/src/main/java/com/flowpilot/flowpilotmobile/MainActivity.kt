package com.flowpilot.flowpilotmobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.flowpilot.flowpilotmobile.navigation.NavGraph
import com.flowpilot.flowpilotmobile.navigation.Screen
import com.flowpilot.flowpilotmobile.navigation.authNavGraph
import com.flowpilot.flowpilotmobile.screens.SplashScreen
import com.flowpilot.flowpilotmobile.ui.theme.AccentCyan
import com.flowpilot.flowpilotmobile.ui.theme.BackgroundDark
import com.flowpilot.flowpilotmobile.ui.theme.FlowPilotTheme
import com.flowpilot.flowpilotmobile.ui.theme.SurfaceDark
import com.flowpilot.flowpilotmobile.ui.theme.SurfaceVariantDark
import com.flowpilot.flowpilotmobile.ui.theme.TextMuted
import com.flowpilot.flowpilotmobile.viewmodel.AuthViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FlowPilotTheme(darkTheme = true) {
                FlowPilotRoot()
            }
        }
    }
}

// ── Root navigation (auth + main) ─────────────────────────────────────────────

@Composable
fun FlowPilotRoot() {
    val rootNav       = rememberNavController()
    val authViewModel = viewModel<AuthViewModel>()

    fun navigateTo(dest: String) {
        rootNav.navigate(dest) { popUpTo(0) { inclusive = true } }
    }

    NavHost(
        navController    = rootNav,
        startDestination = "splash"
    ) {
        composable("splash") {
            SplashScreen(
                isLoggedIn = authViewModel.isLoggedIn(),
                onNavigate = { dest -> navigateTo(dest) }
            )
        }

        authNavGraph(
            navController = rootNav,
            authViewModel = authViewModel,
            onAuthSuccess = { navigateTo("main") }
        )

        composable("main") {
            FlowPilotApp(
                onSignOut = {
                    authViewModel.signOut()
                    navigateTo("login")
                }
            )
        }
    }
}

// ── Main app (bottom nav + screen nav) ────────────────────────────────────────

@Composable
fun FlowPilotApp(onSignOut: () -> Unit = {}) {
    val navController        = rememberNavController()
    val navBackStackEntry    by navController.currentBackStackEntryAsState()
    val currentDestination   = navBackStackEntry?.destination

    Scaffold(
        containerColor = BackgroundDark,
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceDark,
                tonalElevation = 0.dp
            ) {
                Screen.bottomNavItems.forEach { screen ->
                    val selected = currentDestination?.hierarchy?.any {
                        it.route == screen.route
                    } == true

                    NavigationBarItem(
                        selected = selected,
                        onClick  = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState    = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector        = screen.icon,
                                contentDescription = screen.label
                            )
                        },
                        label = {
                            Text(
                                text  = screen.label,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor   = AccentCyan,
                            selectedTextColor   = AccentCyan,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted,
                            indicatorColor      = SurfaceVariantDark
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavGraph(navController = navController, onSignOut = onSignOut)
        }
    }
}
