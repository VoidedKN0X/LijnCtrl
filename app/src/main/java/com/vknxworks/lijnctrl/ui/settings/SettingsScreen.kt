package com.vknxworks.lijnctrl.ui.settings

import com.vknxworks.lijnctrl.alerts.DisruptionAlerts
import com.vknxworks.lijnctrl.ui.theme.pulseBackground
import com.vknxworks.lijnctrl.ui.theme.PulseAccent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NearMe
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Password
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.lijnctrl.R
import com.vknxworks.lijnctrl.container
import com.vknxworks.lijnctrl.data.lock.LockVault
import com.vknxworks.lijnctrl.data.settings.AppSettings
import com.vknxworks.lijnctrl.data.settings.LockTimeout
import com.vknxworks.lijnctrl.data.settings.MessageLanguage
import com.vknxworks.lijnctrl.data.settings.NearbyRadius
import com.vknxworks.lijnctrl.data.settings.TimeStyle
import com.vknxworks.lijnctrl.ui.components.Group
import com.vknxworks.lijnctrl.ui.components.GroupChoice
import com.vknxworks.lijnctrl.ui.components.GroupRow
import com.vknxworks.lijnctrl.ui.components.GroupSwitch
import com.vknxworks.lijnctrl.ui.components.ScreenTopBar
import com.vknxworks.lijnctrl.ui.lock.AppLock
import com.vknxworks.lijnctrl.ui.lock.PinRequest
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val c = context.container
    val scope = rememberCoroutineScope()
    val s by c.settings.settings.collectAsStateWithLifecycle()
    val nav = com.vknxworks.lijnctrl.ui.nav.LocalNavigator.current
    fun update(t: (AppSettings) -> AppSettings) { scope.launch { c.settings.update(transform = t) } }

    /** Only when that is saved: the switch and the checks say the same. */
    fun alertsOn() {
        scope.launch {
            if (!c.settings.update { it.copy(disruptionAlerts = true) }) return@launch
            DisruptionAlerts.enable(context)
            runCatching { DisruptionAlerts.check(context, quiet = true) }
        }
    }

    Scaffold(
        modifier = Modifier.pulseBackground(),
        contentWindowInsets = WindowInsets(0),
        containerColor = androidx.compose.ui.graphics.Color.Transparent, contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
        topBar = { ScreenTopBar(stringResource(R.string.settings)) },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 32.dp)) {
            // No Appearance group: the Ctrl look is dark only, without wallpaper colours.
            Group(stringResource(R.string.departures), footer = stringResource(R.string.departures_footer)) {
                GroupChoice(
                    stringResource(R.string.show_times_as),
                    TimeStyle.entries.map { it to stringResource(it.label) },
                    s.timeStyle,
                    icon = Icons.Outlined.Schedule,
                ) { v -> update { it.copy(timeStyle = v) } }
                GroupChoice(
                    stringResource(R.string.disruption_language),
                    MessageLanguage.entries.map { it to it.label },
                    s.messageLanguage,
                    icon = Icons.Outlined.Translate,
                ) { v -> update { it.copy(messageLanguage = v, messageLanguageChosen = true) } }
            }

            Group(stringResource(R.string.tab_nearby), footer = stringResource(R.string.nearby_settings_footer)) {
                GroupChoice(
                    stringResource(R.string.nearby_distance),
                    NearbyRadius.entries.map { it to stringResource(R.string.within_x_m, it.metres) },
                    s.nearbyRadius,
                    icon = Icons.Outlined.NearMe,
                ) { v -> update { it.copy(nearbyRadius = v) } }
            }

            Group(stringResource(R.string.route_planner), footer = stringResource(R.string.route_planner_footer)) {
                GroupSwitch(
                    stringResource(R.string.use_transitous),
                    stringResource(R.string.use_transitous_subtitle),
                    s.useTransitous,
                    icon = Icons.Outlined.Directions,
                ) { v -> update { it.copy(useTransitous = v) } }
                GroupSwitch(
                    stringResource(R.string.route_history),
                    stringResource(R.string.route_history_subtitle),
                    s.planHistory,
                    icon = Icons.Outlined.History,
                ) { v ->
                    scope.launch {
                        // Turning it off also forgets what was kept.
                        if (c.settings.update { it.copy(planHistory = v) } && !v) c.planHistory.clear()
                    }
                }
                if (s.useTransitous) {
                    GroupRow(
                        stringResource(R.string.transitous_sources),
                        stringResource(R.string.transitous_sources_subtitle),
                        icon = Icons.Outlined.Info,
                        showChevron = true,
                        onClick = {
                            runCatching {
                                AppLock.expectReturn()
                                context.startActivity(
                                    android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(com.vknxworks.lijnctrl.data.plan.TransitousPlanner.SOURCES_URL))
                                        .addCategory(android.content.Intent.CATEGORY_BROWSABLE),
                                )
                            }
                        },
                    )
                }
            }

            // Alerts: disruptions on saved stops and lines (the bus alert is set from a trip page).
            val notifyPermission = androidx.activity.compose.rememberLauncherForActivityResult(
                androidx.activity.result.contract.ActivityResultContracts.RequestPermission(),
            ) { granted ->
                if (granted) {
                    alertsOn()
                }
            }
            Group(stringResource(R.string.alerts), footer = stringResource(R.string.alerts_footer)) {
                GroupSwitch(
                    stringResource(R.string.disruption_alerts),
                    stringResource(if (c.lockEnabled) R.string.disruption_alerts_locked else R.string.disruption_alerts_subtitle),
                    s.disruptionAlerts,
                    icon = Icons.Outlined.NotificationsActive,
                ) { v ->
                    if (v) {
                        if (com.vknxworks.lijnctrl.alerts.Notifications.allowed(context)) {
                            alertsOn()
                        } else {
                            AppLock.expectReturn()
                            notifyPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                        }
                    } else {
                        scope.launch { if (c.settings.update { it.copy(disruptionAlerts = false) }) DisruptionAlerts.disable(context) }
                    }
                }
            }

            val gtfsSaved by c.gtfsKey.hasKey.collectAsStateWithLifecycle()
            Group(stringResource(R.string.live_vehicles), footer = stringResource(R.string.live_vehicles_footer)) {
                GroupRow(
                    stringResource(R.string.gtfs_key),
                    stringResource(if (gtfsSaved) R.string.gtfs_key_set else R.string.gtfs_key_not_set),
                    icon = Icons.Outlined.DirectionsBus,
                    showChevron = true,
                    onClick = { nav.navigate(com.vknxworks.lijnctrl.ui.nav.GtfsKeyRoute) },
                )
            }

            ExportGroup()

            PrivacyGroup(s) { t -> update(t) }
        }
    }
}

