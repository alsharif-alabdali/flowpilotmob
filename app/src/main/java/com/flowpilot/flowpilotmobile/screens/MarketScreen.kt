package com.flowpilot.flowpilotmobile.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flowpilot.flowpilotmobile.data.AssetType
import com.flowpilot.flowpilotmobile.data.MarketItem
import com.flowpilot.flowpilotmobile.viewmodel.MarketUiState
import com.flowpilot.flowpilotmobile.viewmodel.MarketViewModel
import com.flowpilot.flowpilotmobile.ui.theme.AccentBlue
import com.flowpilot.flowpilotmobile.ui.theme.AccentCyan
import com.flowpilot.flowpilotmobile.ui.theme.BackgroundDark
import com.flowpilot.flowpilotmobile.ui.theme.CardDark
import com.flowpilot.flowpilotmobile.ui.theme.DividerDark
import com.flowpilot.flowpilotmobile.ui.theme.NegativeRed
import com.flowpilot.flowpilotmobile.ui.theme.PositiveGreen
import com.flowpilot.flowpilotmobile.ui.theme.SurfaceVariantDark
import com.flowpilot.flowpilotmobile.ui.theme.TextMuted
import com.flowpilot.flowpilotmobile.ui.theme.TextPrimary
import com.flowpilot.flowpilotmobile.ui.theme.TextSecondary
import com.flowpilot.flowpilotmobile.ui.theme.WarnAmber

