package com.vknxworks.lijnctrl.alerts

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import com.vknxworks.lijnctrl.MainActivity
import com.vknxworks.lijnctrl.R
import com.vknxworks.lijnctrl.alerts.Notifications.privateOnLockScreen
import com.vknxworks.lijnctrl.container
import com.vknxworks.lijnctrl.data.plan.Journey
import com.vknxworks.lijnctrl.data.plan.LeaveReminder
import com.vknxworks.lijnctrl.data.plan.ReminderTiming
import com.vknxworks.lijnctrl.data.plan.forDirection
import com.vknxworks.lijnctrl.data.saved.SavedData
import com.vknxworks.lijnctrl.str
import com.vknxworks.lijnctrl.data.api.BRUSSELS
import com.vknxworks.lijnctrl.ui.components.clockTime
import com.vknxworks.lijnctrl.ui.nav.LaunchRequests
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.time.Instant
import java.time.ZonedDateTime

/**
 * "Time to leave" reminders for the route between Home and Work: on the days and at the time you chose, Android's
 * alarm clock wakes LijnCtrl up (no service runs in between) and it posts the reminder. They work without a
 * connection; with Transitous on and a connection, the reminder also names the first departure.
 *
 * Android forgets alarms when the phone restarts and when an app is updated, so [LeaveReminderReceiver] sets them
 * again then; it's only switched on while a reminder is on.
 */
object LeaveReminders {
    const val ACTION_FIRE = "com.vknxworks.lijnctrl.alerts.LEAVE"
    private const val EXTRA_TO_WORK = "to_work"
    private const val EXTRA_DUE = "due"
    private const val NOTIFY_BASE = 4700

    /** Whether the reminder can go off at all: on, with days, and both places saved. */
    fun usable(data: SavedData, reminder: LeaveReminder): Boolean = reminder.active && data.home != null && data.work != null

    /** Sets or removes both alarms to match what's saved. Cheap; called at start and whenever the saved data changes. */
    fun sync(context: Context, data: SavedData, now: ZonedDateTime = ZonedDateTime.now(BRUSSELS)) {
        val app = context.applicationContext
        var any = false
        for (toWork in listOf(true, false)) {
            val r = data.reminders.forDirection(toWork)
            val at = if (usable(data, r)) ReminderTiming.next(now, r) else null
            if (at == null) alarm(app)?.cancel(pending(app, toWork, 0)) else {
                any = true
                schedule(app, toWork, at.toInstant())
            }
        }
        // The restart receiver only exists for these alarms: off while no reminder is on.
        runCatching {
            app.packageManager.setComponentEnabledSetting(
                ComponentName(app, LeaveReminderRestore::class.java),
                if (any) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DEFAULT,
                PackageManager.DONT_KILL_APP,
            )
        }
    }

    /** The alarm went off: show the reminder (unless it comes far too late or was turned off), then set the next one. */
    internal suspend fun fire(context: Context, toWork: Boolean, dueSec: Long) {
        val c = context.container
        c.saved.awaitReady()
        if (c.saved.unreadable.value) {
            // Whether this one is still on can't be told, nor for which days: said once, and asked again tomorrow.
            Notifications.savedUnreadable(context, Notifications.LEAVE)
            schedule(context.applicationContext, toWork, Instant.ofEpochSecond(dueSec).atZone(BRUSSELS).plusDays(1).toInstant())
            return
        }
        val data = c.saved.data.value
        val r = data.reminders.forDirection(toWork)
        val now = ZonedDateTime.now(BRUSSELS)
        val due = Instant.ofEpochSecond(dueSec).atZone(BRUSSELS)
        val today = due.dayOfWeek.value in r.days
        if (usable(data, r) && today && ReminderTiming.stillUseful(due, now)) {
            val from = (if (toWork) data.home else data.work)!!
            val to = (if (toWork) data.work else data.home)!!
            // The first departure, when the route planner is on and answers in time; the reminder never waits long for it.
            val journey = if (!c.settings.current().useTransitous) null else withTimeoutOrNull(8_000) {
                runCatching { c.transitous.plan(from.toPoint(), to.toPoint(), Instant.now(), arriveBy = false, leaveNow = true) }.getOrNull()
            }?.let { firstRide(it, Instant.now()) }
            post(context, toWork, journey)
        }
        sync(context, c.saved.data.value)
    }

