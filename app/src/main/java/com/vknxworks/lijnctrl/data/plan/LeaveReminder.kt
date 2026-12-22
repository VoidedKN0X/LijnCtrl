package com.vknxworks.lijnctrl.data.plan

import kotlinx.serialization.Serializable
import java.time.Duration
import java.time.LocalTime
import java.time.ZonedDateTime

/**
 * A repeating "time to leave" reminder for the route between Home and Work: on the chosen days, at the chosen time.
 * Kept only on this phone, in the encrypted saved file.
 */
@Serializable
data class LeaveReminder(
    /** Home → Work when true, Work → Home otherwise. */
    val toWork: Boolean,
    val enabled: Boolean = false,
    /** Minutes after midnight, Belgian time. */
    val minuteOfDay: Int = if (toWork) 7 * 60 + 30 else 17 * 60,
    /** Days of the week it goes off: 1 = Monday … 7 = Sunday. */
    val days: Set<Int> = WEEKDAYS,
) {
    val time: LocalTime get() = LocalTime.of(minuteOfDay.coerceIn(0, 1439) / 60, minuteOfDay.coerceIn(0, 1439) % 60)

    /** On, and with at least one day to go off on. */
    val active: Boolean get() = enabled && days.any { it in 1..7 }

    fun isPlausible(): Boolean = minuteOfDay in 0..1439 && days.all { it in 1..7 }

    companion object {
        val WEEKDAYS = setOf(1, 2, 3, 4, 5)
    }
}

/** The reminder for one direction, or a new one (off) when none was saved yet. */
fun List<LeaveReminder>.forDirection(toWork: Boolean): LeaveReminder = firstOrNull { it.toWork == toWork } ?: LeaveReminder(toWork)

/** The list with [reminder] in place of the one for the same direction. */
fun List<LeaveReminder>.with(reminder: LeaveReminder): List<LeaveReminder> =
    (filterNot { it.toWork == reminder.toWork } + reminder).sortedByDescending { it.toWork }

/** When a leave reminder goes off next. Plain Kotlin (no Android), so it can be unit-tested. */
object ReminderTiming {
    /**
     * A reminder that comes later than this (the phone was off, for example) is skipped. Without exact alarms Android
     * may deliver one up to an hour late, and a late reminder is better than none, so the limit lies just past that.
     */
    val TOO_LATE: Duration = Duration.ofMinutes(65)

    /**
     * The first time after [now] that the reminder is due, in [now]'s time zone; null when it's off or has no days.
     * On the night the clocks go forward, a time in the skipped hour moves to just after it.
     */
    fun next(now: ZonedDateTime, reminder: LeaveReminder): ZonedDateTime? {
        if (!reminder.active || !reminder.isPlausible()) return null
        for (ahead in 0L..7L) {
            val day = now.toLocalDate().plusDays(ahead)
            if (day.dayOfWeek.value !in reminder.days) continue
            val at = ZonedDateTime.of(day, reminder.time, now.zone)
            if (at.isAfter(now)) return at
        }
        return null
    }

    /** Whether an alarm meant for [due] that arrives at [now] should still show the reminder. */
    fun stillUseful(due: ZonedDateTime, now: ZonedDateTime): Boolean {
        val late = Duration.between(due, now)
        return late < TOO_LATE && late > Duration.ofMinutes(-2)
    }
}