/** Privacy and security: the shared Ctrl series app lock and screenshot protection. */
@Composable
private fun PrivacyGroup(s: AppSettings, update: ((AppSettings) -> AppSettings) -> Unit) {
    val context = LocalContext.current
    val c = context.container
    val bioAvailable = remember { AppLock.biometricAvailable(context) }
    val lockOn = c.vault.enabled
    Group(androidx.compose.ui.res.stringResource(R.string.pulse_appearance)) {
        GroupSwitch(
            androidx.compose.ui.res.stringResource(R.string.pulse_wallpaper),
            androidx.compose.ui.res.stringResource(R.string.pulse_wallpaper_subtitle),
            checked = PulseAccent.enabled,
            onChange = { PulseAccent.set(it) },
        )
        GroupSwitch(
            androidx.compose.ui.res.stringResource(R.string.island_reduce_transparency),
            androidx.compose.ui.res.stringResource(R.string.island_reduce_transparency_subtitle),
            checked = PulseAccent.reduceTransparency,
            onChange = { PulseAccent.changeReduceTransparency(it) },
        )
    }
    Group(
        stringResource(R.string.group_privacy_security),
        footer = if (lockOn) stringResource(R.string.app_lock_footer) else null,
    ) {
        GroupSwitch(
            stringResource(R.string.app_lock),
            stringResource(R.string.app_lock_subtitle),
            lockOn,
            icon = Icons.Outlined.Lock,
        ) { on -> AppLock.request = if (on) PinRequest.ENABLE else PinRequest.DISABLE }
        if (lockOn) {
            GroupRow(
                stringResource(R.string.lock_change_pin),
                stringResource(R.string.lock_change_pin_subtitle, LockVault.PIN_MIN),
                icon = Icons.Outlined.Password,
                showChevron = true,
                onClick = { AppLock.request = PinRequest.CHANGE },
            )
            GroupSwitch(
                stringResource(R.string.lock_fingerprint),
                stringResource(if (bioAvailable || c.vault.biometricEnabled) R.string.lock_fingerprint_subtitle else R.string.lock_fingerprint_unavailable),
                c.vault.biometricEnabled,
                icon = Icons.Outlined.Fingerprint,
            ) { on ->
                if (!on) c.vault.disableBiometric() else if (bioAvailable) AppLock.request = PinRequest.FINGERPRINT
            }
            GroupChoice(
                stringResource(R.string.lock_again),
                LockTimeout.entries.map { it to stringResource(it.label) },
                s.lockTimeout,
                icon = Icons.Outlined.Timer,
            ) { v -> update { it.copy(lockTimeout = v) } }
        }
        GroupSwitch(
            stringResource(R.string.hide_screenshots),
            stringResource(R.string.hide_screenshots_subtitle),
            s.hideScreenshots,
            icon = Icons.Outlined.VisibilityOff,
        ) { v -> update { it.copy(hideScreenshots = v) } }
        GroupSwitch(
            stringResource(R.string.hide_recents),
            stringResource(R.string.hide_recents_subtitle),
            s.hideRecents,
            icon = Icons.Outlined.Layers,
        ) { v -> update { it.copy(hideRecents = v) } }
    }
}
