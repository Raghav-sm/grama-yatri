package com.gramayatri.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.PersonPin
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
import com.gramayatri.data.model.StopUiState
import com.gramayatri.ui.components.StopTimelineCard
import com.gramayatri.ui.theme.*
import com.gramayatri.viewmodel.RouteViewModel
import com.gramayatri.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteDetailScreen(
    routeId: String,
    routeName: String,
    viewModel: RouteViewModel,
    onBack: () -> Unit,
    onPingClick: (routeId: String) -> Unit
) {
    val stopStates by viewModel.stopStates.collectAsState()
    LaunchedEffect(routeId) { viewModel.loadRouteDetail(routeId) }

    Column(modifier = Modifier.fillMaxSize().background(AppSurface)) {

        // ── Dark hero header ──────────────────────────────────────────────────
        Box(modifier = Modifier.fillMaxWidth().background(BlackHero)
            .padding(horizontal = 18.dp).padding(top = 44.dp, bottom = 20.dp)) {

            Box(modifier = Modifier.size(110.dp).clip(RoundedCornerShape(55.dp))
                .background(CardWhite.copy(alpha = 0.06f))
                .align(Alignment.TopEnd).offset(x = 24.dp, y = (-10).dp))

            Column {
                IconButton(onClick = onBack,
                    modifier = Modifier.offset(x = (-12).dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back",
                        tint = CardWhite)
                }
                Spacer(Modifier.height(4.dp))
                // Live pill
                Surface(shape = RoundedCornerShape(20.dp), color = Orange.copy(alpha = 0.18f)) {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)) {
                        Box(modifier = Modifier.size(6.dp).clip(RoundedCornerShape(3.dp))
                            .background(Green))
                        Spacer(Modifier.width(6.dp))
                        Text("LIVE", style = MaterialTheme.typography.labelSmall,
                            color = Orange, letterSpacing = 1.5.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(routeName, style = MaterialTheme.typography.headlineLarge,
                    color = CardWhite, fontWeight = FontWeight.Black)
            }
        }

        when (val state = stopStates) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                CircularProgressIndicator(color = Orange)
            }
            is UiState.Error -> Box(Modifier.fillMaxSize().padding(24.dp), Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("⚠️", fontSize = 36.sp)
                    Spacer(Modifier.height(12.dp))
                    Text(state.message, style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }
            is UiState.Success -> {
                val stops = state.data
                val busHere = stops.firstOrNull { it.isBusHere }
                val nextStop = stops.firstOrNull { !it.isBusHere && !it.busAlreadyPassed }

                LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // ETA Strip
                    item { EtaStrip(stops, busHere, nextStop) }

                    // Section header
                    item {
                        Row(modifier = Modifier.fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(R.string.route_stops), style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary, fontWeight = FontWeight.ExtraBold)
                            Text("${stops.size} stops", style = MaterialTheme.typography.labelMedium,
                                color = Orange, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Timeline
                    itemsIndexed(stops, key = { _, s -> s.stopId }) { i, stop ->
                        StopTimelineCard(state = stop, isLast = i == stops.lastIndex)
                    }

                    // Ping button
                    item {
                        Spacer(Modifier.height(20.dp))
                        PingButton(
                            modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                            onClick = { onPingClick(routeId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EtaStrip(
    stops: List<StopUiState>,
    busHere: StopUiState?,
    nextStop: StopUiState?
) {
    val displayStop = nextStop ?: busHere
    val etaMinutes: Int? = when {
        busHere == null -> null
        nextStop == null -> 0
        else -> {
            val busIdx = stops.indexOfFirst { it.isBusHere }
            val nextIdx = stops.indexOfFirst { !it.isBusHere && !it.busAlreadyPassed }
            if (busIdx == -1 || nextIdx == -1) null
            else (busIdx until nextIdx).sumOf { stops[it].stop.avg_travel_time_to_next }
        }
    }

    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp)) {
        Surface(shape = RoundedCornerShape(22.dp),
            color = if (etaMinutes != null) Orange else TextMuted.copy(alpha = 0.2f),
            modifier = Modifier.fillMaxWidth()) {

            Box {
                // Deco circle
                Box(modifier = Modifier.size(70.dp).clip(RoundedCornerShape(35.dp))
                    .background(CardWhite.copy(alpha = 0.10f))
                    .align(Alignment.TopEnd).offset(x = 10.dp, y = (-10).dp))

                Row(modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically) {

                    // Big ETA number
                    Text(
                        text = if (etaMinutes != null) "$etaMinutes" else "--",
                        style = MaterialTheme.typography.displayLarge,
                        color = CardWhite,
                        fontWeight = FontWeight.Black,
                        fontSize = 52.sp
                    )

                    Spacer(Modifier.width(14.dp))

                    Column {
                        Text(
                            text = stringResource(R.string.min_away),
                            style = MaterialTheme.typography.labelSmall,
                            color = CardWhite.copy(alpha = 0.70f),
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = displayStop?.stop?.name ?: "No live data",
                            style = MaterialTheme.typography.titleLarge,
                            color = CardWhite,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.widthIn(max = 160.dp)
                        )
                        if (busHere?.reportedBy != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.PersonPin, contentDescription = null,
                                    tint = CardWhite.copy(alpha = 0.60f),
                                    modifier = Modifier.size(11.dp))
                                Spacer(Modifier.width(3.dp))
                                Text(text = busHere.reportedBy,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CardWhite.copy(alpha = 0.60f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PingButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(shape = RoundedCornerShape(18.dp), color = BlackHero, modifier = modifier) {
        Row(modifier = Modifier.fillMaxWidth().padding(15.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.report_bus_location), style = MaterialTheme.typography.titleLarge,
                color = CardWhite, fontWeight = FontWeight.ExtraBold)
            Box(contentAlignment = Alignment.Center,
                modifier = Modifier.size(32.dp).clip(RoundedCornerShape(10.dp))
                    .background(Orange)) {
                Icon(Icons.Default.DirectionsBus, contentDescription = null,
                    tint = CardWhite, modifier = Modifier.size(16.dp))
            }
        }
    }
    // Wrap in a Button for proper ripple
    run {
        Box(modifier = modifier.clip(RoundedCornerShape(18.dp))
            .background(BlackHero)
            .then(Modifier)) { }
    }
}
