package com.gramayatri.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.gramayatri.R
import com.gramayatri.data.model.Route
import com.gramayatri.ui.theme.*
import com.gramayatri.viewmodel.RouteViewModel
import com.gramayatri.viewmodel.UiState

@Composable
fun RouteListScreen(
    viewModel: RouteViewModel,
    onRouteClick: (Route) -> Unit
) {
    val routesState by viewModel.routes.collectAsState()
    LaunchedEffect(Unit) { viewModel.loadRoutes() }

    Column(modifier = Modifier.fillMaxSize().background(AppSurface)) {

        // ── Dark hero header ──────────────────────────────────────────────────
        Box(modifier = Modifier.fillMaxWidth().background(BlackHero)
            .padding(horizontal = 18.dp).padding(top = 52.dp, bottom = 24.dp)) {

            // Deco circles
            Box(modifier = Modifier.size(130.dp).clip(RoundedCornerShape(65.dp))
                .background(CardWhite.copy(alpha = 0.06f))
                .align(Alignment.TopEnd).offset(x = 30.dp, y = (-20).dp))
            Box(modifier = Modifier.size(80.dp).clip(RoundedCornerShape(40.dp))
                .background(CardWhite.copy(alpha = 0.04f))
                .align(Alignment.BottomEnd).offset(x = 10.dp, y = 20.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    // Live pill
                    Surface(shape = RoundedCornerShape(20.dp), color = Orange.copy(alpha = 0.18f)) {
                        Row(verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)) {
                            Box(modifier = Modifier.size(6.dp).clip(RoundedCornerShape(3.dp))
                                .background(Green))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.live_tracking), style = MaterialTheme.typography.labelSmall,
                                color = Orange, letterSpacing = 1.5.sp)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineLarge,
                        color = CardWhite, fontWeight = FontWeight.Black)
                    Text(stringResource(R.string.app_subtitle),
                        style = MaterialTheme.typography.bodySmall, color = CardWhite.copy(alpha = 0.55f))
                }
                
                // Language toggle
                Surface(
                    shape = RoundedCornerShape(16.dp), 
                    color = CardWhite.copy(alpha = 0.15f),
                    modifier = Modifier.clickable {
                        val currentLocales = AppCompatDelegate.getApplicationLocales()
                        val isKannada = currentLocales.toLanguageTags().contains("kn")
                        val newLocale = if (isKannada) "en" else "kn"
                        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(newLocale))
                    }
                ) {
                    Text(
                        text = "A/ಅ",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = CardWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // ── Route list ────────────────────────────────────────────────────────
        when (val state = routesState) {
            is UiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Orange)
                }
            }
            is UiState.Error -> {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("⚠️", fontSize = 36.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(state.message, style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
            }
            is UiState.Success -> {
                LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Text(stringResource(R.string.choose_route), style = MaterialTheme.typography.labelSmall,
                            color = TextMuted, modifier = Modifier.padding(start = 2.dp, bottom = 4.dp))
                    }
                    items(state.data, key = { it.id }) { route ->
                        RouteCard(route, onClick = { onRouteClick(route) })
                    }
                }
            }
        }
    }
}

@Composable
private fun RouteCard(route: Route, onClick: () -> Unit) {
    Surface(shape = RoundedCornerShape(16.dp), color = CardWhite,
        shadowElevation = 0.dp, modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(14.dp)) {
            Box(contentAlignment = Alignment.Center,
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp))
                    .background(OrangeLight)) {
                Icon(Icons.Default.DirectionsBus, contentDescription = null,
                    tint = Orange, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(route.name, style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary, fontWeight = FontWeight.ExtraBold)
                Text("${route.stops.size} stops",
                    style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null,
                tint = TextGhost, modifier = Modifier.size(18.dp))
        }
    }
}
