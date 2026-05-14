package com.gramayatri.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gramayatri.data.UserPreferences
import com.gramayatri.data.model.Alert
import com.gramayatri.data.model.LivePing
import com.gramayatri.data.model.Route
import com.gramayatri.data.model.Stop
import com.gramayatri.data.model.StopUiState
import com.gramayatri.data.repository.FirebaseRepository
import com.gramayatri.notifications.NotificationHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

class RouteViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FirebaseRepository()
    private val userPrefs  = UserPreferences(application)

    private val STALE_MS   = 90L * 60 * 1000
    private val TIMEOUT_MS = 15_000L

    /** Tracks the newest alert timestamp we've already notified about.
     *  Initialized to 30 min ago so recent alerts still trigger on app launch. */
    private var lastNotifiedTimestamp = System.currentTimeMillis() - 30 * 60 * 1000L

    // ── Routes ────────────────────────────────────────────────────────────────
    private val _routes = MutableStateFlow<UiState<List<Route>>>(UiState.Loading)
    val routes: StateFlow<UiState<List<Route>>> = _routes.asStateFlow()

    // ── Stop timeline ─────────────────────────────────────────────────────────
    private val _stopStates = MutableStateFlow<UiState<List<StopUiState>>>(UiState.Loading)
    val stopStates: StateFlow<UiState<List<StopUiState>>> = _stopStates.asStateFlow()

    // ── Alerts ────────────────────────────────────────────────────────────────
    private val _alerts = MutableStateFlow<UiState<List<Alert>>>(UiState.Loading)
    val alerts: StateFlow<UiState<List<Alert>>> = _alerts.asStateFlow()

    // Start listening for alerts immediately so notifications work from app launch
    init {
        loadAlerts()
    }

    // ── User preferences ──────────────────────────────────────────────────────
    val username: StateFlow<String> = userPrefs.username
        .stateIn(viewModelScope, SharingStarted.Eagerly, "")

    // ── Load routes ───────────────────────────────────────────────────────────
    fun loadRoutes() {
        _routes.value = UiState.Loading
        viewModelScope.launch {
            repository.getRoutes()
                .catch { e -> _routes.value = UiState.Error(e.message ?: "Firebase error") }
                .collect { list ->
                    _routes.value = if (list.isEmpty())
                        UiState.Error("No routes found.\nPlease import data into Firebase.")
                    else
                        UiState.Success(list)
                }
        }
        viewModelScope.launch {
            delay(TIMEOUT_MS)
            if (_routes.value is UiState.Loading)
                _routes.value = UiState.Error(
                    "Cannot reach Firebase.\n\nMake sure:\n• Internet is enabled\n• Database URL is correct\n• Data is imported"
                )
        }
    }

    // ── Load route detail ─────────────────────────────────────────────────────
    fun loadRouteDetail(routeId: String) {
        _stopStates.value = UiState.Loading
        viewModelScope.launch {
            combine(repository.getRoute(routeId), repository.getLatestPing(routeId)) { r, p -> r to p }
                .catch { e -> _stopStates.value = UiState.Error(e.message ?: "Error") }
                .collect { (route, ping) ->
                    if (route == null) { _stopStates.value = UiState.Error("Route not found"); return@collect }
                    val fresh = ping?.takeIf { System.currentTimeMillis() - it.timestamp < STALE_MS }
                    val sorted = route.stops.entries.sortedBy { it.value.order }.map { it.key to it.value }
                    _stopStates.value = UiState.Success(buildStopStates(sorted, fresh))
                }
        }
        viewModelScope.launch {
            delay(TIMEOUT_MS)
            if (_stopStates.value is UiState.Loading)
                _stopStates.value = UiState.Error("Connection timeout.")
        }
    }

    // ── Load alerts ───────────────────────────────────────────────────────────
    fun loadAlerts() {
        _alerts.value = UiState.Loading
        viewModelScope.launch {
            repository.getAlerts()
                .catch { e -> _alerts.value = UiState.Error(e.message ?: "Error loading alerts") }
                .collect { list ->
                    _alerts.value = UiState.Success(list)
                    checkAndNotify(list)
                }
        }
        viewModelScope.launch {
            delay(TIMEOUT_MS)
            if (_alerts.value is UiState.Loading)
                _alerts.value = UiState.Success(emptyList()) // Silent — no data is fine
        }
    }

    /**
     * Checks incoming alerts for new morning_cancelled entries and fires
     * a system notification so the user sees it even outside the app.
     */
    private fun checkAndNotify(alerts: List<Alert>) {
        val newMorningCancelled = alerts.filter {
            it.type == "morning_cancelled" && it.timestamp > lastNotifiedTimestamp
        }
        if (newMorningCancelled.isNotEmpty()) {
            val latest = newMorningCancelled.maxBy { it.timestamp }
            lastNotifiedTimestamp = latest.timestamp

            val ctx = getApplication<Application>()
            NotificationHelper.show(
                context = ctx,
                title   = "🚌 Bus Alert",
                message = latest.message.ifBlank {
                    "The morning bus is canceled today (User-reported)"
                },
                notifId = 2001
            )
        }
    }

    // ── Clear Alerts ──────────────────────────────────────────────────────────
    fun clearAlerts() {
        repository.clearAlerts()
    }

    // ── Submit ping + automatically write alert ───────────────────────────────
    /**
     * Submits the live ping AND writes a matching alert so other users
     * see it immediately in the Alerts tab.
     */
    fun submitPing(
        routeId: String,
        atStopId: String,
        reportType: String = "on_bus",   // "on_bus" | "saw_bus" | "waiting" | "delayed" | "cancelled" | "timing_updated"
        routeName: String = "",
        stopName: String = "",
        customMessage: String = ""
    ) {
        val name = username.value.ifBlank { "Anonymous" }
        val now  = System.currentTimeMillis()

        // 1. Write live ping (used for ETA calculation)
        repository.submitPing(routeId, LivePing(
            reported_by = name, at_stop_id = atStopId, timestamp = now
        ))

        // 2. Write alert (visible in Alerts tab for all users)
        val defaultMessage = when (reportType) {
            "saw_bus" -> "$name saw the bus pass $stopName"
            "waiting" -> "Bus is waiting at $stopName — reported by $name"
            "delayed" -> "$name: Bus is delayed at $stopName"
            "cancelled" -> "$name: Bus is cancelled at $stopName"
            "morning_cancelled" -> "The morning bus is canceled today — reported by $name"
            "timing_updated" -> "Timing updated at $stopName — reported by $name"
            else      -> "$name is on the bus at $stopName"
        }
        val message = if (customMessage.isNotBlank()) "$defaultMessage. $customMessage" else defaultMessage
        
        repository.submitAlert(Alert(
            routeId     = routeId,
            routeName   = routeName,
            stopId      = atStopId,
            stopName    = stopName,
            reportedBy  = name,
            type        = reportType,
            timestamp   = now,
            message     = message
        ))

        // 3. Fire phone notification immediately for cancellation reports
        if (reportType == "cancelled" || reportType == "morning_cancelled") {
            NotificationHelper.show(
                context = getApplication(),
                title   = "🚌 Bus Alert",
                message = message,
                notifId = (now % Int.MAX_VALUE).toInt()
            )
        }
    }

    fun saveUsername(name: String) {
        viewModelScope.launch { userPrefs.saveUsername(name) }
    }

    // ── ETA helpers ───────────────────────────────────────────────────────────

    private fun buildStopStates(stops: List<Pair<String, Stop>>, ping: LivePing?): List<StopUiState> {
        if (ping == null) return stops.map { (id, s) -> StopUiState(stopId = id, stop = s) }
        val pingIdx = stops.indexOfFirst { (id, _) -> id == ping.at_stop_id }
        if (pingIdx == -1) return stops.map { (id, s) -> StopUiState(stopId = id, stop = s) }
        var acc = 0L
        return stops.mapIndexed { idx, (id, stop) ->
            when {
                idx < pingIdx  -> StopUiState(stopId = id, stop = stop, busAlreadyPassed = true)
                idx == pingIdx -> StopUiState(stopId = id, stop = stop, isBusHere = true,
                    liveEta = "Bus is here", reportedBy = ping.reported_by)
                else -> {
                    acc += stops[idx - 1].second.avg_travel_time_to_next
                    val etaMs = ping.timestamp + acc * 60_000L
                    StopUiState(stopId = id, stop = stop,
                        liveEta = "~${fmtTime(etaMs)}", reportedBy = ping.reported_by)
                }
            }
        }
    }

    private fun fmtTime(ms: Long) =
        SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(ms))
}
