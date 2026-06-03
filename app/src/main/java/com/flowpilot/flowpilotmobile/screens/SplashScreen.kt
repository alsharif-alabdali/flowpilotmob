package com.flowpilot.flowpilotmobile.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowpilot.flowpilotmobile.ui.theme.AccentBlue
import com.flowpilot.flowpilotmobile.ui.theme.AccentCyan
import com.flowpilot.flowpilotmobile.ui.theme.BackgroundDark
import com.flowpilot.flowpilotmobile.ui.theme.TextMuted
import com.flowpilot.flowpilotmobile.ui.theme.TextPrimary
import com.flowpilot.flowpilotmobile.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(isLoggedIn: Boolean, onNavigate: (String) -> Unit) {
    val scale = remember { Animatable(0.55f) }
    val alpha = remember { Animatable(0f) }
    var activeDot by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        launch {
            scale.animateTo(
                1f,
                animationSpec = spring(Spring.DampingRatioLowBouncy, Spring.StiffnessLow)
            )
        }
        launch {
            alpha.animateTo(1f, animationSpec = tween(700))
        }
        // Cycle dots during the wait
        repeat(6) {
            delay(280)
            activeDot = (activeDot + 1) % 3
        }
        delay(120)
        onNavigate(if (isLoggedIn) "main" else "login")
    }

    Box(
        modifier         = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF020609), BackgroundDark))
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier            = Modifier
                .scale(scale.value)
                .alpha(alpha.value),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Logo mark
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(RoundedCornerShape(34.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(AccentCyan.copy(alpha = 0.18f), AccentBlue.copy(alpha = 0.08f))
                        )
                    )
                    .border(1.5.dp, AccentCyan.copy(alpha = 0.45f), RoundedCornerShape(34.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "FP",
                    fontSize   = 40.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color      = AccentCyan
                )
            }

            Spacer(Modifier.height(28.dp))

            Text(
                "FlowPilot",
                style      = MaterialTheme.typography.displaySmall,
                color      = TextPrimary,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                "Mobile",
                style      = MaterialTheme.typography.titleLarge,
                color      = AccentCyan,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))

            Text(
                "AI-Powered Workflow Intelligence",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Spacer(Modifier.height(52.dp))

            // Loading dots
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) { i ->
                    Box(
                        modifier = Modifier
                            .size(if (activeDot == i) 10.dp else 7.dp)
                            .clip(CircleShape)
                            .background(
                                if (activeDot == i) AccentCyan else AccentCyan.copy(alpha = 0.2f)
                            )
                    )
                }
            }
        }

        // Version tag
        Text(
            "v1.0.0",
            style    = MaterialTheme.typography.labelSmall,
            color    = TextMuted,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 36.dp)
        )
    }
}
