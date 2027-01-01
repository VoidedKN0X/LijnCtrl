package com.vknxworks.lijnctrl

import com.vknxworks.lijnctrl.alerts.Notifications
import com.vknxworks.lijnctrl.alerts.RefusedNotice
import com.vknxworks.lijnctrl.data.api.SignIns
import android.content.Context
import com.vknxworks.lijnctrl.data.api.DeLijnApi
import com.vknxworks.lijnctrl.data.auth.ApiKeyStore
import com.vknxworks.lijnctrl.data.departures.DepartureRepository
import com.vknxworks.lijnctrl.data.favourites.FavouritesRepository
import com.vknxworks.lijnctrl.data.towns.TownRepository
import com.vknxworks.lijnctrl.data.plan.TransitousPlanner
import com.vknxworks.lijnctrl.data.lines.LineRepository
import com.vknxworks.lijnctrl.data.lock.LockReset
import com.vknxworks.lijnctrl.data.lock.LockVault
import com.vknxworks.lijnctrl.data.lock.SealNow
import com.vknxworks.lijnctrl.data.settings.SettingsRepository
import com.vknxworks.lijnctrl.ui.lock.AppLock
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Manual dependency container; one per process. */
class AppContainer(val context: Context) {
    /**
     * Background work that outlives a screen. A failure in one job (a full disk, a broken settings file) must
     * never take the whole app down, so it's dropped here instead of crashing.
     */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default + CoroutineExceptionHandler { _, _ -> })

    /** One connection pool and thread pool for the whole app; [http] and Transitous each add their own host rule. */
    private val baseHttp: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .followRedirects(false)
            .followSslRedirects(false)
            .retryOnConnectionFailure(true)
            .build()
    }

    /**
     * Only ever talks to De Lijn's API, over HTTPS: any other host, plain HTTP or a redirect elsewhere is
     * refused before the request (and the API key in its header) leaves the phone.
     */
    val http: OkHttpClient by lazy {
        baseHttp.newBuilder()
            .addInterceptor { chain ->
                chain.proceed(
                    chain.request().newBuilder()
                        .header("User-Agent", "LijnCtrl/${BuildConfig.VERSION_NAME} (Android)")
                        .build()
                )
            }
            .addNetworkInterceptor(Interceptor { chain ->
                val url = chain.request().url
                if (!url.isHttps || url.host != DeLijnApi.HOST) throw IOException(str(R.string.blocked_request_to_x, url.host))
                chain.proceed(chain.request())
            })
            .build()
    }

    val settings = SettingsRepository(context, appScope)

    /**
     * The key that encrypts the saved file and the line cache at rest; wrapped by its own Keystore key (not the
     * API keys' one, and nothing to do with the app lock). No PIN or fingerprint, so background checks can use it.
     */
    val dataKeys = com.vknxworks.lijnctrl.data.crypto.DataKeyStore(
        context.filesDir,
        com.vknxworks.lijnctrl.data.crypto.KeystoreWrapper("lijnctrl_data_at_rest"),
    )

    /** Saved stops and lines, line filters, recent routes, Home and Work: one encrypted file, read in the background. */
    val saved: com.vknxworks.lijnctrl.data.saved.SavedStore = com.vknxworks.lijnctrl.data.saved.savedStore(context, appScope, dataKeys, settings.safe)

    /** The app lock's PIN, fingerprint key and the key that seals the API key while locked. */
    val vault = LockVault(context, "lijnctrl")

    private val refusals by lazy { context.getSharedPreferences(SignIns.PREFS, Context.MODE_PRIVATE) }

    val refusedNotice = RefusedNotice(
        refused = { refusals.getStringSet(SignIns.KEY, null).orEmpty() },
        told = { refusals.getStringSet(RefusedNotice.KEY, null).orEmpty() },
        keep = { refusals.edit().putStringSet(RefusedNotice.KEY, it).apply() },
        cancel = { Notifications.keyWorks(context) },
    )

    /** Which of the two saved keys De Lijn refused: those aren't sent again by themselves. */
    val signIns = SignIns(
        load = { refusals.getStringSet(SignIns.KEY, null).orEmpty() },
        save = {
            refusals.edit().putStringSet(SignIns.KEY, it).apply()
            refusedNotice.changed(it)
        },
    )

    /** Retry was tapped or a page pulled down: a refused key may be sent once more. */
    fun tryKeysAgain() {
        signIns.tryAgain(SignIns.API)
        signIns.tryAgain(SignIns.GTFS)
    }

    /** De Lijn refused the saved key and nothing asks again by itself. Pages that still have a timetable to show say so too. */
    fun apiKeyRefused() = signIns.of(SignIns.API).isRefused

    private val sealNow = SealNow { vault.enabled }
    val apiKey = ApiKeyStore(context, vault, sealNow, appScope) { signIns.savedAnew(SignIns.API) }

    // The HTTP clients and everything built on them are made the first time they're used (and warmed up in the
    // background at start, see below), not on the main thread while the app is starting.
    val api: DeLijnApi by lazy { DeLijnApi(http, { signIns.of(SignIns.API) }) { apiKey.current() } }

    /** The optional GTFS Realtime key (a separate De Lijn subscription), for live vehicle positions. Stored like [apiKey]. */
    val gtfsKey = ApiKeyStore(context, vault, sealNow, appScope, "gtfs_key") { signIns.savedAnew(SignIns.GTFS) }
    val live: com.vknxworks.lijnctrl.data.live.LiveVehicles by lazy { com.vknxworks.lijnctrl.data.live.LiveVehicles(http, { signIns.of(SignIns.GTFS) }) { gtfsKey.current() } }
    val lines: LineRepository by lazy { LineRepository(context, api, dataKeys) }
    /** Day timetables of saved stops, kept encrypted in the cache folder for a few hours (see [com.vknxworks.lijnctrl.data.departures.TimetableCache]). */
    private val timetableCache: com.vknxworks.lijnctrl.data.departures.TimetableCache by lazy {
        com.vknxworks.lijnctrl.data.departures.TimetableCache(java.io.File(context.cacheDir, "timetables.bin"), dataKeys, appScope) { stop -> favourites.isSaved(stop) }
    }
    val departures: DepartureRepository by lazy { DepartureRepository(api, timetableCache) }
    /** Disruptions and diversions per stop and line direction, cached for a few minutes. */
    val disruptions: com.vknxworks.lijnctrl.data.disruptions.DisruptionRepository by lazy { com.vknxworks.lijnctrl.data.disruptions.DisruptionRepository(api) }
    val towns: TownRepository by lazy { TownRepository(api) }
    /** Route planning and address search; only contacted once the user turns on Transitous. */
    val transitous: TransitousPlanner by lazy { TransitousPlanner(baseHttp) }
    val favourites = FavouritesRepository(saved, appScope)
    val planHistory = com.vknxworks.lijnctrl.data.plan.PlanHistoryRepository(saved, appScope)
    val places = com.vknxworks.lijnctrl.data.plan.SavedPlacesRepository(saved, appScope)

    /**
     * The saved keys for a file ([com.vknxworks.lijnctrl.data.backup.KeysFile]). Null when there are none, or when one of
     * them can't be opened right now: a file with only a part of them would look complete. Off the main thread.
     */
    fun keysToExport(): com.vknxworks.lijnctrl.data.backup.ApiKeys? {
        val api = apiKey.current()
        val gtfs = gtfsKey.current()
        if ((api == null && apiKey.hasKey.value) || (gtfs == null && gtfsKey.hasKey.value)) return null
        return com.vknxworks.lijnctrl.data.backup.ApiKeys(api, gtfs).takeIf { !it.isEmpty }
    }

    /** Saves the keys from a file; a key that isn't in it stays as it is. False: nothing changed. */
    suspend fun importKeys(keys: com.vknxworks.lijnctrl.data.backup.ApiKeys): Boolean = withContext(Dispatchers.Default) {
        // The De Lijn key last: with it, the first page makes way for the app.
        ApiKeyStore.setAll(listOfNotNull(keys.gtfs?.let { gtfsKey to it }, keys.api?.let { apiKey to it }))
    }

    /** The app lock is on. */
    val lockEnabled: Boolean get() = vault.enabled

    /** Turns the app lock on with [pin]: the PIN seals the API key from now on. */
    suspend fun enableLock(pin: String) {
        // Unlocked first, so the lock screen doesn't flash up while the PIN is being saved.
        AppLock.markUnlocked()
        withContext(Dispatchers.Default) { vault.setUp(pin) }
        apiKey.seal()
        gtfsKey.seal()
    }

    /**
     * Turns the app lock off (after the PIN was confirmed): the API keys go back to Keystore-only encryption. Throws, still
     * on, when one of them can't be saved that way: it would be lost with the lock.
     */
    suspend fun disableLock() = withContext(Dispatchers.Default) {
        sealNow.turnOff(vault, {
            // Each on its own: what can't be saved now either is sealed at the next unlock.
            runCatching { apiKey.seal() }
            runCatching { gtfsKey.seal() }
        }) {
            apiKey.unseal()
            gtfsKey.unseal()
        }
    }

    /**
     * The key behind the PIN can't be used any more and the fingerprint doesn't open the lock either. Unlike "Forgot
     * PIN?" the saved stops, lines and routes stay: they aren't encrypted with that key. The API keys were, so they have
     * to be pasted again. The old lock stays until [pin] is saved, so cut off before that, this can be done again.
     */
    suspend fun replaceLostLock(pin: String): Unit = withContext(Dispatchers.Default) { vault.setUp(pin) }

    /**
     * "Forgot PIN?": the PIN can't be recovered, and skipping it would make the lock pointless, so everything the app
     * keeps in its own storage is erased with it (Android does that in one go and closes the app). Nothing outside
     * that storage is touched.
     * It is written down before anything goes and finished at the next start when it is cut off ([LockReset]).
     */
    fun resetLock() {
        appScope.launch { runReset() }
    }

    /** At the start, before anything is shown: finishes a reset that was cut off. */
    fun finishReset() {
        if (vault.unfinishedReset != null) appScope.launch { runReset() }
    }

    private suspend fun runReset() {
        val ok = LockReset.run(vault, LockReset.ERASE, eraseAll = { LockReset.eraseApp(context) }) { error("LijnCtrl erases everything") }
        if (!ok) LockReset.tellFailed(context)
    }

    /** Locked: wipe the vault key and the readable API key from memory. */
    fun onLocked() {
        vault.close()
        apiKey.onLocked()
        gtfsKey.onLocked()
    }

    fun onUnlocked() {
        AppLock.markUnlocked()
        apiKey.onUnlocked()
        gtfsKey.onUnlocked()
    }

    init {
        AppLock.onLocked = { onLocked() }
        // Bus alerts set before the phone restarted (Android forgets alarms then) get their alarms back.
        appScope.launch { runCatching { com.vknxworks.lijnctrl.alerts.BusAlerts.rescheduleAll(context) } }
        appScope.launch(Dispatchers.IO) { runCatching { removeWidgetLeftovers() } }
        // Leave reminders: their alarms follow what's saved (set, changed, turned off, Home or Work removed, a backup read in).
        appScope.launch {
            saved.awaitReady()
            // Not while the saved data can't be opened: the alarms that are set stay, and say so when they go off.
            saved.unreadable.first { !it }
            com.vknxworks.lijnctrl.alerts.Notifications.savedReadable(context)
            saved.data.map { Triple(it.reminders, it.home != null, it.work != null) }.distinctUntilChanged().collect {
                runCatching { com.vknxworks.lijnctrl.alerts.LeaveReminders.sync(context, saved.data.value) }
            }
        }
        // The kept timetables only cover saved stops: when the saved stops change, what's no longer saved goes.
        appScope.launch {
            var before = favourites.stops.value.map { it.key }.toSet()
            favourites.stops.collect { list ->
                val now = list.map { it.key }.toSet()
                // Only when a stop was removed (never at start, when the saved stops are first read).
                if (!now.containsAll(before)) runCatching { timetableCache.forgetUnsaved() }
                before = now
            }
        }
        // Builds the HTTP client for De Lijn off the main thread, so it's ready when the first screen asks for it.
        appScope.launch { runCatching { api } }
    }

    /**
     * The "Next departures" home-screen widget was removed. Once after the update: its 15-minute background
     * refresh is cancelled (Android would otherwise keep trying to start a job that no longer exists) and the
     * file with its stops and last departures is deleted.
     */
    private fun removeWidgetLeftovers() {
        val prefs = context.getSharedPreferences("cleanup", Context.MODE_PRIVATE)
        if (prefs.getBoolean("widgets_removed", false)) return
        val work = androidx.work.WorkManager.getInstance(context)
        work.cancelUniqueWork("departure-widgets")
        work.cancelUniqueWork("departure-widgets-now")
        java.io.File(context.filesDir, "widgets.json").delete()
        java.io.File(context.filesDir, "widgets.json.tmp").delete()
        prefs.edit().putBoolean("widgets_removed", true).apply()
    }
}

val Context.container: AppContainer
    get() = (applicationContext as LijnCtrlApp).container
