package com.example.csc306_coursework

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class NotificationReceiver : BroadcastReceiver() {
    @SuppressLint("MissingPermission", "NotificationPermission")
    override fun onReceive(context: Context?, intent: Intent?) {
        // Create the notification channel for devices running Android 8.0 and above
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channelId = "TriviaAppChannel"
            val channelName = "Trivia Time Notifications"
            val channelDescription = "Notifications for trivia time reminders"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val notificationChannel = NotificationChannel(channelId, channelName, importance)
            notificationChannel.description = channelDescription

            // Register the channel with the system
            val notificationManager = context?.getSystemService(NotificationManager::class.java)
            notificationManager?.createNotificationChannel(notificationChannel)
        }

        // Build the notification
        val builder = NotificationCompat.Builder(context!!, "TriviaAppChannel")
            .setSmallIcon(R.drawable.baseline_notifications_active_24) // Your notification icon
            .setContentTitle("Trivia Time!")
            .setContentText("Don't forget to play today's trivia!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true) // Automatically dismiss the notification when tapped

        // Show the notification
        val notificationManager = NotificationManagerCompat.from(context)
        notificationManager.notify(1, builder.build())
    }
}