    /** The first journey with a ride that hasn't left and isn't cancelled. */
    internal fun firstRide(journeys: List<Journey>, now: Instant): Journey? = journeys
        .filter { j -> j.legs.firstOrNull { !it.isWalk }?.let { !it.cancelled && !it.start.isBefore(now) } == true }
        .minByOrNull { it.start }

    private fun post(context: Context, toWork: Boolean, journey: Journey?) {
        if (!Notifications.allowed(context)) return
        Notifications.ensureChannels(context)
        val ride = journey?.legs?.firstOrNull { !it.isWalk }
        val text = if (ride == null) str(R.string.leave_reminder_plain) else {
            val minutes = AlertTiming.minutesLeft(Instant.now(), ride.start)
            val name = ride.badge?.takeIf { it.isNotBlank() } ?: ride.headsign?.takeIf { it.isNotBlank() }
            if (name == null) str(R.string.leave_reminder_first_x, ride.fromName, clockTime(ride.start), minutes)
            else str(R.string.leave_reminder_ride_x, name, ride.fromName, clockTime(ride.start), minutes)
        }
        val open = PendingIntent.getActivity(
            context,
            if (toWork) 21 else 22,
            LaunchRequests.sign(
                context,
                Intent(context, MainActivity::class.java)
                    .setAction(if (toWork) LaunchRequests.ACTION_HOME_TO_WORK else LaunchRequests.ACTION_WORK_TO_HOME)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            ),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val n = NotificationCompat.Builder(context, Notifications.LEAVE)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(context.getColor(R.color.notification_accent))
            .setContentTitle(str(if (toWork) R.string.leave_reminder_to_work else R.string.leave_reminder_to_home))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            // Yesterday's reminder is of no use: it goes away by itself after an hour.
            .setTimeoutAfter(60 * 60 * 1000L)
            .setContentIntent(open)
            .privateOnLockScreen(context, Notifications.LEAVE, str(R.string.notify_public_leave))
            .build()
        runCatching { context.getSystemService(NotificationManager::class.java)?.notify(NOTIFY_BASE + (if (toWork) 0 else 1), n) }
    }

    private fun alarm(context: Context) = context.getSystemService(AlarmManager::class.java)

    private fun pending(context: Context, toWork: Boolean, dueSec: Long): PendingIntent = PendingIntent.getBroadcast(
        context,
        if (toWork) 31 else 32,
        Intent(context, LeaveReminderReceiver::class.java).setAction(ACTION_FIRE).putExtra(EXTRA_TO_WORK, toWork).putExtra(EXTRA_DUE, dueSec),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    private fun schedule(context: Context, toWork: Boolean, at: Instant) {
        val am = alarm(context) ?: return
        val pi = pending(context, toWork, at.epochSecond)
        val ms = at.toEpochMilli()
        // Exact when Android allows it for LijnCtrl; otherwise allowed-while-idle, which may come a little late.
        runCatching {
            if (am.canScheduleExactAlarms()) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ms, pi)
            else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ms, pi)
        }.onFailure { runCatching { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ms, pi) } }
    }

    internal fun toWork(intent: Intent) = intent.getBooleanExtra(EXTRA_TO_WORK, true)
    internal fun due(intent: Intent) = intent.getLongExtra(EXTRA_DUE, 0)
}

/** Android's alarm for a leave reminder (not exported: only LijnCtrl's own alarms reach it). */
class LeaveReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != LeaveReminders.ACTION_FIRE) return
        val app = context.applicationContext
        val result = goAsync()
        BusAlerts.scope.launch {
            try {
                LeaveReminders.fire(app, LeaveReminders.toWork(intent), LeaveReminders.due(intent))
            } catch (_: Exception) {
                // Never crash in the background.
            } finally {
                result.finish()
            }
        }
    }
}

/**
 * After the phone restarts, LijnCtrl is updated, or the clock or time zone is changed: sets the reminders' alarms
 * again. Off unless a reminder is on (see [LeaveReminders.sync]); only Android itself can send these.
 */
class LeaveReminderRestore : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED -> Unit
            else -> return
        }
        val app = context.applicationContext
        val result = goAsync()
        BusAlerts.scope.launch {
            try {
                val saved = app.container.saved
                saved.awaitReady()
                // Alarms are gone after a restart: without the saved data there is no telling which to set.
                if (saved.unreadable.value) Notifications.savedUnreadable(app, Notifications.LEAVE)
                else LeaveReminders.sync(app, saved.data.value)
            } catch (_: Exception) {
            } finally {
                result.finish()
            }
        }
    }
}
