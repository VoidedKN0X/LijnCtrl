package com.vknxworks.lijnctrl.data.settings

import java.io.File
import java.io.IOException
import android.content.Context
import androidx.annotation.StringRes
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.vknxworks.lijnctrl.R
import com.vknxworks.lijnctrl.data.appDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

enum class ThemeChoice(@StringRes val label: Int) {
    SYSTEM(R.string.theme_system), DARK(R.string.theme_dark), LIGHT(R.string.theme_light), BLACK(R.string.theme_black),
}

/** How long the app can be in the background before the app lock asks again. -1: only after a restart. */
enum class LockTimeout(@StringRes val label: Int, val millis: Long) {
    IMMEDIATELY(R.string.lock_again_immediately, 0L),
    MINUTE_1(R.string.lock_again_1m, 60_000L),
    MINUTES_5(R.string.lock_again_5m, 5 * 60_000L),
    MINUTES_15(R.string.lock_again_15m, 15 * 60_000L),
    HOUR_1(R.string.lock_again_1h, 60 * 60_000L),
    RESTART(R.string.lock_again_restart, -1L),
}

/** How departure times are written. */
enum class TimeStyle(@StringRes val label: Int) {
    /** "Now", "4 min", and the clock time once it's more than an hour away. */
    MINUTES(R.string.time_style_minutes),
    /** "14:32". */
    CLOCK(R.string.time_style_clock),
}

/** Language for disruption messages; [key] is the name De Lijn uses in its translations. */
enum class MessageLanguage(val key: String, val label: String) {
    ENGLISH("engels", "English"),
    DUTCH("nederlands", "Nederlands"),
    FRENCH("frans", "Français"),
    GERMAN("duits", "Deutsch"),
    ;

    companion object {
        /** The phone's language when De Lijn writes messages in it (en/nl/fr/de), else English. */
        fun forPhone(): MessageLanguage = when (java.util.Locale.getDefault().language) {
            "nl" -> DUTCH
            "fr" -> FRENCH
            "de" -> GERMAN
            else -> ENGLISH
        }
    }
}

/** How far the Nearby tab looks for stops. */
enum class NearbyRadius(val metres: Int) {
    M500(500), M750(750), M1000(1000), M1500(1500), M2000(2000),
}

data class AppSettings(
    val theme: ThemeChoice = ThemeChoice.SYSTEM,
    val dynamicColor: Boolean = false,
    val timeStyle: TimeStyle = TimeStyle.MINUTES,
    /** Language for disruption messages: the user's choice, or the phone's language until they pick one. */
    val messageLanguage: MessageLanguage = MessageLanguage.forPhone(),
    /** True once the user picked [messageLanguage] themselves; until then it follows the phone's language. */
    val messageLanguageChosen: Boolean = false,
    /** Distance for Nearby, the list and the map's "Search this area". */
    val nearbyRadius: NearbyRadius = NearbyRadius.M1000,
    /**
     * Use Transitous for route planning and for address and place search. What you plan and type for those goes
     * to transitous.org; off until you turn it on (at setup or in Settings).
     */
    val useTransitous: Boolean = false,
    /** Remember the routes you plan (from and to only), on this phone. On by default. */
    val planHistory: Boolean = true,
    /** Notify about new disruptions on saved stops and lines (checked every half hour). Off by default. */
    val disruptionAlerts: Boolean = false,
    val lockTimeout: LockTimeout = LockTimeout.IMMEDIATELY,
    /** Hide in screenshots: FLAG_SECURE on the app's windows (which also blanks the recent-apps preview). */
    val hideScreenshots: Boolean = false,
    /** Hide in recent apps: the recent-apps view shows a blank card. Screenshots still work. */
    val hideRecents: Boolean = false,
)

class SettingsRepository(private val context: Context, scope: CoroutineScope) {
    private object K {
        val theme = stringPreferencesKey("theme")
        val dynamic = booleanPreferencesKey("dynamic_color")
        val timeStyle = stringPreferencesKey("time_style")
        val language = stringPreferencesKey("message_language")
        val radius = stringPreferencesKey("nearby_radius")
        val useTransitous = booleanPreferencesKey("use_transitous")
        // Before 0.7.0 these were two separate switches; either one being on carries over.
        val oldTransitous = booleanPreferencesKey("transitous_routes")
        val oldAddressSearch = booleanPreferencesKey("address_search")
        val planHistory = booleanPreferencesKey("plan_history_on")
        val disruptionAlerts = booleanPreferencesKey("disruption_alerts")
        val lockTimeout = stringPreferencesKey("lock_timeout")
        val hideScreenshots = booleanPreferencesKey("hide_screenshots")
        val hideRecents = booleanPreferencesKey("hide_recents")
    }

