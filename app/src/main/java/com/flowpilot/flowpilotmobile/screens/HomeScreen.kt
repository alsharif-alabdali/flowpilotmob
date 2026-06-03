package com.flowpilot.flowpilotmobile.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowpilot.flowpilotmobile.ui.theme.AccentBlue
import com.flowpilot.flowpilotmobile.ui.theme.AccentCyan
import com.flowpilot.flowpilotmobile.ui.theme.AccentGlow
import com.flowpilot.flowpilotmobile.ui.theme.BackgroundDark
import com.flowpilot.flowpilotmobile.ui.theme.CardDark
import com.flowpilot.flowpilotmobile.ui.theme.DividerDark
import com.flowpilot.flowpilotmobile.ui.theme.NegativeRed
import com.flowpilot.flowpilotmobile.ui.theme.PositiveGreen
import com.flowpilot.flowpilotmobile.ui.theme.PurpleAccent
import com.flowpilot.flowpilotmobile.ui.theme.SurfaceVariantDark
import com.flowpilot.flowpilotmobile.ui.theme.TextMuted
import com.flowpilot.flowpilotmobile.ui.theme.TextPrimary
import com.flowpilot.flowpilotmobile.ui.theme.TextSecondary
import com.flowpilot.flowpilotmobile.ui.theme.WarnAmber

@Composable
fun HomeScreen() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item { HomeHeader() }
        item { Spacer(Modifier.height(24.dp)) }
        item { SectionLabel("AI Insights") }
        item { Spacer(Modifier.height(12.dp)) }
        item { InsightsBanner() }
        item { Spacer(Modifier.height(28.dp)) }
        item { SectionLabel("Quick Actions") }
        item { Spacer(Modifier.height(12.dp)) }
        item { QuickActionsRow() }
        item { Spacer(Modifier.height(28.dp)) }
        item { SectionLabel("Metrics Overview") }
        item { Spacer(Modifier.height(12.dp)) }
        item { MetricsGrid() }
        item { Spacer(Modifier.height(28.dp)) }
        item { SectionLabel("Market Snapshot") }
        item { Spacer(Modifier.height(12.dp)) }
        item { MarketSnapshotRow() }
        item { Spacer(Modifier.height(28.dp)) }
        item { SectionLabel("Recent Activity") }
        item { Spacer(Modifier.height(12.dp)) }
        item { EmptyActivityCard() }
    }
}

