package com.vknxworks.lijnctrl.ui.plan

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.lijnctrl.R
import com.vknxworks.lijnctrl.alerts.Notifications
import com.vknxworks.lijnctrl.container
import com.vknxworks.lijnctrl.data.plan.LeaveReminder
import com.vknxworks.lijnctrl.data.plan.forDirection
import com.vknxworks.lijnctrl.data.plan.with
import com.vknxworks.lijnctrl.ui.components.Group
import com.vknxworks.lijnctrl.ui.components.GroupRow
import com.vknxworks.lijnctrl.ui.components.GroupSwitch
import com.vknxworks.lijnctrl.ui.components.ScreenTopBar
import com.vknxworks.lijnctrl.ui.lock.AppLock
import com.vknxworks.lijnctrl.ui.nav.LocalNavigator
import com.vknxworks.lijnctrl.ui.theme.CtrlColors
import com.vknxworks.lijnctrl.ui.theme.PulseColors
import com.vknxworks.lijnctrl.ui.theme.pulseBackground
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle

private val HOUR_MINUTE: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

/** "07:30", as the app shows every time. */
fun LeaveReminder.clock(): String = HOUR_MINUTE.format(time)

/**
 * "Time to leave" reminders for the route between Home and Work, one for each way: on or off, the time, and the
 * days of the week. Opened from the Plan tab once both places are saved.
 */
@Composable
fun LeaveRemindersScreen() {
    val context = LocalContext.current
    val c = context.container
    val nav = LocalNavigator.current
    val scope = rememberCoroutineScope()
    val data by c.saved.data.collectAsStateWithLifecycle()
    val home = data.home
    val work = data.work
    var pickTimeFor by remember { mutableStateOf<Boolean?>(null) }
    // The direction whose switch is waiting for the notification permission.
    var asking by remember { mutableStateOf<Boolean?>(null) }

    fun change(toWork: Boolean, transform: (LeaveReminder) -> LeaveReminder) {
        scope.launch { c.saved.update { d -> d.copy(reminders = d.reminders.with(transform(d.reminders.forDirection(toWork)))) } }
    }
    val notifyPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val toWork = asking
        asking = null
        if (granted && toWork != null) change(toWork) { it.copy(enabled = true) }
    }

    // Whether Android lets LijnCtrl set exact alarms (you allow that in Android's settings); looked at again on coming back.
    val alarms = remember { context.getSystemService(android.app.AlarmManager::class.java) }
    var exact by remember { mutableStateOf(alarms?.canScheduleExactAlarms() != false) }
    androidx.lifecycle.compose.LifecycleResumeEffect(Unit) {
        val now = alarms?.canScheduleExactAlarms() != false
        if (now != exact) {
            exact = now
            // Set again, exactly this time (or ordinarily, when it was taken away).
            runCatching { com.vknxworks.lijnctrl.alerts.LeaveReminders.sync(context, c.saved.data.value) }
            runCatching { com.vknxworks.lijnctrl.alerts.BusAlerts.rescheduleAll(context) }
        }
        onPauseOrDispose { }
    }

    // Home or Work was removed meanwhile: there's no route to remind about.
    LaunchedEffect(home == null || work == null) { if (home == null || work == null) nav.back() }
    if (home == null || work == null) return

    Scaffold(
        modifier = Modifier.pulseBackground(),
        contentWindowInsets = WindowInsets(0),
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = { ScreenTopBar(stringResource(R.string.leave_reminders)) },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 32.dp)) {
            for (toWork in listOf(true, false)) {
                val r = data.reminders.forDirection(toWork)
                val (a, b) = if (toWork) home to work else work to home
                Group(
                    stringResource(if (toWork) R.string.home_to_work else R.string.work_to_home),
                    footer = if (toWork || !exact) null else stringResource(R.string.leave_reminders_footer),
                ) {
                    GroupSwitch(
                        stringResource(R.string.remind_me_to_leave),
                        "${a.name} → ${b.name}",
                        r.enabled,
                        icon = Icons.Outlined.NotificationsActive,
                    ) { on ->
                        if (on && !Notifications.allowed(context)) {
                            asking = toWork
                            AppLock.expectReturn()
                            notifyPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            if (on) Notifications.ensureChannels(context)
                            change(toWork) { it.copy(enabled = on) }
                        }
                    }
                    GroupRow(
                        stringResource(R.string.reminder_time),
                        icon = Icons.Outlined.Schedule,
                        onClick = { pickTimeFor = toWork },
                    ) {
                        Text(r.clock(), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Column {
                        DayRow(r.days) { day -> change(toWork) { it.copy(days = if (day in it.days) it.days - day else it.days + day) } }
                        if (r.days.isEmpty()) {
                            Text(
                                stringResource(R.string.reminder_choose_day),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
                            )
                        }
                    }
                }
            }
            if (!exact) {
                Group(footer = stringResource(R.string.leave_reminders_footer)) {
                    GroupRow(
                        stringResource(R.string.exact_alarms_title),
                        stringResource(R.string.exact_alarms_body),
                        icon = Icons.Outlined.Alarm,
                        showChevron = true,
                        subtitleMaxLines = Int.MAX_VALUE,
                        onClick = {
                            AppLock.expectReturn()
                            runCatching {
                                context.startActivity(
                                    android.content.Intent(
                                        android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                        android.net.Uri.fromParts("package", context.packageName, null),
                                    ),
                                )
                            }
                        },
                    )
                }
            }
        }
    }

    pickTimeFor?.let { toWork ->
        val r = data.reminders.forDirection(toWork)
        val state = rememberTimePickerState(initialHour = r.time.hour, initialMinute = r.time.minute, is24Hour = true)
        com.vknxworks.lijnctrl.ui.components.CtrlAlertDialog(
            onDismissRequest = { pickTimeFor = null },
            confirmButton = {
                TextButton(onClick = {
                    change(toWork) { it.copy(minuteOfDay = state.hour * 60 + state.minute) }
                    pickTimeFor = null
                }) { Text(stringResource(R.string.lock_ok)) }
            },
            dismissButton = { TextButton(onClick = { pickTimeFor = null }) { Text(stringResource(R.string.cancel)) } },
            text = { if (com.vknxworks.lijnctrl.ui.components.lowQuestion()) androidx.compose.material3.TimeInput(state) else TimePicker(state) },
        )
    }
}

/** Monday to Sunday as seven round toggles, each named in full for TalkBack. */
@Composable
private fun DayRow(days: Set<Int>, onToggle: (Int) -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        DayOfWeek.entries.forEach { d ->
            val on = d.value in days
            val name = d.getDisplayName(TextStyle.FULL_STANDALONE, locale).replaceFirstChar { it.titlecase(locale) }
            Box(
                Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .toggleable(value = on, role = Role.Checkbox, onValueChange = { onToggle(d.value) })
                    .semantics { contentDescription = name },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .then(if (on) Modifier.background(PulseColors.Strong) else Modifier.border(1.dp, CtrlColors.ControlOutline, CircleShape)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        d.getDisplayName(TextStyle.NARROW_STANDALONE, locale).uppercase(locale),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = if (on) PulseColors.OnStrong else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        modifier = Modifier.clearAndSetSemantics { },
                    )
                }
            }
        }
    }
}
