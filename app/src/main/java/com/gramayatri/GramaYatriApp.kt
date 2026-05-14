package com.gramayatri

import android.app.Application
import com.google.firebase.database.FirebaseDatabase
import com.gramayatri.notifications.NotificationHelper

class GramaYatriApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Correct URL — project is hosted in asia-southeast1 region
        val db = FirebaseDatabase.getInstance(DB_URL)
        db.setPersistenceEnabled(true)
        db.getReference("routes").keepSynced(true)
        db.getReference("live_pings").keepSynced(true)
        db.getReference("alerts").keepSynced(true)

        // Create notification channel for bus alerts
        NotificationHelper.createChannel(this)
    }

    companion object {
        // Single source of truth for the DB URL — must match google-services.json
        const val DB_URL = "https://grama-yatri-fca4d-default-rtdb.asia-southeast1.firebasedatabase.app"
    }
}
