package com.vinz.appfirewall

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.util.Log

class BlockerApp : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        Log.d(TAG, "BlockerApp initialized")
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "app firewall Service",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Shows when app firewall is actively blocking traffic"
            setShowBadge(false)
        }

        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val TAG = "app firewall"
        const val CHANNEL_ID = "blocker_service_channel"
    }
}
