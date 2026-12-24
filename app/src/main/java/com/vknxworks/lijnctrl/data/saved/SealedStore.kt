package com.vknxworks.lijnctrl.data.saved

import com.vknxworks.lijnctrl.data.crypto.DataKeyStore
import com.vknxworks.lijnctrl.data.crypto.SealedFile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

/** Where the saved data lived before it was encrypted (the settings store). Only read, and cleared once it moved. */
interface OldHome<T> {
    /**
     * What's there now.
     * - [present]: at least one saved value is there.
     * - [complete]: every value that's there could be read. When false, nothing is removed.
     */
    class Found<T>(val data: T, val present: Boolean, val complete: Boolean)

    suspend fun read(): Found<T>

    /** Removes the saved values. Only called once they're safely in the encrypted file. */
    suspend fun clear()
}

/**
 * One value of type [T] kept in one file in the app's private storage, encrypted at rest with the app's data key
 * ([DataKeyStore], [SealedFile]). Nothing is ever written unencrypted: without a key, [update] changes nothing and says so
 * ([onNotSaved]).
 *
 * The data used to live in the settings store ([old]). It moves into the encrypted file once, in this order: the file is
 * written beside its place, synced, read back, decrypted and compared; it is renamed into place; and only then are the
 * old values removed. If the app dies anywhere on the way, the next start finds the old values or the finished file.
 *
 * A file that can't be opened (the phone's secure storage doesn't answer or lost the key, or the file is damaged) is
 * never written over or deleted, and never taken for "nothing saved": [unreadable] turns on, every [update] does
 * nothing, and the app says what happened. It is tried again by itself, further and further apart, and at every start.
 * [startEmpty] only moves the file aside, under a name of its own; what is aside is tried again too, and joins the rest
 * ([merge]) once it opens.
 */
