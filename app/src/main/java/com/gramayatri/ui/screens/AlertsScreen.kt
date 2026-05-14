package com.gramayatri.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gramayatri.R
import com.gramayatri.data.model.Alert
import com.gramayatri.ui.theme.*
import com.gramayatri.viewmodel.RouteViewModel
import com.gramayatri.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AlertsScreen(viewModel: RouteViewModel) {
    val alertsState by viewModel.alerts.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadAlerts() }

    Column(modifier = Modifier.fillMaxSize().background(AppSurface)) {

        // ── Header ────────────────────────────────────────────────────────────
        Box(modifier = Modifier.fillMaxWidth().background(BlackHero)
            .padding(horizontal = 18.dp).padding(top = 48.dp, bottom = 20.dp)) {
            Box(modifier = Modifier.size(100.dp).clip(RoundedCornerShape(50.dp))
                .background(CardWhite.copy(alpha = 0.05f))
                .align(Alignment.TopEnd).offset(x = 20.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.live_alerts), style = MaterialTheme.typography.labelSmall,
                        color = Orange, letterSpacing = 2.sp)
                    Text(stringResource(R.string.community_reports), style = MaterialTheme.typography.headlineLarge,
                        color = CardWhite, fontWeight = FontWeight.Black)
                    Text(stringResource(R.string.tap_ping_tab),
                        style = MaterialTheme.typography.bodySmall, color = CardWhite.copy(alpha = 0.50f))
                }
                
                IconButton(onClick = { viewModel.clearAlerts() }) {
                    Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.clear_all_alerts), tint = CardWhite.copy(alpha = 0.7f))
                }
            }
        }

        when (val state = alertsState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                CircularProgressIndicator(color = Orange)
            }
            is UiState.Error -> Box(Modifier.fillMaxSize().padding(24.dp), Alignment.Center) {
                Text(state.message, color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
            is UiState.Success -> {
                val alerts = state.data
                if (alerts.isEmpty()) {
                    EmptyAlertsView()
                } else {
                    LazyColumn(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Morning cancelled banner (if any morning_cancelled alerts exist)
                        val hasMorningCancelled = alerts.any { it.type == "morning_cancelled" }
                        if (hasMorningCancelled) {
                            item {
                                MorningCancelledBanner()
                            }
                        }

                        // Pinned info banner
                        item {
                            Surface(shape = RoundedCornerShape(14.dp),
                                color = OrangeLight, modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(Icons.Default.Info, null, tint = Orange, modifier = Modifier.size(16.dp))
                                    Text("Updates auto-refresh in real-time as people submit pings.",
                                        style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                        }
                        items(alerts, key = { it.id.ifEmpty { it.timestamp.toString() } }) { alert ->
                            AlertCard(alert)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AlertCard(alert: Alert) {
    val (icon, color, bgColor) = alertStyle(alert.type)
    val ago = timeAgo(alert.timestamp)

    Surface(shape = RoundedCornerShape(18.dp), color = CardWhite,
        modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(13.dp, 13.dp)) {
            Row(verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {

                // Icon wrap
                Box(contentAlignment = Alignment.Center,
                    modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp))
                        .background(bgColor)) {
                    Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(alert.reportedBy.ifBlank { "Anonymous" },
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary, fontWeight = FontWeight.ExtraBold)
                        Text("·", color = TextMuted)
                        Text(ago, style = MaterialTheme.typography.labelMedium, color = TextMuted)
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(alert.message, style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary, lineHeight = 16.sp)
                }
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = BorderLight, thickness = 1.dp)
            Spacer(Modifier.height(8.dp))

            // Footer chips
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                // Route chip
                if (alert.routeName.isNotBlank()) {
                    Surface(shape = RoundedCornerShape(20.dp), color = AppSurface) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.DirectionsBus, null,
                                tint = TextMuted, modifier = Modifier.size(10.dp))
                            Text(alert.routeName.take(22), style = MaterialTheme.typography.labelMedium,
                                color = TextMuted)
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                // Type chip
                Surface(shape = RoundedCornerShape(20.dp), color = bgColor) {
                    Text(typeLabel(alert.type),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelMedium, color = color,
                        fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun EmptyAlertsView() {
    Box(Modifier.fillMaxSize(), Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)) {
            Box(contentAlignment = Alignment.Center,
                modifier = Modifier.size(80.dp).clip(RoundedCornerShape(24.dp))
                    .background(OrangeLight)) {
                Icon(Icons.Default.Notifications, null, tint = Orange, modifier = Modifier.size(36.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.no_alerts_yet), style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.tap_ping_tab),
                style = MaterialTheme.typography.bodyMedium, color = TextSecondary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

// ── Morning Cancelled Banner ──────────────────────────────────────────────────

@Composable
private fun MorningCancelledBanner() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ), label = "iconPulse"
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFFD32F2F), Color(0xFFB71C1C))
                    ),
                    shape = RoundedCornerShape(18.dp)
                )
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Pulsing warning icon
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .scale(pulseScale)
                        .clip(RoundedCornerShape(14.dp))
                        .background(CardWhite.copy(alpha = 0.18f))
                ) {
                    Icon(
                        Icons.Default.Warning, null,
                        tint = CardWhite, modifier = Modifier.size(26.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.morning_bus_cancelled),
                        style = MaterialTheme.typography.titleSmall,
                        color = CardWhite,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 20.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = CardWhite.copy(alpha = 0.20f)
                    ) {
                        Text(
                            stringResource(R.string.user_reported),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = CardWhite.copy(alpha = 0.90f),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// ── Helpers ───────────────────────────────────────────────────────────────────

private data class AlertStyle(val icon: ImageVector, val color: Color, val bg: Color)

private fun alertStyle(type: String) = when (type) {
    "saw_bus"            -> AlertStyle(Icons.Default.Visibility,    Blue,      BlueLight)
    "waiting"            -> AlertStyle(Icons.Default.Schedule,      GreenText, GreenLight)
    "morning_cancelled"  -> AlertStyle(Icons.Default.WbTwilight,    RedText,   RedLight)
    "cancelled"          -> AlertStyle(Icons.Default.Cancel,        RedText,   RedLight)
    "delayed"            -> AlertStyle(Icons.Default.Warning,       Orange,    OrangeLight)
    else                 -> AlertStyle(Icons.Default.DirectionsBus, Orange,    OrangeLight) // on_bus
}

private fun typeLabel(type: String) = when (type) {
    "saw_bus"           -> "Sighting"
    "waiting"           -> "Waiting"
    "morning_cancelled" -> "Morning Cancelled"
    "cancelled"         -> "Cancelled"
    "delayed"           -> "Delayed"
    else                -> "On Bus"
}

private fun timeAgo(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    val mins = diff / 60_000
    return when {
        mins < 1   -> "just now"
        mins < 60  -> "${mins}m ago"
        mins < 1440 -> "${mins / 60}h ago"
        else       -> SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(timestamp))
    }
}
