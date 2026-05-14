package com.gramayatri.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.gramayatri.MainActivity
import com.gramayatri.R

object NotificationHelper {

    const val CHANNEL_ID = "grama_yatri_alerts"
    private const val CHANNEL_NAME = "Bus Alerts"
    private const val CHANNEL_DESC = "Notifications for important bus updates reported by the community"

    /**
     * Creates the notification channel. Safe to call multiple times —
     * Android ignores duplicate channel creation.
     */
    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESC
                enableVibration(true)
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    /**
     * Shows a high-priority notification on the device.
     *
     * @param title   Notification title, e.g. "🚌 Bus Alert"
     * @param message Body text, e.g. "The morning bus is canceled today"
     * @param notifId Unique int so Android can update/replace the notification
     */
    fun show(context: Context, title: String, message: String, notifId: Int = 1001) {
        // Tapping the notification opens the app
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pending)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notifId, notification)
        } catch (_: SecurityException) {
            // User denied POST_NOTIFICATIONS — silently ignore
        }
    }
}
