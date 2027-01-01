package com.vknxworks.lijnctrl.ui.plan

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Work
import androidx.compose.foundation.combinedClickable
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.TripOrigin
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.lijnctrl.R
import com.vknxworks.lijnctrl.ui.components.textLines
import com.vknxworks.lijnctrl.container
import com.vknxworks.lijnctrl.data.api.BRUSSELS
import com.vknxworks.lijnctrl.data.lines.LineInfo
import com.vknxworks.lijnctrl.data.location.Locator
import com.vknxworks.lijnctrl.data.plan.Journey
import com.vknxworks.lijnctrl.data.plan.JourneyLeg
import com.vknxworks.lijnctrl.data.plan.PlanPoint
import com.vknxworks.lijnctrl.str
import com.vknxworks.lijnctrl.ui.components.LineBadge
import com.vknxworks.lijnctrl.ui.components.LocalBottomClearance
import com.vknxworks.lijnctrl.ui.components.MessageView
import com.vknxworks.lijnctrl.ui.components.PillButton
import com.vknxworks.lijnctrl.ui.components.TabTitle
import com.vknxworks.lijnctrl.ui.components.clockTime
import com.vknxworks.lijnctrl.ui.components.dayTime
import com.vknxworks.lijnctrl.ui.components.friendlyMessage
import com.vknxworks.lijnctrl.ui.components.rememberLineInfo
import com.vknxworks.lijnctrl.ui.lock.AppLock
import com.vknxworks.lijnctrl.ui.nav.JourneyRoute
import com.vknxworks.lijnctrl.ui.nav.LocalNavigator
import com.vknxworks.lijnctrl.ui.nav.PickPlaceRoute
import com.vknxworks.lijnctrl.ui.nav.SettingsRoute
import com.vknxworks.lijnctrl.ui.theme.Gutter
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

