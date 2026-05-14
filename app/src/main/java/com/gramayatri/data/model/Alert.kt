package com.gramayatri.data.model

/**
 * An alert is created whenever a user submits a live ping.
 * Stored at: /alerts/{routeId}/{pushId}
 */
data class Alert(
    val id: String = "",
    val routeId: String = "",
    val routeName: String = "",
    val stopId: String = "",
    val stopName: String = "",
    val reportedBy: String = "",
    val type: String = "on_bus",      // "on_bus" | "saw_bus" | "waiting"
    val timestamp: Long = 0L,
    val message: String = ""
)
