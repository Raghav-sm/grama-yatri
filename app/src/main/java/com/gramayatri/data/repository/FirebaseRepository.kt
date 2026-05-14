package com.gramayatri.data.repository

import com.google.firebase.database.*
import com.gramayatri.GramaYatriApp
import com.gramayatri.data.model.Alert
import com.gramayatri.data.model.LivePing
import com.gramayatri.data.model.Route
import com.gramayatri.data.model.Stop
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class FirebaseRepository {

    // Use the same URL constant defined in GramaYatriApp — single source of truth
    private val db = FirebaseDatabase.getInstance(GramaYatriApp.DB_URL)

    // ── Routes ────────────────────────────────────────────────────────────────

    fun getRoutes(): Flow<List<Route>> = callbackFlow {
        val ref = db.getReference("routes")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot.children.mapNotNull { parseRoute(it) })
            }
            override fun onCancelled(error: DatabaseError) { close(error.toException()) }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    fun getRoute(routeId: String): Flow<Route?> = callbackFlow {
        val ref = db.getReference("routes/$routeId")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) { trySend(parseRoute(snapshot)) }
            override fun onCancelled(error: DatabaseError) { close(error.toException()) }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    // ── Live Pings ────────────────────────────────────────────────────────────

    fun getLatestPing(routeId: String): Flow<LivePing?> = callbackFlow {
        val ref = db.getReference("live_pings/$routeId")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val latest = snapshot.children
                    .mapNotNull { it.getValue(LivePing::class.java) }
                    .maxByOrNull { it.timestamp }
                trySend(latest)
            }
            override fun onCancelled(error: DatabaseError) { close(error.toException()) }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    fun submitPing(routeId: String, ping: LivePing) {
        db.getReference("live_pings/$routeId").push().setValue(ping)
    }

    // ── Alerts (crowdsourced, all-routes feed) ────────────────────────────────

    /** Emits all alerts across all routes, newest first. */
    fun getAlerts(): Flow<List<Alert>> = callbackFlow {
        val ref = db.getReference("alerts")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val alerts = snapshot.children.flatMap { routeSnap ->
                    routeSnap.children.mapNotNull { alertSnap ->
                        alertSnap.getValue(Alert::class.java)?.copy(id = alertSnap.key ?: "")
                    }
                }.sortedByDescending { it.timestamp }
                trySend(alerts)
            }
            override fun onCancelled(error: DatabaseError) { close(error.toException()) }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    /** Writes an alert to /alerts/{routeId}/{pushId} */
    fun submitAlert(alert: Alert) {
        db.getReference("alerts/${alert.routeId}").push().setValue(alert)
    }

    /** Clears all alerts from the database */
    fun clearAlerts() {
        db.getReference("alerts").removeValue()
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private fun parseRoute(snapshot: DataSnapshot): Route? {
        val key = snapshot.key ?: return null
        val name = snapshot.child("name").getValue(String::class.java) ?: return null
        val stops = snapshot.child("stops").children.associate { s ->
            (s.key ?: "") to (s.getValue(Stop::class.java) ?: Stop())
        }
        return Route(id = key, name = name, stops = stops)
    }
}
