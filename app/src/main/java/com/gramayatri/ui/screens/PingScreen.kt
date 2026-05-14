package com.gramayatri.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gramayatri.R
import com.gramayatri.ui.theme.*
import com.gramayatri.viewmodel.RouteViewModel
import com.gramayatri.viewmodel.UiState

private data class PingOption(val key: String, val icon: ImageVector, val labelRes: Int)
private val PING_OPTIONS = listOf(
    PingOption("on_bus",  Icons.Default.DirectionsBus, R.string.opt_on_bus),
    PingOption("saw_bus", Icons.Default.Visibility,    R.string.opt_saw_bus),
    PingOption("waiting", Icons.Default.Schedule,      R.string.opt_waiting),
    PingOption("delayed", Icons.Default.Warning,       R.string.opt_delayed),
    PingOption("cancelled", Icons.Default.Cancel,      R.string.opt_cancelled),
    PingOption("morning_cancelled", Icons.Default.WbTwilight, R.string.opt_morning_cancelled),
    PingOption("timing_updated", Icons.Default.Update, R.string.opt_timing_updated),
)

@Composable
fun PingScreen(
    viewModel: RouteViewModel,
    onBack: () -> Unit,
    onSubmitted: () -> Unit
) {
    val routesState by viewModel.routes.collectAsState()
    val username    by viewModel.username.collectAsState()
    val stopStates  by viewModel.stopStates.collectAsState()

    // ── Local form state ──────────────────────────────────────────────────────
    var selectedRouteId   by remember { mutableStateOf<String?>(null) }
    var selectedRouteName by remember { mutableStateOf("") }
    var selectedStopId    by remember { mutableStateOf<String?>(null) }
    var selectedStopName  by remember { mutableStateOf("") }
    var selectedOption    by remember { mutableStateOf<String?>(null) }
    var nameText          by remember { mutableStateOf("") }
    var customMessage     by remember { mutableStateOf("") }

    // Sync name once username loads from DataStore
    LaunchedEffect(username) { if (nameText.isBlank()) nameText = username }

    // Load routes only if not already loaded
    LaunchedEffect(Unit) {
        if (routesState !is UiState.Success) viewModel.loadRoutes()
    }

    // Load stops whenever route selection changes
    LaunchedEffect(selectedRouteId) {
        selectedRouteId?.let { viewModel.loadRouteDetail(it) }
    }

    val routes = (routesState as? UiState.Success)?.data ?: emptyList()
    val stops  = (stopStates  as? UiState.Success)?.data ?: emptyList()

    val canSubmit = selectedRouteId != null && selectedStopId != null && selectedOption != null

    Column(modifier = Modifier.fillMaxSize().background(AppSurface)) {

        // ── Orange hero ───────────────────────────────────────────────────────
        Box(modifier = Modifier.fillMaxWidth().background(Orange)
            .padding(horizontal = 18.dp).padding(top = 44.dp, bottom = 24.dp)) {
            Box(modifier = Modifier.size(100.dp).clip(RoundedCornerShape(50.dp))
                .background(CardWhite.copy(alpha = 0.10f))
                .align(Alignment.TopEnd).offset(x = 20.dp, y = (-10).dp))
            Column {
                IconButton(onClick = onBack, modifier = Modifier.offset(x = (-12).dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = CardWhite)
                }
                Spacer(Modifier.height(4.dp))
                Text(stringResource(R.string.wheres_the_bus), style = MaterialTheme.typography.headlineLarge,
                    color = CardWhite, fontWeight = FontWeight.Black)
                Text(stringResource(R.string.report_location_help),
                    style = MaterialTheme.typography.bodySmall, color = CardWhite.copy(alpha = 0.70f))
            }
        }

        // ── Scrollable form ───────────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(CardWhite)
                .offset(y = (-12).dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // ── Step 1: Route ─────────────────────────────────────────────────
            SectionLabel(stringResource(R.string.select_route))
            if (routes.isEmpty()) {
                Text("Loading routes…", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            } else {
                routes.forEach { route ->
                    PickerRow(
                        label = route.name,
                        selected = route.id == selectedRouteId,
                        onClick = {
                            selectedRouteId   = route.id
                            selectedRouteName = route.name
                            selectedStopId    = null
                            selectedStopName  = ""
                        }
                    )
                }
            }

            // ── Step 2: Stop ──────────────────────────────────────────────────
            if (selectedRouteId != null) {
                SectionLabel(stringResource(R.string.your_current_stop))
                when {
                    stopStates is UiState.Loading ->
                        Row(verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp, color = Orange)
                            Text("Loading stops…", style = MaterialTheme.typography.bodySmall,
                                color = TextMuted)
                        }
                    stops.isEmpty() ->
                        Text("No stops found for this route.", style = MaterialTheme.typography.bodySmall,
                            color = TextMuted)
                    else -> stops.forEach { s ->
                        PickerRow(
                            label = s.stop.name,
                            selected = s.stopId == selectedStopId,
                            onClick = {
                                selectedStopId   = s.stopId
                                selectedStopName = s.stop.name
                            }
                        )
                    }
                }
            }

            // ── Step 3: What did you see? ─────────────────────────────────────
            SectionLabel(stringResource(R.string.what_did_you_see))
            PING_OPTIONS.forEach { opt ->
                val sel = selectedOption == opt.key
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (sel) OrangeLight else AppSurface,
                    modifier = Modifier.fillMaxWidth().clickable { selectedOption = opt.key }
                        .then(if (sel) Modifier.border(2.dp, Orange, RoundedCornerShape(16.dp)) else Modifier)
                ) {
                    Row(modifier = Modifier.padding(13.dp, 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(contentAlignment = Alignment.Center,
                            modifier = Modifier.size(42.dp).clip(RoundedCornerShape(10.dp))
                                .background(if (sel) OrangeLight else AppSurface)) {
                            Icon(opt.icon, null, tint = if (sel) Orange else TextMuted,
                                modifier = Modifier.size(20.dp))
                        }
                        Text(stringResource(opt.labelRes), style = MaterialTheme.typography.bodyMedium,
                            color = if (sel) Orange else TextPrimary, fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.weight(1f))
                        Box(
                            modifier = Modifier.size(20.dp).clip(CircleShape)
                                .background(if (sel) Orange else AppSurface)
                                .then(if (!sel) Modifier.border(2.dp, TextGhost, CircleShape) else Modifier),
                            contentAlignment = Alignment.Center
                        ) {
                            if (sel) Icon(Icons.Default.Check, null, tint = CardWhite,
                                modifier = Modifier.size(11.dp))
                        }
                    }
                }
            }

            // ── Step 4: Your name ─────────────────────────────────────────────
            SectionLabel(stringResource(R.string.your_name))
            OutlinedTextField(
                value = nameText,
                onValueChange = { nameText = it },
                placeholder = { Text("e.g. Rajan K.", color = TextMuted) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = Orange,
                    unfocusedBorderColor = BorderLight,
                    focusedLabelColor    = Orange,
                    focusedTextColor     = TextPrimary,
                    unfocusedTextColor   = TextPrimary
                ),
                leadingIcon = {
                    Box(contentAlignment = Alignment.Center,
                        modifier = Modifier.size(32.dp).clip(CircleShape).background(BlackHero)) {
                        Text(
                            text = nameText.take(1).uppercase().ifEmpty { "?" },
                            fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Orange
                        )
                    }
                }
            )

            // ── Step 5: Custom Message ────────────────────────────────────────
            SectionLabel(stringResource(R.string.additional_info))
            OutlinedTextField(
                value = customMessage,
                onValueChange = { customMessage = it },
                placeholder = { Text(stringResource(R.string.additional_info_hint), color = TextMuted) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 80.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = Orange,
                    unfocusedBorderColor = BorderLight,
                    focusedLabelColor    = Orange,
                    focusedTextColor     = TextPrimary,
                    unfocusedTextColor   = TextPrimary
                )
            )

            // ── Submit ────────────────────────────────────────────────────────
            Spacer(Modifier.height(4.dp))

            // Debug hint shown when form is incomplete
            if (!canSubmit) {
                val missing = buildList {
                    if (selectedRouteId == null) add("route")
                    if (selectedStopId  == null) add("stop")
                    if (selectedOption  == null) add("option")
                }.joinToString(", ")
                Text("Select $missing to continue",
                    style = MaterialTheme.typography.labelMedium, color = TextMuted)
            }

            Button(
                onClick = {
                    viewModel.saveUsername(nameText)
                    viewModel.submitPing(
                        routeId       = selectedRouteId ?: return@Button,
                        atStopId      = selectedStopId  ?: return@Button,
                        reportType    = selectedOption   ?: return@Button,
                        routeName     = selectedRouteName,
                        stopName      = selectedStopName,
                        customMessage = customMessage
                    )
                    onSubmitted()
                },
                enabled = canSubmit,
                colors = ButtonDefaults.buttonColors(
                    containerColor         = Orange,
                    disabledContainerColor = BorderLight,
                    contentColor           = CardWhite,
                    disabledContentColor   = TextMuted
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp)
            ) {
                Text(stringResource(R.string.submit_update), style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Default.Send, null)
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String) =
    Text(text, style = MaterialTheme.typography.titleMedium,
        color = TextPrimary, fontWeight = FontWeight.ExtraBold)

@Composable
private fun PickerRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) OrangeLight else AppSurface,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
            .then(if (selected) Modifier.border(2.dp, Orange, RoundedCornerShape(16.dp)) else Modifier)
    ) {
        Row(modifier = Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.bodyMedium,
                color = if (selected) Orange else TextPrimary, fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f))
            if (selected) Icon(Icons.Default.Check, null, tint = Orange,
                modifier = Modifier.size(16.dp))
        }
    }
}