@Composable
private fun HomeHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A1628), BackgroundDark)
                )
            )
            .padding(horizontal = 20.dp, vertical = 32.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text  = "Welcome back",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text       = "FlowPilot",
                        style      = MaterialTheme.typography.displayLarge,
                        color      = TextPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text       = "Mobile",
                        style      = MaterialTheme.typography.displayMedium,
                        color      = AccentCyan,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(SurfaceVariantDark)
                        .border(2.dp, AccentCyan.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector        = Icons.Default.Person,
                        contentDescription = "Profile",
                        tint               = AccentCyan,
                        modifier           = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(AccentCyan.copy(alpha = 0.1f))
                    .border(1.dp, AccentCyan.copy(alpha = 0.25f), RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(AccentGlow)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text       = "AI Engine Online",
                    style      = MaterialTheme.typography.labelMedium,
                    color      = AccentGlow,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text          = text.uppercase(),
        style         = MaterialTheme.typography.labelSmall,
        color         = TextMuted,
        modifier      = Modifier.padding(horizontal = 20.dp),
        letterSpacing = 1.5.sp
    )
}

@Composable
private fun InsightsBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF002E26), Color(0xFF001828))
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        AccentCyan.copy(alpha = 0.45f),
                        AccentBlue.copy(alpha = 0.2f)
                    )
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(AccentCyan.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector        = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint               = AccentCyan,
                    modifier           = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text       = "AI Engine Ready",
                    style      = MaterialTheme.typography.titleMedium,
                    color      = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text  = "Upload a CSV or document and FlowPilot will generate smart summaries, detect trends, and recommend actions.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(AccentCyan.copy(alpha = 0.15f))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text       = "Get Started",
                        style      = MaterialTheme.typography.labelMedium,
                        color      = AccentCyan,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector        = Icons.Default.ArrowForward,
                        contentDescription = null,
                        tint               = AccentCyan,
                        modifier           = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

private data class QuickAction(val icon: ImageVector, val label: String, val tint: Color)

@Composable
private fun QuickActionsRow() {
    val actions = listOf(
        QuickAction(Icons.Default.Upload,     "Upload",  AccentCyan),
        QuickAction(Icons.Default.Chat,       "Chat AI", AccentBlue),
        QuickAction(Icons.Default.TrendingUp, "Markets", WarnAmber),
        QuickAction(Icons.Default.History,    "History", PurpleAccent)
    )
    LazyRow(
        contentPadding        = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(actions.size) { i ->
            val a = actions[i]
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier            = Modifier.width(70.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(a.tint.copy(alpha = 0.1f))
                        .border(1.dp, a.tint.copy(alpha = 0.28f), RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector        = a.icon,
                        contentDescription = a.label,
                        tint               = a.tint,
                        modifier           = Modifier.size(28.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text  = a.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

private data class Metric(
    val icon:  ImageVector,
    val value: String,
    val label: String,
    val sub:   String,
    val color: Color
)

@Composable
private fun MetricsGrid() {
    val metrics = listOf(
        Metric(Icons.Default.Description, "0", "Documents", "uploaded",  AccentCyan),
        Metric(Icons.Default.Chat,        "0", "Chats",     "sessions",  AccentBlue),
        Metric(Icons.Default.AccountTree, "0", "Workflows", "completed", WarnAmber),
        Metric(Icons.Default.Lightbulb,   "0", "Insights",  "generated", PositiveGreen)
    )
    Column(
        modifier            = Modifier.padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(metric = metrics[0], modifier = Modifier.weight(1f))
            MetricCard(metric = metrics[1], modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(metric = metrics[2], modifier = Modifier.weight(1f))
            MetricCard(metric = metrics[3], modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun MetricCard(metric: Metric, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(CardDark)
            .border(1.dp, DividerDark, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(metric.color.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector        = metric.icon,
                    contentDescription = null,
                    tint               = metric.color,
                    modifier           = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text       = metric.value,
                style      = MaterialTheme.typography.displayMedium,
                color      = TextPrimary,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text  = metric.label,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
            Text(
                text  = metric.sub,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
    }
}

private data class MarketItem(
    val symbol: String,
    val name:   String,
    val price:  String,
    val change: String,
    val up:     Boolean
)

@Composable
private fun MarketSnapshotRow() {
    val items = listOf(
        MarketItem("BTC",  "Bitcoin",  "--", "--", true),
        MarketItem("ETH",  "Ethereum", "--", "--", true),
        MarketItem("GOLD", "Gold",     "--", "--", false),
        MarketItem("SPY",  "S&P 500",  "--", "--", true)
    )
    LazyRow(
        contentPadding        = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items.size) { i -> MarketChip(item = items[i]) }
    }
}

@Composable
private fun MarketChip(item: MarketItem) {
    val changeColor = if (item.up) PositiveGreen else NegativeRed
    Box(
        modifier = Modifier
            .width(110.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CardDark)
            .border(1.dp, DividerDark, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Column {
            Text(
                text       = item.symbol,
                style      = MaterialTheme.typography.labelMedium,
                color      = AccentCyan,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text  = item.name,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text       = item.price,
                style      = MaterialTheme.typography.titleMedium,
                color      = TextPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text  = item.change,
                style = MaterialTheme.typography.bodySmall,
                color = changeColor
            )
        }
    }
}

@Composable
private fun EmptyActivityCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(CardDark)
            .border(1.dp, DividerDark, RoundedCornerShape(20.dp))
            .padding(40.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(SurfaceVariantDark),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector        = Icons.Default.Inbox,
                    contentDescription = null,
                    tint               = TextMuted,
                    modifier           = Modifier.size(32.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text       = "No Activity Yet",
                style      = MaterialTheme.typography.titleMedium,
                color      = TextSecondary,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text  = "Your workflow history will appear here",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
    }
}