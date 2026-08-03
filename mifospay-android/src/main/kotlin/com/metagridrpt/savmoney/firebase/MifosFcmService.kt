package com.metagridrpt.savmoney.firebase

import android.util.Log
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.metagridrpt.savmoney.R
import com.metagridrpt.savmoney.core.data.repository.NotificationRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class MifosFcmService : FirebaseMessagingService() {
    private val notificationRepository: NotificationRepository by inject()
    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val tag = "KTechFcmService"

    override fun onNewToken(token: String) {
        // No-op: Device registration is now handled after login, not here.
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        remoteMessage.notification?.let {
            showNotification(it.title, it.body)
        }

        remoteMessage.data.let { data ->
            if (data.isNotEmpty()) {
                showNotification(data["title"], data["message"] ?: data["body"])
                Log.d(tag, "Type: ${data["type"]}, ID: ${data["notificationId"]}")
            }
        }

        serviceScope.launch {
            try {
                notificationRepository.refreshNotifications()
            } catch (e: Exception) {
                Log.e(tag, "Refresh failed", e)
            }
        }
    }

    private fun showNotification(title: String?, message: String?) {
        if (title.isNullOrEmpty() || message.isNullOrEmpty()) return

        NotificationManagerCompat.from(this).createNotificationChannel(
            NotificationChannelCompat.Builder(
                "ktpl_channel",
                NotificationManagerCompat.IMPORTANCE_DEFAULT,
            )
                .setName("KTech Notifications")
                .build(),
        )

        try {
            val largeIcon = android.graphics.BitmapFactory.decodeResource(
                resources,
                R.drawable.mifospay_round_logo1,
            )
            NotificationManagerCompat.from(this).notify(
                System.currentTimeMillis().toInt(),
                NotificationCompat.Builder(this, "ktpl_channel")
                    .setSmallIcon(R.drawable.baseline_circle_notifications_24)
                    .setLargeIcon(largeIcon)
                    .setContentTitle(title)
                    .setContentText(message)
                    .setAutoCancel(true)
                    .build(),
            )
        } catch (e: SecurityException) {
            Log.e(tag, "Notification permission missing", e)
        }
    }
}
