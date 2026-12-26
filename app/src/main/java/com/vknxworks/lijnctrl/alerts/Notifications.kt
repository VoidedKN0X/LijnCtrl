package com.vknxworks.lijnctrl.alerts

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.vknxworks.lijnctrl.MainActivity
import com.vknxworks.lijnctrl.R
import com.vknxworks.lijnctrl.str

/** The app's notification channels, and small helpers shared by the alerts. */
object Notifications {
    /** The ongoing "watching your bus" notification: quiet. */
    const val WATCH = "bus_watch"
    /** "Your bus is almost here": loud. */
    const val BUS = "bus_alert"
    /** Disruptions on saved stops and lines. */
    const val DISRUPTIONS = "disruptions"
    /** "Time to leave" reminders for the route between Home and Work. */
    const val LEAVE = "leave_reminder"

    fun ensureChannels(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        nm.createNotificationChannels(
            listOf(
                NotificationChannel(WATCH, str(R.string.channel_watch), NotificationManager.IMPORTANCE_LOW).apply {
                    description = str(R.string.channel_watch_body)
                    setShowBadge(false)
                },
                NotificationChannel(BUS, str(R.string.channel_bus), NotificationManager.IMPORTANCE_HIGH).apply {
                    description = str(R.string.channel_bus_body)
                    enableVibration(true)
                },
                NotificationChannel(DISRUPTIONS, str(R.string.channel_disruptions), NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = str(R.string.channel_disruptions_body)
                },
                NotificationChannel(LEAVE, str(R.string.channel_leave), NotificationManager.IMPORTANCE_HIGH).apply {
                    description = str(R.string.channel_leave_body)
                    enableVibration(true)
                },
            ),
        )
    }

    fun allowed(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    /**
     * On a locked phone screen only [publicTitle] shows, not which line, stop or destination it's about.
     * The full notification shows once the phone is unlocked.
     */
    fun NotificationCompat.Builder.privateOnLockScreen(context: Context, channel: String, publicTitle: String): NotificationCompat.Builder =
        setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(
                NotificationCompat.Builder(context, channel)
                    .setSmallIcon(R.drawable.ic_notification)
                    .setColor(context.getColor(R.color.notification_accent))
                    .setContentTitle(publicTitle)
                    .build(),
            )

    private const val SAVED_UNREADABLE = 4720

    /**
     * An alert or reminder can't work: the saved stops and routes can't be opened. One notification, said again without a
     * sound; it goes when they open ([savedReadable]).
     */
    fun savedUnreadable(context: Context, channel: String) {
        if (!allowed(context)) return
        ensureChannels(context)
        val text = str(R.string.unreadable_notify_body)
        val n = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(context.getColor(R.color.notification_accent))
            .setContentTitle(str(R.string.unreadable_title))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setCategory(NotificationCompat.CATEGORY_ERROR)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openApp(context, 4))
            .build()
        runCatching { context.getSystemService(NotificationManager::class.java)?.notify(SAVED_UNREADABLE, n) }
    }

    fun savedReadable(context: Context) {
        runCatching { context.getSystemService(NotificationManager::class.java)?.cancel(SAVED_UNREADABLE) }
    }

    private const val KEY_REFUSED = 4721

    /** De Lijn refused the saved API key, so disruption alerts have stopped. False: notifications aren't allowed. */
    fun keyRefused(context: Context): Boolean {
        if (!allowed(context)) return false
        ensureChannels(context)
        val text = str(R.string.key_refused_notify_body)
        val n = NotificationCompat.Builder(context, DISRUPTIONS)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(context.getColor(R.color.notification_accent))
            .setContentTitle(str(R.string.key_refused_notify_title))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setCategory(NotificationCompat.CATEGORY_ERROR)
            .setAutoCancel(true)
            .setContentIntent(openApp(context, 5))
            .build()
        return runCatching { context.getSystemService(NotificationManager::class.java)!!.notify(KEY_REFUSED, n) }.isSuccess
    }

    fun keyWorks(context: Context) {
        runCatching { context.getSystemService(NotificationManager::class.java)?.cancel(KEY_REFUSED) }
    }

    /** Opens the app (through the app lock, when it's on). */
    fun openApp(context: Context, request: Int = 0): PendingIntent = PendingIntent.getActivity(
        context,
        request,
        Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )
}