    /** The settings file. While it can't be read, the disruption alerts stay as they are. */
    val safe = SafePrefs(context.appDataStore, File(context.filesDir, "datastore/lijnctrl.preferences_pb")) {
        it[K.hideScreenshots] = true
        it[K.hideRecents] = true
    }

    /** The settings; the cautious ones ([safe]) until the saved ones have been read. */
    val settings: StateFlow<AppSettings> = safe.dataOrCautious
        .map { it.toSettings() }
        .stateIn(scope, SharingStarted.Eagerly, safe.cautious.toSettings())

    /**
     * The saved settings, read from disk if need be, or the cautious ones when they can't be. For work that runs without
     * the app on screen (a fresh process), where [settings] may not have been read yet.
     */
    suspend fun current(): AppSettings = safe.dataOrCautious.first().toSettings()

    /** The user's own settings, or null while they can't be read. */
    suspend fun saved(): AppSettings? = safe.dataOrCautious.first().takeIf { it !== safe.cautious }?.toSettings()

    private fun Preferences.toSettings() = AppSettings(
        theme = enumOr(this[K.theme], ThemeChoice.SYSTEM),
        dynamicColor = this[K.dynamic] ?: false,
        timeStyle = enumOr(this[K.timeStyle], TimeStyle.MINUTES),
        messageLanguage = chosenLanguage() ?: MessageLanguage.forPhone(),
        messageLanguageChosen = chosenLanguage() != null,
        nearbyRadius = enumOr(this[K.radius], NearbyRadius.M1000),
        useTransitous = this[K.useTransitous] ?: ((this[K.oldTransitous] ?: false) || (this[K.oldAddressSearch] ?: false)),
        planHistory = this[K.planHistory] ?: true,
        disruptionAlerts = this[K.disruptionAlerts] ?: false,
        lockTimeout = enumOr(this[K.lockTimeout], LockTimeout.IMMEDIATELY),
        hideScreenshots = this[K.hideScreenshots] ?: false,
        hideRecents = this[K.hideRecents] ?: false,
    )

    private val _notSaved = MutableSharedFlow<Unit>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    /** A change that couldn't be saved although the settings can be read: the app says so ([com.vknxworks.lijnctrl.ui.components.NotSavedNotice]). */
    val notSaved: SharedFlow<Unit> = _notSaved

    /** Saves a change. False when that isn't possible: then nothing changed. */
    suspend fun update(quiet: Boolean = false, transform: (AppSettings) -> AppSettings): Boolean {
        try {
            safe.edit { p ->
                val s = transform(p.toSettings())
                p[K.theme] = s.theme.name
                p[K.dynamic] = s.dynamicColor
                p[K.timeStyle] = s.timeStyle.name
                // Only a language the user picked is stored, so an unpicked one keeps following the phone.
                if (s.messageLanguageChosen) p[K.language] = s.messageLanguage.name else p.remove(K.language)
                p[K.radius] = s.nearbyRadius.name
                p[K.useTransitous] = s.useTransitous
                p.remove(K.oldTransitous)
                p.remove(K.oldAddressSearch)
                p[K.planHistory] = s.planHistory
                p[K.disruptionAlerts] = s.disruptionAlerts
                p[K.lockTimeout] = s.lockTimeout.name
                p[K.hideScreenshots] = s.hideScreenshots
                p[K.hideRecents] = s.hideRecents
            }
            return true
        } catch (e: IOException) {
            if (!quiet && !safe.unreadable.value) _notSaved.tryEmit(Unit)
            return false
        }
    }

    private fun Preferences.chosenLanguage(): MessageLanguage? =
        this[K.language]?.let { n -> MessageLanguage.entries.firstOrNull { it.name == n } }

    private inline fun <reified E : Enum<E>> enumOr(name: String?, default: E): E =
        name?.let { n -> enumValues<E>().firstOrNull { it.name == n } } ?: default
}
