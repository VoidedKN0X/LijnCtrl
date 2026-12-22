package com.vknxworks.lijnctrl.data.plan

import com.vknxworks.lijnctrl.data.backup.SettingsExport
import com.vknxworks.lijnctrl.data.backup.SettingsFile
import com.vknxworks.lijnctrl.data.saved.SavedData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class LeaveReminderTest {
    private val zone = ZoneId.of("Europe/Brussels")
    private fun at(y: Int, mo: Int, d: Int, h: Int, mi: Int) = ZonedDateTime.of(y, mo, d, h, mi, 0, 0, zone)
    private val morning = LeaveReminder(toWork = true, enabled = true, minuteOfDay = 7 * 60 + 30)

    @Test
    fun laterTheSameDay() {
        // Tuesday 22 December 2026, 06:00
        assertEquals(at(2026, 12, 22, 7, 30), ReminderTiming.next(at(2026, 12, 22, 6, 0), morning))
    }

    @Test
    fun atTheExactTimeItIsTheNextDay() {
        assertEquals(at(2026, 12, 23, 7, 30), ReminderTiming.next(at(2026, 12, 22, 7, 30), morning))
    }

    @Test
    fun fridayEveningSkipsTheWeekend() {
        assertEquals(at(2026, 12, 28, 7, 30), ReminderTiming.next(at(2026, 12, 25, 18, 0), morning))
    }

    @Test
    fun onlyOneDayComesBackAWeekLater() {
        val sundays = morning.copy(days = setOf(7))
        assertEquals(at(2027, 1, 3, 7, 30), ReminderTiming.next(at(2026, 12, 27, 8, 0), sundays))
    }

    @Test
    fun offOrWithoutDaysNeverComes() {
        assertNull(ReminderTiming.next(at(2026, 12, 22, 6, 0), morning.copy(enabled = false)))
        assertNull(ReminderTiming.next(at(2026, 12, 22, 6, 0), morning.copy(days = emptySet())))
        assertNull(ReminderTiming.next(at(2026, 12, 22, 6, 0), morning.copy(minuteOfDay = 5000)))
    }

    @Test
    fun clocksGoingForwardMovesATimeInTheSkippedHour() {
        // Sunday 28 March 2027: 02:00 becomes 03:00 in Belgium.
        val night = LeaveReminder(toWork = true, enabled = true, minuteOfDay = 2 * 60 + 30, days = setOf(7))
        val next = ReminderTiming.next(at(2027, 3, 27, 12, 0), night)!!
        assertEquals(at(2027, 3, 28, 3, 30).toInstant(), next.toInstant())
    }

    @Test
    fun clocksGoingBackKeepsTheWallClockTime() {
        // Sunday 25 October 2026 has 25 hours; Monday's 07:30 is still 07:30.
        val next = ReminderTiming.next(at(2026, 10, 24, 12, 0), morning)!!
        assertEquals(at(2026, 10, 26, 7, 30), next)
        assertEquals(7, next.hour)
    }

    @Test
    fun aLateAlarmIsStillShownButNotAfterMoreThanAnHour() {
        val due = at(2026, 12, 22, 7, 30)
        assertTrue(ReminderTiming.stillUseful(due, due))
        assertTrue(ReminderTiming.stillUseful(due, due.plusMinutes(64)))
        assertFalse(ReminderTiming.stillUseful(due, due.plusMinutes(65)))
        assertFalse(ReminderTiming.stillUseful(due, due.plusHours(9)))
        // A clock that was set back: an alarm far ahead of its time isn't shown either.
        assertFalse(ReminderTiming.stillUseful(due, due.minusHours(1)))
    }

    @Test
    fun oneReminderPerDirection() {
        val list = emptyList<LeaveReminder>().with(morning).with(LeaveReminder(toWork = false)).with(morning.copy(minuteOfDay = 480))
        assertEquals(2, list.size)
        assertEquals(480, list.forDirection(true).minuteOfDay)
        assertEquals(17 * 60, list.forDirection(false).minuteOfDay)
        assertFalse(emptyList<LeaveReminder>().forDirection(true).enabled)
    }

    @Test
    fun aBackupCarriesTheRemindersAndAnOldOneLeavesThemAlone() {
        val saved = SavedData(reminders = listOf(morning))
        assertEquals(listOf(morning), SettingsFile.applyTo(SavedData(), SettingsExport(reminders = listOf(morning))).reminders)
        assertEquals(listOf(morning), SettingsFile.applyTo(saved, SettingsExport()).reminders)
        val bad = SettingsExport(reminders = listOf(morning.copy(minuteOfDay = -4), morning.copy(days = setOf(9))))
        assertEquals(listOf(morning), SettingsFile.applyTo(saved, bad).reminders)
    }
}
