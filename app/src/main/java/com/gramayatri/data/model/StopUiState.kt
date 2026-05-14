package com.gramayatri.data.model

/**
 * Derived UI model that merges a [Stop] with live ETA data calculated
 * from the latest [LivePing] on the route.
 */
data class StopUiState(
    val stopId: String,
    val stop: Stop,
    val liveEta: String? = null,       // e.g. "~06:45 AM" or "🚌 Bus is here"
    val reportedBy: String? = null,    // e.g. "Rajan K." — shown as "Reported by Rajan K."
    val isBusHere: Boolean = false,
    val busAlreadyPassed: Boolean = false
)