/** The Plan tab: a route from A to B, like De Lijn's own route planner. */
@Composable
fun PlanScreen() {
    val context = LocalContext.current
    val c = context.container
    val nav = LocalNavigator.current
    val scope = rememberCoroutineScope()
    val settings by c.settings.settings.collectAsStateWithLifecycle()
    val s = PlanState
    var pickDate by remember { mutableStateOf(false) }
    var pickTime by remember { mutableStateOf(false) }
    val history by c.planHistory.entries.collectAsStateWithLifecycle()
    val home by c.places.home.collectAsStateWithLifecycle()
    val work by c.places.work.collectAsStateWithLifecycle()

    fun plan() {
        val from = s.from ?: return
        val to = s.to ?: return
        if (s.planning) return
        s.planning = true
        s.error = null
        scope.launch {
            try {
                suspend fun resolve(p: PlanPoint): PlanPoint? {
                    if (!p.isMyLocation) return p
                    val loc = Locator.current(context) ?: return null
                    return p.copy(latitude = loc.latitude, longitude = loc.longitude)
                }
                val a = resolve(from)
                val b = resolve(to)
                if (a == null || b == null) {
                    s.error = str(R.string.no_location_fix)
                    s.results = null
                    return@launch
                }
                val time = if (s.mode == TimeMode.NOW) Instant.now() else s.time ?: Instant.now()
                s.results = c.transitous.plan(a, b, time, s.mode == TimeMode.ARRIVE_BY, leaveNow = s.mode == TimeMode.NOW)
                // Remembers from and to as you chose them ("my location" stays "my location", not where you were).
                if (settings.planHistory) runCatching { c.planHistory.add(from, to) }
            } catch (e: kotlin.coroutines.cancellation.CancellationException) {
                throw e
            } catch (e: Throwable) {
                s.error = e.friendlyMessage()
                s.results = null
            } finally {
                s.planning = false
            }
        }
    }

    // "My location" needs the location permission; asked once, when you plan from or to it.
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { granted ->
        if (granted.values.any { it }) plan() else s.error = str(R.string.location_needed_for_my_location)
    }
    fun planChecked() {
        val needsLocation = s.from?.isMyLocation == true || s.to?.isMyLocation == true
        if (needsLocation && !Locator.hasPermission(context)) {
            AppLock.expectReturn()
            permission.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
        } else plan()
    }

    // A Go home / Go to work shortcut (or a place just saved for one): plan as soon as the tab is shown.
    androidx.compose.runtime.LaunchedEffect(s.autoPlan, settings.useTransitous) {
        if (!s.autoPlan) return@LaunchedEffect
        s.autoPlan = false
        if (settings.useTransitous && s.from != null && s.to != null) planChecked()
    }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        TabTitle(stringResource(R.string.tab_plan))
        val list = androidx.compose.foundation.lazy.rememberLazyListState()
        com.vknxworks.lijnctrl.ui.nav.ScrollToTopOnReselect(com.vknxworks.lijnctrl.ui.nav.PlanRoute, list)
        LazyColumn(
            Modifier.fillMaxSize(),
            state = list,
            contentPadding = PaddingValues(start = Gutter, end = Gutter, bottom = 24.dp + LocalBottomClearance.current),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Surface(shape = com.vknxworks.lijnctrl.ui.theme.CtrlShapes.Card, color = MaterialTheme.colorScheme.surface, border = com.vknxworks.lijnctrl.ui.theme.CardBorder, modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).padding(vertical = 4.dp)) {
                            EndRow(Icons.Outlined.TripOrigin, stringResource(R.string.from), s.from) { nav.navigate(PickPlaceRoute(forFrom = true)) }
                            HorizontalDivider(Modifier.padding(start = 52.dp), color = com.vknxworks.lijnctrl.ui.theme.CtrlColors.Divider)
                            EndRow(Icons.Outlined.Flag, stringResource(R.string.to), s.to) { nav.navigate(PickPlaceRoute(forFrom = false)) }
                        }
                        IconButton(onClick = {
                            val f = s.from
                            s.from = s.to
                            s.to = f
                            s.results = null
                        }) { Icon(Icons.Outlined.SwapVert, stringResource(R.string.swap)) }
                    }
                }
            }
            // One tap: from where you are to Home or Work, leaving now.
            item {
                TwoCards { half ->
                    listOf(
                        Triple(com.vknxworks.lijnctrl.data.plan.SavedPlacesRepository.Slot.HOME, home, Icons.Outlined.Home),
                        Triple(com.vknxworks.lijnctrl.data.plan.SavedPlacesRepository.Slot.WORK, work, Icons.Outlined.Work),
                    ).forEach { (slot, place, icon) ->
                        QuickPlace(
                            label = stringResource(if (slot == com.vknxworks.lijnctrl.data.plan.SavedPlacesRepository.Slot.HOME) R.string.go_home else R.string.go_to_work),
                            place = place?.name,
                            icon = icon,
                            modifier = half,
                            onGo = {
                                if (place == null) {
                                    nav.navigate(PickPlaceRoute(forFrom = false, saveAs = slot.name, thenPlan = true))
                                } else {
                                    Shortcuts.reportUsed(context, slot)
                                    s.goTo(place.toPoint(), plan = false)
                                    if (settings.useTransitous) planChecked()
                                }
                            },
                            onChange = { nav.navigate(PickPlaceRoute(forFrom = false, saveAs = slot.name)) },
                            onRemove = { scope.launch { c.places.set(slot, null) } },
                            onPin = if (Shortcuts.canPin(context)) ({
                                if (!Shortcuts.pin(context, slot)) android.widget.Toast.makeText(context, str(R.string.shortcut_pin_failed), android.widget.Toast.LENGTH_SHORT).show()
                            }) else null,
                        )
                    }
                }
            }
            // Between Home and Work, either way, leaving now: shown once both are saved.
            val h = home
            val w = work
            if (h != null && w != null) {
                item {
                    TwoCards { half ->
                        listOf(h to w, w to h).forEachIndexed { i, (a, b) ->
                            BetweenPlaces(
                                label = stringResource(if (i == 0) R.string.home_to_work else R.string.work_to_home),
                                detail = "${a.name} → ${b.name}",
                                modifier = half,
                            ) {
                                s.from = a.toPoint()
                                s.to = b.toPoint()
                                s.mode = TimeMode.NOW
                                s.time = null
                                s.results = null
                                s.error = null
                                if (settings.useTransitous) planChecked()
                            }
                        }
                    }
                }
                // A weekday "time to leave" reminder for that route.
                item {
                    val reminders = c.saved.data.collectAsStateWithLifecycle().value.reminders.filter { it.active }
                    val names = listOf(true to stringResource(R.string.home_to_work), false to stringResource(R.string.work_to_home))
                    BetweenPlaces(
                        label = stringResource(R.string.leave_reminders),
                        detail = names.mapNotNull { (toWork, name) -> reminders.firstOrNull { it.toWork == toWork }?.let { "$name ${it.clock()}" } }
                            .joinToString(" · ").ifEmpty { stringResource(R.string.leave_reminders_off) },
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Outlined.NotificationsActive,
                        chevron = true,
                    ) { nav.navigate(com.vknxworks.lijnctrl.ui.nav.LeaveRemindersRoute) }
                }
            }
            item {
                // Wraps onto a second line when the three don't fit (large text, German), instead of squeezing the last one.
                androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TimeMode.entries.forEach { m ->
                        com.vknxworks.lijnctrl.ui.components.CtrlChip(
                            selected = s.mode == m,
                            onClick = {
                                s.mode = m
                                if (m != TimeMode.NOW && s.time == null) s.time = Instant.now()
                            },
                            label = {
                                Text(
                                    stringResource(
                                        when (m) {
                                            TimeMode.NOW -> R.string.leave_now
                                            TimeMode.DEPART_AT -> R.string.leave_at
                                            TimeMode.ARRIVE_BY -> R.string.arrive_by
                                        },
                                    ),
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            },
                        )
                    }
                }
            }
            if (s.mode != TimeMode.NOW) {
                item {
                    val t = s.time ?: Instant.now()
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { pickDate = true }, shape = com.vknxworks.lijnctrl.ui.theme.CtrlShapes.Control, border = com.vknxworks.lijnctrl.ui.theme.ControlBorder, colors = com.vknxworks.lijnctrl.ui.components.ctrlSecondaryButtonColors()) {
                            Text(dayLabel(t.atZone(BRUSSELS).toLocalDate()))
                        }
                        OutlinedButton(onClick = { pickTime = true }, shape = com.vknxworks.lijnctrl.ui.theme.CtrlShapes.Control, border = com.vknxworks.lijnctrl.ui.theme.ControlBorder, colors = com.vknxworks.lijnctrl.ui.components.ctrlSecondaryButtonColors()) {
                            Icon(Icons.Outlined.Schedule, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(clockTime(t))
                        }
                    }
                }
            }
            if (!settings.useTransitous) {
                // Routes come from Transitous: asked once, here or at setup, because it receives where you're going.
                item {
                    Surface(shape = com.vknxworks.lijnctrl.ui.theme.CtrlShapes.Card, color = MaterialTheme.colorScheme.surface, border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(stringResource(R.string.transitous_prompt_title), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(stringResource(R.string.transitous_prompt_body), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            PillButton(
                                stringResource(R.string.turn_on_transitous),
                                onClick = { scope.launch { c.settings.update { it.copy(useTransitous = true) } } },
                                icon = Icons.Outlined.Directions,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            } else {
                item {
                    PillButton(
                        if (s.planning) stringResource(R.string.planning) else stringResource(R.string.plan_route),
                        onClick = ::planChecked,
                        enabled = s.from != null && s.to != null && !s.planning,
                        icon = Icons.Outlined.Directions,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                item {
                    Text(
                        stringResource(R.string.planner_transitous_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.clickable { nav.navigate(SettingsRoute) },
                    )
                }
            }
            val results = s.results
            val err = s.error
            when {
                err != null -> item { Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }
                results == null -> if (!s.planning && settings.planHistory && history.isNotEmpty()) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            com.vknxworks.lijnctrl.ui.components.CtrlLabel(stringResource(R.string.recent_routes), Modifier.weight(1f))
                            TextButton(onClick = { scope.launch { c.planHistory.clear() } }) { Text(stringResource(R.string.clear_history)) }
                        }
                    }
                    item {
                        Surface(shape = com.vknxworks.lijnctrl.ui.theme.CtrlShapes.Card, color = MaterialTheme.colorScheme.surface, border = com.vknxworks.lijnctrl.ui.theme.CardBorder, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(vertical = 4.dp)) {
                                history.forEachIndexed { i, h ->
                                    if (i > 0) HorizontalDivider(Modifier.padding(start = 52.dp), color = com.vknxworks.lijnctrl.ui.theme.CtrlColors.Divider)
                                    HistoryRow(
                                        h,
                                        onClick = {
                                            s.from = h.from.toPoint()
                                            s.to = h.to.toPoint()
                                            s.results = null
                                            planChecked()
                                        },
                                        onRemove = { scope.launch { c.planHistory.remove(h) } },
                                    )
                                }
                            }
                        }
                    }
                }
                results.isEmpty() -> item {
                    // The list already keeps clear of the bottom bar: the message takes the height it needs.
                    androidx.compose.runtime.CompositionLocalProvider(LocalBottomClearance provides 0.dp) {
                        MessageView(
                            Icons.Outlined.Directions,
                            stringResource(R.string.no_routes_found),
                            stringResource(R.string.no_routes_found_body_transitous),
                            Modifier.heightIn(min = 300.dp),
                        )
                    }
                }
                else -> {
                    if (results.any { j -> j.legs.any { it.path.size >= 2 } }) {
                        item {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                com.vknxworks.lijnctrl.ui.components.CtrlLabel(pluralStringResource(R.plurals.routes_found, results.size, results.size), Modifier.weight(1f))
                                OutlinedButton(onClick = { nav.navigate(com.vknxworks.lijnctrl.ui.nav.RouteMapRoute(0)) }, shape = com.vknxworks.lijnctrl.ui.theme.CtrlShapes.Control, border = com.vknxworks.lijnctrl.ui.theme.ControlBorder, colors = com.vknxworks.lijnctrl.ui.components.ctrlSecondaryButtonColors()) {
                                    Icon(Icons.Outlined.Map, null, Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(stringResource(R.string.show_on_map))
                                }
                            }
                        }
                    }
                    itemsIndexed(results, key = { i, j -> "$i-${j.signature}" }) { i, j ->
                    JourneyCard(j) { nav.navigate(JourneyRoute(i)) }
                    }
                }
            }
        }
    }

    if (pickDate) {
        val initial = (s.time ?: Instant.now()).atZone(BRUSSELS).toLocalDate()
        val state = rememberDatePickerState(initialSelectedDateMillis = initial.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
        DatePickerDialog(
            onDismissRequest = { pickDate = false },
            modifier = com.vknxworks.lijnctrl.ui.theme.CtrlDialogModifier,
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { ms ->
                        val day = Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate()
                        val clock = (s.time ?: Instant.now()).atZone(BRUSSELS).toLocalTime()
                        s.time = day.atTime(clock).atZone(BRUSSELS).toInstant()
                        s.results = null
                    }
                    pickDate = false
                }) { Text(stringResource(R.string.lock_ok)) }
            },
            dismissButton = { TextButton(onClick = { pickDate = false }) { Text(stringResource(R.string.cancel)) } },
        ) { DatePicker(state, Modifier.verticalScroll(rememberScrollState())) }
    }
    if (pickTime) {
        val now = (s.time ?: Instant.now()).atZone(BRUSSELS)
        val state = rememberTimePickerState(initialHour = now.hour, initialMinute = now.minute, is24Hour = true)
        com.vknxworks.lijnctrl.ui.components.CtrlAlertDialog(
            onDismissRequest = { pickTime = false },
            confirmButton = {
                TextButton(onClick = {
                    val day = (s.time ?: Instant.now()).atZone(BRUSSELS).toLocalDate()
                    s.time = day.atTime(LocalTime.of(state.hour, state.minute)).atZone(BRUSSELS).toInstant()
                    s.results = null
                    pickTime = false
                }) { Text(stringResource(R.string.lock_ok)) }
            },
            dismissButton = { TextButton(onClick = { pickTime = false }) { Text(stringResource(R.string.cancel)) } },
            text = { if (com.vknxworks.lijnctrl.ui.components.lowQuestion()) androidx.compose.material3.TimeInput(state) else TimePicker(state) },
        )
    }
}

