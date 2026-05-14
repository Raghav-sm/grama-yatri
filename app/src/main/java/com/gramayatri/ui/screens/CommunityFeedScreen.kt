package com.gramayatri.ui.screens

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gramayatri.R
import com.gramayatri.ui.theme.*
import com.gramayatri.viewmodel.RouteViewModel
import com.gramayatri.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CommunityFeedScreen(viewModel: RouteViewModel, justPinged: Boolean = false) {
    val alertsState by viewModel.alerts.collectAsState()
    
    LaunchedEffect(Unit) { viewModel.loadAlerts() }

    Column(modifier = Modifier.fillMaxSize().background(AppSurface)) {

        // ── Header ────────────────────────────────────────────────────────────
        Box(modifier = Modifier.fillMaxWidth().background(AppSurface)
            .padding(horizontal = 18.dp).padding(top = 48.dp, bottom = 16.dp)) {
            Column {
                Text(stringResource(R.string.community), style = MaterialTheme.typography.labelSmall,
                    color = Orange, letterSpacing = 2.sp)
                Text(stringResource(R.string.live_reports), style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(10.dp))
                // Filter pills
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterPill("Live", active = true)
                    FilterPill("Delays", active = false)
                    FilterPill("Cancellations", active = false)
                }
            }
        }

        LazyColumn(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()) {

            // Success banner (shown right after ping)
            if (justPinged) {
                item {
                    Surface(shape = RoundedCornerShape(18.dp), color = BlackHero,
                        modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(contentAlignment = Alignment.Center,
                                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp))
                                    .background(Green)) {
                                Icon(Icons.Default.Check, null, tint = CardWhite, modifier = Modifier.size(18.dp))
                            }
                            Column {
                                Text("Update submitted!", style = MaterialTheme.typography.titleSmall,
                                    color = CardWhite, fontWeight = FontWeight.ExtraBold)
                                Text("Passengers on this route will see your report",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CardWhite.copy(alpha = 0.50f))
                            }
                        }
                    }
                }
            }

            when (val state = alertsState) {
                is UiState.Loading -> {
                    item {
                        Box(Modifier.fillMaxWidth().padding(32.dp), Alignment.Center) {
                            CircularProgressIndicator(color = Orange)
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Text(state.message, color = TextSecondary, modifier = Modifier.padding(24.dp))
                    }
                }
                is UiState.Success -> {
                    val alerts = state.data
                    if (alerts.isEmpty()) {
                        item {
                            Text(stringResource(R.string.no_alerts_yet), modifier = Modifier.padding(24.dp), color = TextSecondary)
                        }
                    } else {
                        items(alerts, key = { it.id.ifEmpty { it.timestamp.toString() } }) { alert ->
                            val initials = "A"
                            val tag = when(alert.type) {
                                "delayed" -> stringResource(R.string.opt_delayed)
                                "cancelled" -> stringResource(R.string.opt_cancelled)
                                "timing_updated" -> stringResource(R.string.opt_timing_updated)
                                "saw_bus" -> stringResource(R.string.opt_saw_bus)
                                "waiting" -> stringResource(R.string.opt_waiting)
                                else -> stringResource(R.string.opt_on_bus)
                            }
                            val avatarBg = when(alert.type) {
                                "delayed" -> RedLight
                                "cancelled" -> RedLight
                                "saw_bus" -> BlueLight
                                "waiting" -> GreenLight
                                else -> OrangeLight
                            }
                            val avatarColor = when(alert.type) {
                                "delayed" -> RedText
                                "cancelled" -> RedText
                                "saw_bus" -> Blue
                                "waiting" -> GreenText
                                else -> Orange
                            }
                            // Replace the reporter's real name in the message with "Anonymous"
                            val anonMessage = if (alert.reportedBy.isNotBlank())
                                alert.message.replace(alert.reportedBy, "Anonymous")
                            else alert.message

                            FeedCard(
                                initials = initials,
                                avatarColor = avatarColor,
                                avatarBg = avatarBg,
                                name = "Anonymous",
                                time = timeAgo(alert.timestamp),
                                message = anonMessage,
                                confirmed = 1,
                                tag = tag
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterPill(label: String, active: Boolean) {
    Surface(shape = RoundedCornerShape(20.dp), color = if (active) Orange else BlackHero) {
        Text(label, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium, color = CardWhite,
            fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun FeedCard(
    initials: String, avatarColor: androidx.compose.ui.graphics.Color,
    avatarBg: androidx.compose.ui.graphics.Color, name: String, time: String,
    message: String, confirmed: Int, tag: String
) {
    Surface(shape = RoundedCornerShape(18.dp), color = CardWhite, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(13.dp, 13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(contentAlignment = Alignment.Center,
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(avatarBg)) {
                    Text(initials, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = avatarColor)
                }
                Column(Modifier.weight(1f)) {
                    Text(name, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.ExtraBold)
                    Text(time, style = MaterialTheme.typography.labelMedium, color = TextMuted)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(message, style = MaterialTheme.typography.bodySmall, color = TextSecondary, lineHeight = 16.sp)
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = BorderLight, thickness = 1.dp)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(shape = RoundedCornerShape(20.dp), color = GreenLight) {
                    Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.ThumbUp, null, tint = GreenText, modifier = Modifier.size(10.dp))
                        Text("$confirmed confirmed", style = MaterialTheme.typography.labelMedium,
                            color = GreenText, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.weight(1f))
                Surface(shape = RoundedCornerShape(20.dp), color = AppSurface) {
                    Text(tag, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelMedium, color = TextMuted)
                }
            }
        }
    }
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