@Composable
fun MarketScreen(vm: MarketViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()

    LazyColumn(
        modifier       = Modifier.fillMaxSize().background(BackgroundDark),
        contentPadding = PaddingValues(bottom = 40.dp)
    ) {
        item { MarketHeader(state, onRefresh = { vm.refresh() }) }

        when {
            state.isLoading -> {
                item {
                    Box(
                        modifier         = Modifier.fillMaxWidth().padding(vertical = 80.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = AccentCyan, strokeWidth = 2.dp, modifier = Modifier.size(36.dp))
                            Spacer(Modifier.height(16.dp))
                            Text("Fetching market data…", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                    }
                }
            }

            state.error != null -> {
                item { ErrorCard(message = state.error!!, onRetry = { vm.refresh() }) }
            }

            state.items.isNotEmpty() -> {
                val crypto     = state.items.filter { it.type == AssetType.CRYPTO }
                val forex      = state.items.filter { it.type == AssetType.FOREX }
                val traditional = state.items.filter { it.type == AssetType.COMMODITY || it.type == AssetType.INDEX }

                if (crypto.isNotEmpty()) {
                    item { SectionTitle("Cryptocurrency", isLive = true) }
                    item { Spacer(Modifier.height(10.dp)) }
                    items(crypto) { item -> AssetCard(item); Spacer(Modifier.height(10.dp)) }
                }

                if (forex.isNotEmpty()) {
                    item { Spacer(Modifier.height(8.dp)) }
                    item { SectionTitle("Forex", isLive = true) }
                    item { Spacer(Modifier.height(10.dp)) }
                    items(forex) { item -> AssetCard(item); Spacer(Modifier.height(10.dp)) }
                }

                if (traditional.isNotEmpty()) {
                    item { Spacer(Modifier.height(8.dp)) }
                    item { SectionTitle("Traditional Markets", isLive = false) }
                    item { Spacer(Modifier.height(10.dp)) }
                    items(traditional) { item -> AssetCard(item); Spacer(Modifier.height(10.dp)) }
                }

                item { Spacer(Modifier.height(8.dp)) }
                item { DataSourceNote() }
            }
        }
    }
}

// ─── Header ──────────────────────────────────────────────────────────────────

@Composable
private fun MarketHeader(state: MarketUiState, onRefresh: () -> Unit) {
    Row(
        modifier              = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Column {
            Text(
                "Market Overview",
                style      = MaterialTheme.typography.headlineMedium,
                color      = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            if (state.lastUpdated.isNotEmpty()) {
                Text(
                    "Updated ${state.lastUpdated}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            } else if (!state.isLoading) {
                Text("Pull to refresh", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
        }
        IconButton(onClick = onRefresh, enabled = !state.isLoading) {
            Icon(
                Icons.Default.Refresh,
                contentDescription = "Refresh",
                tint     = if (state.isLoading) TextMuted else AccentCyan,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// ─── Section label ────────────────────────────────────────────────────────────

@Composable
private fun SectionTitle(title: String, isLive: Boolean) {
    Row(
        modifier          = Modifier.padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title.uppercase(),
            style         = MaterialTheme.typography.labelSmall,
            color         = TextMuted,
            letterSpacing = 1.5.sp
        )
        Spacer(Modifier.width(8.dp))
        LiveBadge(isLive)
    }
}

@Composable
private fun LiveBadge(isLive: Boolean) {
    val (label, tint, bg) = if (isLive)
        Triple("LIVE",  PositiveGreen,  PositiveGreen.copy(alpha = 0.12f))
    else
        Triple("DEMO", WarnAmber,       WarnAmber.copy(alpha = 0.12f))

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = tint, fontWeight = FontWeight.ExtraBold, fontSize = 9.sp)
    }
}

// ─── Asset card ───────────────────────────────────────────────────────────────

@Composable
private fun AssetCard(item: MarketItem) {
    val isUp        = item.change24h >= 0
    val changeColor = if (isUp) PositiveGreen else NegativeRed
    val accentColor = when (item.type) {
        AssetType.CRYPTO    -> AccentCyan
        AssetType.FOREX     -> AccentBlue
        AssetType.COMMODITY -> WarnAmber
        AssetType.INDEX     -> WarnAmber
    }

    val animatedBorder by animateColorAsState(
        targetValue = if (isUp) PositiveGreen.copy(alpha = 0.15f) else NegativeRed.copy(alpha = 0.12f),
        animationSpec = tween(600),
        label = "borderAnim"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(CardDark)
            .border(1.dp, animatedBorder, RoundedCornerShape(18.dp))
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        // Symbol badge + name
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accentColor.copy(alpha = 0.1f))
                    .border(1.dp, accentColor.copy(alpha = 0.2f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    item.symbol.take(3),
                    style      = MaterialTheme.typography.labelSmall,
                    color      = accentColor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize   = 11.sp
                )
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(item.name, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    if (!item.isLive) {
                        Spacer(Modifier.width(6.dp))
                        LiveBadge(isLive = false)
                    }
                }
                Text(
                    item.symbol,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }

        // Price + change
        Column(horizontalAlignment = Alignment.End) {
            Text(
                formatPrice(item),
                style      = MaterialTheme.typography.titleMedium,
                color      = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            if (item.change24h != 0.0) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector        = if (isUp) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                        contentDescription = null,
                        tint               = changeColor,
                        modifier           = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        "${if (isUp) "+" else ""}${"%.2f".format(item.change24h)}%",
                        style      = MaterialTheme.typography.bodySmall,
                        color      = changeColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            } else {
                Text("—", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
        }
    }
}

// ─── Error card ───────────────────────────────────────────────────────────────

@Composable
private fun ErrorCard(message: String, onRetry: () -> Unit) {
    Column(
        modifier            = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(NegativeRed.copy(alpha = 0.07f))
            .border(1.dp, NegativeRed.copy(alpha = 0.28f), RoundedCornerShape(18.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.Warning, null, tint = NegativeRed, modifier = Modifier.size(28.dp))
        Spacer(Modifier.height(10.dp))
        Text("Could not load market data", style = MaterialTheme.typography.titleSmall, color = NegativeRed, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Text(message, style = MaterialTheme.typography.bodySmall, color = NegativeRed.copy(alpha = 0.7f))
        Spacer(Modifier.height(14.dp))
        TextButton(onClick = onRetry) {
            Text("Retry", color = AccentCyan, fontWeight = FontWeight.Bold)
        }
    }
}

// ─── Footer note ──────────────────────────────────────────────────────────────

@Composable
private fun DataSourceNote() {
    HorizontalDivider(color = DividerDark, modifier = Modifier.padding(horizontal = 20.dp))
    Spacer(Modifier.height(12.dp))
    Text(
        "Crypto & forex prices via CoinGecko (free API). " +
            "EUR/USD is derived from BTC cross-rates. " +
            "Traditional market values are demo data.",
        style    = MaterialTheme.typography.bodySmall,
        color    = TextMuted,
        modifier = Modifier.padding(horizontal = 20.dp),
        lineHeight = 18.sp
    )
}

// ─── Helpers ─────────────────────────────────────────────────────────────────

private fun formatPrice(item: MarketItem): String = when (item.type) {
    AssetType.FOREX     -> "%.4f".format(item.price)
    AssetType.CRYPTO    -> "$${"%,.2f".format(item.price)}"
    AssetType.COMMODITY,
    AssetType.INDEX     -> "$${"%,.2f".format(item.price)}"
}
