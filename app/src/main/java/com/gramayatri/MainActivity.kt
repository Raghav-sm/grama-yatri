package com.gramayatri

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.gramayatri.ui.screens.*
import com.gramayatri.ui.theme.*
import com.gramayatri.viewmodel.RouteViewModel

data class NavItem(val label: String, val icon: ImageVector, val route: String)

class MainActivity : AppCompatActivity() {

    private val notifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* granted or denied — app works either way */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestNotificationPermission()
        setContent {
            GramaYatriTheme {
                GramaYatriMain()
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}

@Composable
fun GramaYatriMain() {
    val navController = rememberNavController()
    val viewModel: RouteViewModel = viewModel()
    var justPinged by remember { mutableStateOf(false) }

    val navItems = listOf(
        NavItem("Route",   Icons.Default.DirectionsBus, "route_list"),
        NavItem("Ping",    Icons.Default.LocationOn,    "ping"),
        NavItem("Feed",    Icons.Default.People,        "feed"),
        NavItem("Alerts",  Icons.Default.Notifications, "alerts"),
    )

    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route

    // Show bottom nav only on top-level destinations
    val topLevel = setOf("route_list", "ping", "feed", "alerts")
    val showNav = topLevel.any { currentRoute?.startsWith(it) == true }

    Scaffold(
        containerColor = AppSurface,
        bottomBar = {
            if (showNav) {
                NavigationBar(containerColor = CardWhite, tonalElevation = 0.dp) {
                    navItems.forEach { item ->
                        val selected = currentRoute?.startsWith(item.route) == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { 
                                val labelText = when(item.label) {
                                    "Route" -> stringResource(R.string.tab_route)
                                    "Ping" -> stringResource(R.string.tab_ping)
                                    "Feed" -> stringResource(R.string.tab_feed)
                                    else -> stringResource(R.string.tab_alerts)
                                }
                                Text(labelText, style = MaterialTheme.typography.labelMedium) 
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor   = Orange,
                                selectedTextColor   = Orange,
                                unselectedIconColor = TextGhost,
                                unselectedTextColor = TextGhost,
                                indicatorColor      = OrangeLight
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            NavHost(navController = navController, startDestination = "route_list") {

                // ── Route List ───────────────────────────────────────────────
                composable("route_list") {
                    RouteListScreen(
                        viewModel = viewModel,
                        onRouteClick = { route ->
                            navController.navigate(
                                "route_detail/${route.id}/${route.name.replace("/", "|")}"
                            )
                        }
                    )
                }

                // ── Route Detail ─────────────────────────────────────────────
                composable(
                    "route_detail/{routeId}/{routeName}",
                    arguments = listOf(
                        navArgument("routeId")   { type = NavType.StringType },
                        navArgument("routeName") { type = NavType.StringType }
                    )
                ) { back ->
                    RouteDetailScreen(
                        routeId   = back.arguments?.getString("routeId") ?: "",
                        routeName = back.arguments?.getString("routeName")?.replace("|", "/") ?: "",
                        viewModel = viewModel,
                        onBack    = { navController.popBackStack() },
                        onPingClick = { navController.navigate("ping") }
                    )
                }

                // ── Ping ─────────────────────────────────────────────────────
                composable("ping") {
                    PingScreen(
                        viewModel = viewModel,
                        onBack    = { navController.popBackStack() },
                        onSubmitted = {
                            justPinged = true
                            navController.navigate("feed") {
                                launchSingleTop = true
                            }
                        }
                    )
                }

                // ── Community Feed ────────────────────────────────────────────
                composable("feed") {
                    CommunityFeedScreen(
                        viewModel = viewModel,
                        justPinged = justPinged.also { if (it) justPinged = false }
                    )
                }

                // ── Alerts ───────────────────────────────────────────────────
                composable("alerts") {
                    AlertsScreen(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun AlertsPlaceholderScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
        Text("🔔 Alerts coming soon", style = MaterialTheme.typography.headlineSmall, color = TextSecondary)
    }
}