class SealedStore<T : Any>(
    private val dir: File,
    private val name: String,
    private val keys: DataKeyStore,
    private val old: OldHome<T>,
    private val empty: T,
    private val encode: (T) -> ByteArray,
    private val decode: (ByteArray) -> T,
    private val scope: CoroutineScope,
    /** What there is now, with what it doesn't have of an older value. */
    private val merge: (now: T, older: T) -> T,
    private val onNotSaved: () -> Unit = {},
    private val retries: List<Long> = listOf(1_000, 4_000, 15_000, 60_000, 300_000, 1_800_000),
) {
    private val file = File(dir, name)
    private val tmp = File(dir, "$name.tmp")
    private val lock = Mutex()

    /** The data is still in the settings store: it couldn't move yet. Only changed under [lock]. */
    private var inOldHome = false

    /** Something was moved aside and doesn't open (yet). */
    private var asideLeft = false

    private val _data = MutableStateFlow(empty)
    val data: StateFlow<T> = _data

    private val _ready = MutableStateFlow(false)
    /** The saved data has been read (or there is none, or it is [unreadable]). Until then [data] is still empty. */
    val ready: StateFlow<Boolean> = _ready

    private val _unreadable = MutableStateFlow(false)
    val unreadable: StateFlow<Boolean> = _unreadable

    private val _mayStartEmpty = MutableStateFlow(false)
    /** [unreadable], and not only because the phone's secure storage is busy; or it still was after "Try again". */
    val mayStartEmpty: StateFlow<Boolean> = _mayStartEmpty

    init {
        scope.launch(Dispatchers.IO) {
            open()
            // Often it only took a moment: nothing is said yet.
            if (_unreadable.value) {
                delay(QUICK)
                keys.reset()
                open()
            }
            _ready.value = true
            for (pause in retries) {
                if (!_unreadable.value && !asideLeft && !inOldHome) break
                delay(pause)
                keys.reset()
                open()
            }
        }
    }

    /** Waits until the saved data has been read. */
    suspend fun awaitReady() {
        _ready.first { it }
    }

    /** Reads what isn't read yet: at the start, and again after it failed. */
    private suspend fun open() = lock.withLock {
        try {
            if (!_ready.value || _unreadable.value) {
                val loaded = load()
                if (loaded != null) _data.value = loaded
                _unreadable.value = loaded == null
            }
            if (!_unreadable.value) {
                if (inOldHome) moveIn(_data.value, saving = false)
                takeBack()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            // The settings store or the folder couldn't be read: not known is not "nothing saved".
            if (!_ready.value) _unreadable.value = true
        }
        if (!_unreadable.value) _mayStartEmpty.value = false
        else if (keys.state != DataKeyStore.State.BUSY) _mayStartEmpty.value = true
    }

    /** The contents of a sealed or ordinary file, or null when it's sealed and can't be opened. */
    private fun plainOf(bytes: ByteArray): ByteArray? {
        if (!SealedFile.isSealed(bytes)) return bytes
        for (key in sequence { keys.get(create = false)?.let { yield(it) }; yieldAll(keys.older()) }) {
            runCatching { return SealedFile.open(key, bytes) }
        }
        return null
    }

    /** The value in [f], or null when it can't be read, opened or understood. */
    private fun valueIn(f: File): T? = try {
        plainOf(f.readBytes())?.let(decode)
    } catch (e: Exception) {
        null
    }

    /** Null means: there is something and it can't be opened. It is left untouched. */
    private suspend fun load(): T? {
        // The app died after writing the newest save and before it took the file's place: that copy is put in place.
        // Not when it can't be opened or moved now: it may be the only one.
        if (!file.exists() && tmp.isFile && tmp.length() > 0) {
            if (valueIn(tmp) != null) {
                if (!tmp.renameTo(file)) return null
            } else if (SealedFile.isSealed(tmp)) {
                // The key works and this doesn't open: a first save that was cut off halfway. Kept, but there was never
                // more of it, so there is nothing to wait for.
                if (keys.get(create = false) == null || !tmp.renameTo(aside(CUT_OFF))) return null
            }
        }
        if (file.exists()) {
            inOldHome = false
            val loaded = valueIn(file) ?: return null
            // An ordinary file (0.31.1 and earlier wrote one while there was no key), or one sealed with an older key:
            // sealed again if that can be done, and otherwise it stays as it is.
            val key = keyToSave()
            if (key != null) runCatching {
                val bytes = file.readBytes()
                if (!SealedFile.isSealed(bytes)) SealedFile.sealInPlace(key, file, tmp)
                else if (runCatching { SealedFile.open(key, bytes) }.isFailure) write(loaded)
            }
            // Old values that were left behind when the app died right after the move: removed when they still say
            // exactly what the file says. Anything else is left alone, never deleted.
            try {
                val found = old.read()
                if (found.present && found.complete && found.data == loaded) old.clear()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
            }
            return loaded
        }
        // No file yet: the data is still where it always was.
        val found = old.read()
        inOldHome = found.present
        return if (found.present) found.data else empty
    }

    /**
     * The first save into the encrypted file, of [value]; then the old values go. False: nothing changed. When not every
     * old value could be read, that waits until there is something to save, and the old values stay.
     */
    private suspend fun moveIn(value: T, saving: Boolean): Boolean {
        val found = old.read()
        if (!found.complete && !saving) return false
        val key = keyToSave() ?: return false
        val plain = encode(value)
        if (decode(plain) != value || !SealedFile.writeNewChecked(key, plain, file, tmp)) return false
        inOldHome = false
        try {
            // One that couldn't be read is never removed.
            if (found.complete) old.clear()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            // Removed at the next start (see [load]).
        }
        return true
    }

    /**
     * A key to save with; only asked once everything there is was read (or there is nothing). So when the key there is
     * no longer opens, nothing needs it but what is aside, and a new one can take its place. Not when it's only busy.
     */
    private fun keyToSave(): ByteArray? =
        keys.get(create = true) ?: if (keys.state == DataKeyStore.State.LOST) keys.startNew() else null

    private fun write(value: T): Boolean {
        // An earlier save that never took the file's place is the only copy there is: not written over.
        if (!file.exists() && valueIn(tmp) != null && !tmp.renameTo(file)) return false
        val sealed = keyToSave()?.let { SealedFile.sealChecked(it, encode(value)) } ?: return false
        SealedFile.writeAtomic(file, tmp, sealed)
        return true
    }

    /** What was moved aside and opens (again) joins the rest. The file aside only goes once that is saved. */
    private fun takeBack() {
        val aside = dir.listFiles().orEmpty().filter { it.name.startsWith(name + ASIDE) || it.name.startsWith(name + CUT_OFF) }
            .sortedByDescending { it.lastModified() }
        var left = 0
        for (f in aside) {
            val older = valueIn(f)
            val all = older?.let { merge(_data.value, it) }
            if (all == null || !write(all)) {
                if (f.name.startsWith(name + ASIDE)) left++
                continue
            }
            _data.value = all
            f.delete()
        }
        asideLeft = left > 0
    }

    /**
     * Changes the saved data and writes it out. Waits for the first read; does nothing while [unreadable]. False, and
     * nothing changes, when it couldn't be saved.
     */
    suspend fun update(transform: (T) -> T): Boolean {
        awaitReady()
        val saved = withContext(Dispatchers.IO) {
            lock.withLock {
                if (_unreadable.value) return@withLock false
                val next = transform(_data.value)
                if (next == _data.value) return@withLock true
                val ok = try {
                    if (inOldHome) moveIn(next, saving = true) else write(next)
                } catch (e: IOException) {
                    false
                }
                if (ok) _data.value = next
                ok
            }
        }
        if (!saved) onNotSaved()
        return saved
    }

    /** Tries to open the saved data again, after [unreadable]. */
    fun retry() {
        scope.launch(Dispatchers.IO) {
            keys.reset()
            open()
            if (_unreadable.value) _mayStartEmpty.value = true
        }
    }

    /**
     * Gives up on a file that can't be opened and starts empty. The file is renamed to `<name>.unreadable-<time>` (and
     * a key that no longer opens to `data.key.unreadable-<time>`), not deleted. Does nothing unless [unreadable], and
     * stays that way when the file can't be moved.
     */
    suspend fun startEmpty() = withContext(Dispatchers.IO) {
        lock.withLock {
            if (!_unreadable.value) return@withLock
            for (f in listOf(file, tmp)) {
                if (f.isFile && !f.renameTo(aside())) return@withLock
            }
            // A key that still works stays; one that doesn't open makes way for a new one.
            keys.startNew()
            inOldHome = false
            asideLeft = true
            _data.value = empty
            _unreadable.value = false
            _mayStartEmpty.value = false
        }
    }

    private fun aside(mark: String = ASIDE): File {
        var time = System.currentTimeMillis()
        while (File(dir, "$name$mark-$time").exists()) time++
        return File(dir, "$name$mark-$time")
    }

    private companion object {
        const val QUICK = 300L
        const val ASIDE = ".unreadable"
        const val CUT_OFF = ".cutoff"
    }
}