/**
 * A Home or Work button: tap to plan from where you are to there, now (or to pick the place, the first time).
 * Long-press to change or remove it.
 */
@Composable
private fun QuickPlace(
    label: String,
    place: String?,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier,
    onGo: () -> Unit,
    onChange: () -> Unit,
    onRemove: () -> Unit,
    onPin: (() -> Unit)?,
) {
    var menu by remember { mutableStateOf(false) }
    Box(modifier) {
        Surface(
            shape = com.vknxworks.lijnctrl.ui.theme.CtrlShapes.Card,
            color = MaterialTheme.colorScheme.surface,
            border = com.vknxworks.lijnctrl.ui.theme.CardBorder,
            modifier = Modifier.fillMaxWidth().fillMaxHeight().combinedClickable(onClick = onGo, onLongClick = { menu = true }),
        ) {
            Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(label, style = MaterialTheme.typography.titleSmall, maxLines = textLines(2), overflow = TextOverflow.Ellipsis)
                    Text(
                        place ?: stringResource(R.string.tap_to_set),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = textLines(1),
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        com.vknxworks.lijnctrl.ui.components.CtrlDropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            androidx.compose.material3.DropdownMenuItem(colors = com.vknxworks.lijnctrl.ui.components.ctrlMenuItemColors(), text = { Text(stringResource(R.string.change_place)) }, onClick = { menu = false; onChange() })
            if (onPin != null) {
                androidx.compose.material3.DropdownMenuItem(colors = com.vknxworks.lijnctrl.ui.components.ctrlMenuItemColors(), text = { Text(stringResource(R.string.add_to_home_screen)) }, onClick = { menu = false; onPin() })
            }
            if (place != null) {
                androidx.compose.material3.DropdownMenuItem(colors = com.vknxworks.lijnctrl.ui.components.ctrlMenuItemColors(),
                    text = { Text(stringResource(R.string.remove), color = MaterialTheme.colorScheme.error) },
                    onClick = { menu = false; onRemove() },
                )
            }
        }
    }
}

/** Two cards beside each other, equally tall; with large text under each other, or each line would hold only one word. */
@Composable
private fun TwoCards(cards: @Composable (Modifier) -> Unit) {
    if (androidx.compose.ui.platform.LocalDensity.current.fontScale >= 1.5f) Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { cards(Modifier.fillMaxWidth()) }
    else Row(Modifier.height(androidx.compose.foundation.layout.IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) { cards(Modifier.weight(1f).fillMaxHeight()) }
}

/** "Home → Work" or "Work → Home": tap to plan between your two saved places, leaving now. */
@Composable
private fun BetweenPlaces(
    label: String,
    detail: String,
    modifier: Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Outlined.Directions,
    chevron: Boolean = false,
    onClick: () -> Unit,
) {
    Surface(
        shape = com.vknxworks.lijnctrl.ui.theme.CtrlShapes.Card,
        color = MaterialTheme.colorScheme.surface,
        border = com.vknxworks.lijnctrl.ui.theme.CardBorder,
        onClick = onClick,
        modifier = modifier,
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.titleSmall, maxLines = textLines(2), overflow = TextOverflow.Ellipsis)
                Text(
                    detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = textLines(2),
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (chevron) Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** A route from the history: from and to, and when you last planned it. Tap to plan it again. */
@Composable
private fun HistoryRow(h: com.vknxworks.lijnctrl.data.plan.PlanHistoryEntry, onClick: () -> Unit, onRemove: () -> Unit) {
    val myLocation = stringResource(R.string.my_location)
    fun label(p: com.vknxworks.lijnctrl.data.plan.SavedPoint) = if (p.isMyLocation) myLocation else p.name
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(start = 16.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Outlined.History, null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(label(h.from), style = MaterialTheme.typography.bodyLarge, maxLines = textLines(2), overflow = TextOverflow.Ellipsis)
            Text(
                "→ ${label(h.to)}",
                style = MaterialTheme.typography.bodyMedium,
                maxLines = textLines(2),
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                dayTime(Instant.ofEpochMilli(h.plannedAt)),
                style = com.vknxworks.lijnctrl.ui.theme.CtrlType.DataSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onRemove) {
            Icon(Icons.Outlined.Close, stringResource(R.string.remove_from_history), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun dayLabel(day: LocalDate): String {
    val today = LocalDate.now(BRUSSELS)
    return when (day) {
        today -> stringResource(R.string.today)
        today.plusDays(1) -> stringResource(R.string.tomorrow)
        else -> com.vknxworks.lijnctrl.ui.components.day(day.atStartOfDay(BRUSSELS).toInstant())
    }
}

@Composable
private fun EndRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, point: PlanPoint?, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            com.vknxworks.lijnctrl.ui.components.CtrlLabel(label)
            Text(
                point?.name ?: stringResource(R.string.choose_a_place),
                style = MaterialTheme.typography.bodyLarge,
                color = if (point == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                maxLines = textLines(2),
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** The badge for a ride: De Lijn's colours when the line is known, otherwise the planner's. */
fun legBadgeInfo(leg: JourneyLeg, lines: Map<String, LineInfo>): LineInfo? {
    leg.line?.let { k -> lines[k.toString()]?.let { return it } }
    val text = leg.badge ?: return null
    return LineInfo(entity = "", line = "", publicNumber = text, foreground = leg.badgeForeground, background = leg.badgeBackground)
}

/** A route in the results: times, length, changes, and the rides in order. */
@Composable
fun JourneyCard(j: Journey, onClick: (() -> Unit)?) {
    val lines = rememberLineInfo(j.legs.mapNotNull { it.line })
    Surface(
        shape = com.vknxworks.lijnctrl.ui.theme.CtrlShapes.Card,
        color = MaterialTheme.colorScheme.surface,
        border = com.vknxworks.lijnctrl.ui.theme.CardBorder,
        modifier = Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${dayTime(j.start)}  →  ${clockTime(j.end)}",
                    style = com.vknxworks.lijnctrl.ui.theme.CtrlType.Readout.copy(fontSize = 18.sp),
                    modifier = Modifier.weight(1f),
                )
                Text(durationText(j.minutes), style = com.vknxworks.lijnctrl.ui.theme.CtrlType.Data.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.primary)
                if (onClick != null) Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                j.legs.forEachIndexed { i, leg ->
                    if (i > 0) Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, Modifier.size(18.dp).align(Alignment.CenterVertically), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (leg.isWalk) {
                        Row(Modifier.align(Alignment.CenterVertically), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Outlined.DirectionsWalk, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${leg.minutes}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        Box(Modifier.align(Alignment.CenterVertically)) { LineBadge(legBadgeInfo(leg, lines), leg.badge ?: "?", minWidth = 36.dp) }
                    }
                }
            }
            val firstRide = j.legs.firstOrNull { !it.isWalk }
            Text(
                listOfNotNull(
                    if (j.walkOnly) stringResource(R.string.walk_only) else pluralStringResource(R.plurals.changes, j.transfers, j.transfers),
                    firstRide?.let { stringResource(R.string.board_at_x_y, it.fromName, clockTime(it.start)) },
                    if (j.legs.any { it.live }) stringResource(R.string.live) else null,
                ).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = textLines(2),
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun durationText(minutes: Long): String =
    if (minutes < 60) stringResource(R.string.x_min_short, minutes.toInt())
    else stringResource(R.string.x_h_y_min, (minutes / 60).toInt(), (minutes % 60).toInt())
