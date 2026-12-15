package com.projekt.makyboo.data.import

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.projekt.makyboo.MainActivity
import com.projekt.makyboo.R

object ImportNotifications {

    const val CHANNEL_ID = "catalog_import"
    const val PROGRESS_ID = 1001
    const val RESULT_ID = 1002

    fun createChannel(context : Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.import_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = context.getString(R.string.import_channel_description)
            setShowBadge(true)
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun openApp(context : Context) : PendingIntent =
        PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    fun show(context : Context, notification: Notification, id : Int) {
        context.getSystemService(NotificationManager::class.java).notify(id, notification)
    }

    fun failed(context : Context) : Notification {
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_import)
            .setAutoCancel(true)
            .setContentIntent(openApp(context))
            .setContentTitle(context.getString(R.string.import_failed_title))
            .build()
    }

    fun finished(context : Context, count : Int) : Notification {
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_import)
            .setAutoCancel(true)
            .setContentIntent(openApp(context))
            .setContentTitle(context.getString(R.string.import_done_title))
            .setContentText(context.getString(R.string.import_done_text, count))
            .build()
    }

    fun progress(context : Context, done : Int, total : Int) : Notification {
        val text = if (total > 0) {
            context.getString(R.string.import_progress, done, total)
        } else {
            context.getString(R.string.import_starting)
        }

        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_import)
            .setContentTitle(context.getString(R.string.import_title))
            .setContentText(text)
            .setOngoing(true)
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setProgress(total.coerceAtLeast(0), done, total <= 0)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
    }

}