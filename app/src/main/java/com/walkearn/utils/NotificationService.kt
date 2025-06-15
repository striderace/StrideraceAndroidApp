package com.walkearn.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.google.gson.Gson
import com.walkearn.R
import com.walkearn.core.AppSession
import com.walkearn.ui.activity.HomeActivity
import javax.inject.Inject
import kotlin.random.Random

class NotificationService : FirebaseMessagingService() {

    @Inject
    lateinit var appSession: AppSession

    companion object {

        const val DEFAULT_CHANNEL_ID = "7777"
        const val DEFAULT_CHANNEL_NAME = "Default"
        const val GROUP = "Group"
        private const val TAG = "NotificationService"
    }

    private lateinit var notificationMap: MutableMap<String, String>

    override fun onNewToken(token: String) {
        sendRegistrationToServer(token)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        Log.e(TAG, "RemoteMessage: ${Gson().toJson(remoteMessage)}")
        if (remoteMessage.data.isNotEmpty()) {
            remoteMessage.data.let {
                notificationMap = it
                Log.e(TAG, "onMessageReceived: $notificationMap")
                val data = notificationMap["message"]
                Log.e(TAG, "onMessageReceived: $data")
            }
        }
    }

    private fun sendNotification(
        title: String? = null,
        messageBody: String?,
        pendingIntent: PendingIntent? = null,
        imageUrl: String? = null
    ) {
        val intent = Intent(this, HomeActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)

        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val notificationBuilder = NotificationCompat.Builder(this, DEFAULT_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title ?: getString(R.string.app_name))
            .setContentText(messageBody ?: "").setAutoCancel(true).setSound(defaultSoundUri)
            .setGroup(GROUP).setContentIntent(pendingIntent)

        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                DEFAULT_CHANNEL_ID, DEFAULT_CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        notificationManager.notify(Random.nextInt(), notificationBuilder.build())
    }

    private fun sendRegistrationToServer(token: String) {
        Log.e(TAG, "sendRegistrationToServer: $token")
        if (::appSession.isInitialized) appSession.deviceToken = token
    }

}