package com.vknxworks.lijnctrl.data.saved

import java.io.IOException
import com.vknxworks.lijnctrl.data.settings.SafePrefs
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import com.vknxworks.lijnctrl.data.plan.PlanHistoryRepository
import com.vknxworks.lijnctrl.str
import com.vknxworks.lijnctrl.R
import android.widget.Toast
import android.content.Context
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.vknxworks.lijnctrl.data.api.DeLijnApi
import com.vknxworks.lijnctrl.data.crypto.DataKeyStore
import com.vknxworks.lijnctrl.data.favourites.SavedLine
import com.vknxworks.lijnctrl.data.favourites.SavedStop
import com.vknxworks.lijnctrl.data.plan.LeaveReminder
import com.vknxworks.lijnctrl.data.plan.PlanHistoryEntry
import com.vknxworks.lijnctrl.data.plan.SavedPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer

/**
 * Everything LijnCtrl remembers about where you travel: saved stops and lines, the lines you chose to see per
 * stop, recent routes, Home and Work, and which disruptions you were already told about (their ids name your
 * saved stops and lines). Kept only on this phone, in one encrypted file (`saved.json`, see [SealedStore]).
 */
@Serializable
data class SavedData(
    val stops: List<SavedStop> = emptyList(),
    val lines: List<SavedLine> = emptyList(),
    /** Stop (as "entity_number") to the lines shown there (as "entity_line"), sorted. */
    val filters: Map<String, List<String>> = emptyMap(),
    /** Recent routes, newest first. */
    val history: List<PlanHistoryEntry> = emptyList(),
    val home: SavedPoint? = null,
    val work: SavedPoint? = null,
    /** Disruptions already notified about (disruption alerts). */
    val seen: Set<String> = emptySet(),
    /** "Time to leave" reminders for the route between Home and Work. */
    val reminders: List<LeaveReminder> = emptyList(),
)

typealias SavedStore = SealedStore<SavedData>

/** The saved data's store: `filesDir/saved.json`, encrypted with the data key in [keys]. */
fun savedStore(context: Context, scope: CoroutineScope, keys: DataKeyStore, settings: SafePrefs): SavedStore = SealedStore(
    dir = context.filesDir,
    name = "saved.json",
    keys = keys,
    old = SettingsStoreHome(settings),
    empty = SavedData(),
    encode = { DeLijnApi.JSON.encodeToString(SavedData.serializer(), it).toByteArray(Charsets.UTF_8) },
    decode = { DeLijnApi.JSON.decodeFromString(SavedData.serializer(), String(it, Charsets.UTF_8)) },
    scope = scope,
    merge = SavedData::with,
    onNotSaved = { scope.launch(Dispatchers.Main) { Toast.makeText(context, str(R.string.not_saved), Toast.LENGTH_LONG).show() } },
)

/** This, with what it doesn't have of [older]: saved data that couldn't be opened for a while. What is newer wins. */
internal fun SavedData.with(older: SavedData): SavedData = SavedData(
    stops = (stops + older.stops).distinctBy { it.key },
    lines = (lines + older.lines).distinctBy { it.key },
    filters = older.filters + filters,
    history = (history + older.history).distinctBy { it.key }.sortedByDescending { it.plannedAt }.take(PlanHistoryRepository.MAX),
    home = home ?: older.home,
    work = work ?: older.work,
    seen = seen + older.seen,
    reminders = (reminders + older.reminders).distinctBy { it.toWork },
)

/**
 * The saved data as it was kept before it was encrypted: seven values in the settings store (DataStore), next to the
 * settings. Read once, moved into the encrypted file and removed here (the settings themselves stay).
 */
private class SettingsStoreHome(private val store: SafePrefs) : OldHome<SavedData> {
    private val stops = stringPreferencesKey("saved_stops")
    private val lines = stringPreferencesKey("saved_lines")
    private val filters = stringPreferencesKey("line_filters")
    private val history = stringPreferencesKey("plan_history")
    private val home = stringPreferencesKey("place_home")
    private val work = stringPreferencesKey("place_work")
    private val seen = stringSetPreferencesKey("disruptions_seen")
    private val reminders = stringPreferencesKey("leave_reminders")

    private val stopList = ListSerializer(SavedStop.serializer())
    private val lineList = ListSerializer(SavedLine.serializer())
    private val filterMap = MapSerializer(String.serializer(), ListSerializer(String.serializer()))
    private val historyList = ListSerializer(PlanHistoryEntry.serializer())
    private val reminderList = ListSerializer(LeaveReminder.serializer())

    override suspend fun read(): OldHome.Found<SavedData> {
        val p = store.dataOrCautious.first()
        // Not known is not "nothing there": asked again later.
        if (p === store.cautious) throw IOException("the settings can't be read")
        var complete = true
        fun <T> dec(raw: String?, serializer: KSerializer<T>): T? {
            if (raw == null) return null
            return try {
                DeLijnApi.JSON.decodeFromString(serializer, raw)
            } catch (e: Exception) {
                complete = false
                null
            }
        }
        val data = SavedData(
            stops = dec(p[stops], stopList) ?: emptyList(),
            lines = dec(p[lines], lineList) ?: emptyList(),
            filters = dec(p[filters], filterMap)?.mapValues { it.value.distinct().sorted() } ?: emptyMap(),
            history = dec(p[history], historyList) ?: emptyList(),
            home = dec(p[home], SavedPoint.serializer()),
            work = dec(p[work], SavedPoint.serializer()),
            seen = p[seen]?.toSet() ?: emptySet(),
            reminders = dec(p[reminders], reminderList) ?: emptyList(),
        )
        val present = p.contains(stops) || p.contains(lines) || p.contains(filters) || p.contains(history) ||
            p.contains(home) || p.contains(work) || p.contains(seen) || p.contains(reminders)
        return OldHome.Found(data, present, complete)
    }

    override suspend fun clear() {
        store.edit { p ->
            p.remove(stops)
            p.remove(lines)
            p.remove(filters)
            p.remove(history)
            p.remove(home)
            p.remove(work)
            p.remove(seen)
            p.remove(reminders)
        }
    }
}
